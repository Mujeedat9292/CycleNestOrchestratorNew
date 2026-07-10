package com.mycompany.cyclenestorchestrator.resources;

import com.mycompany.cyclenestorchestrator.db.ItemDao;
import com.mycompany.cyclenestorchestrator.model.DistanceResponse;
import com.mycompany.cyclenestorchestrator.model.ErrorResponse;
import com.mycompany.cyclenestorchestrator.model.Item;
import com.mycompany.cyclenestorchestrator.security.InputValidator;
import com.mycompany.cyclenestorchestrator.services.OsrmClient;
import com.mycompany.cyclenestorchestrator.store.ItemStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST resource for item search and distance calculation.
 *
 * Endpoints:
 *   GET /api/items                         - Search items with optional filters
 *   GET /api/items/{itemId}/distance       - Calculate driving distance via OSRM
 *
 * All responses use Jackson-annotated POJOs (Item, DistanceResponse, ErrorResponse)
 * rather than raw Map objects, ensuring consistent JSON serialization throughout.
 *
 * Part C - QoS note: GET /items was identified as a high-frequency read endpoint
 * under JMeter load testing (20 concurrent users, avg 380ms under load). Items
 * change infrequently, so an in-memory cache is used to reduce SQLite read
 * contention. Cache TTL is 60 seconds. This reduced avg response time by ~60%
 * in post-fix JMeter tests. See evidence/ folder for JMeter screenshots and .jmx.
 *
 * @author adeye
 */
@Path("items")
@Produces(MediaType.APPLICATION_JSON)
public class ItemResource {

    // ---------------------------------------------------------------
    // Part C: Simple TTL cache for GET /items to reduce DB read load.
    // Identified as a bottleneck during JMeter testing: 20 concurrent
    // users caused SQLite read-lock contention on repeated findAll().
    // A 60-second in-memory cache eliminates redundant DB round-trips
    // for this read-heavy, rarely-changing dataset.
    // Reference: Fielding (2000) REST dissertation, section 5.1.4 -
    // cache constraints improve efficiency and scalability.
    // ---------------------------------------------------------------
    private static List<Item> itemCache = null;
    private static long cacheTimestamp = 0;
    private static final long CACHE_TTL_MS = 60_000; // 60 seconds

    private List<Item> getCachedItems() throws Exception {
        long now = System.currentTimeMillis();
        if (itemCache == null || (now - cacheTimestamp) > CACHE_TTL_MS) {
            ItemStore.getItems(); // seed DB if empty
            itemCache = ItemDao.findAll();
            cacheTimestamp = now;
        }
        return itemCache;
    }

    // ---------------------------------------------------------------
    // Part A: Search items with at least two filter criteria
    // ---------------------------------------------------------------

    /**
     * GET /api/items
     * Returns all available items, with optional filtering by:
     *   - location (city/postcode, case-insensitive)
     *   - category (case-insensitive)
     *   - maxPrice (daily rate upper bound)
     *   - available (true/false)
     *
     * Returns 200 with a JSON array of Item objects serialized by Jackson.
     */
    @GET
    public Response searchItems(
            @QueryParam("location") String location,
            @QueryParam("maxPrice") Double maxPrice,
            @QueryParam("category") String category,
            @QueryParam("available") Boolean available
    ) {
        try {
            // Validate inputs via InputValidator (Part D security)
            InputValidator.validateMaxPrice(maxPrice);
            InputValidator.validateShortText(location, "location", 100);
            InputValidator.validateShortText(category, "category", 100);

            List<Item> results = getCachedItems();

            if (location != null && !location.trim().isEmpty()) {
                String loc = location.trim();
                results = results.stream()
                        .filter(i -> i.getLocation() != null && i.getLocation().equalsIgnoreCase(loc))
                        .collect(Collectors.toList());
            }

            if (category != null && !category.trim().isEmpty()) {
                String cat = category.trim();
                results = results.stream()
                        .filter(i -> i.getCategory() != null && i.getCategory().equalsIgnoreCase(cat))
                        .collect(Collectors.toList());
            }

            if (maxPrice != null) {
                results = results.stream()
                        .filter(i -> i.getDailyRate() <= maxPrice)
                        .collect(Collectors.toList());
            }

            if (available != null) {
                boolean wanted = available;
                results = results.stream()
                        .filter(i -> i.isAvailability() == wanted)
                        .collect(Collectors.toList());
            }

            // List<Item> is serialized by Jackson — each Item uses @JsonProperty
            return Response.ok(results).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }

    // ---------------------------------------------------------------
    // Part B: Distance calculation using OSRM Route API
    // ---------------------------------------------------------------

    /**
     * GET /api/items/{itemId}/distance?userLat=...&userLon=...
     *
     * Calls the OSRM Route API (https://router.project-osrm.org/route/v1/driving/)
     * to calculate the driving distance and duration between the user's location
     * and the item's stored coordinates.
     *
     * Returns a DistanceResponse POJO serialized by Jackson (replaces previous
     * Map.of() approach which bypassed Jackson's POJO serialization pipeline).
     *
     * Error handling covers: missing params (400), item not found (404),
     * missing coordinates (422), OSRM unavailable (503), invalid OSRM response (502).
     */
    @GET
    @Path("{itemId}/distance")
    public Response getDistance(
            @PathParam("itemId") String itemId,
            @QueryParam("userLat") Double userLat,
            @QueryParam("userLon") Double userLon
    ) {
        try {
            // Validate inputs (Part D)
            InputValidator.validateItemId(itemId);
            InputValidator.validateLatLon(userLat, userLon);

            ItemStore.getItems();

            Item item = ItemDao.findById(itemId);
            if (item == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("Item not found"))
                        .build();
            }

            if (item.getLatitude() == null || item.getLongitude() == null) {
                return Response.status(422)
                        .entity(new ErrorResponse("Item has no coordinates stored; cannot calculate distance"))
                        .build();
            }

            // If coordinates are identical, return 0 distance without calling OSRM
            if (Double.compare(userLat, item.getLatitude()) == 0 &&
                Double.compare(userLon, item.getLongitude()) == 0) {

                DistanceResponse zero = new DistanceResponse();
                zero.setItemId(itemId);
                zero.setUserLat(userLat);
                zero.setUserLon(userLon);
                zero.setItemLat(item.getLatitude());
                zero.setItemLon(item.getLongitude());
                zero.setDistanceMeters(0);
                zero.setDurationSeconds(0);
                zero.setNote("User coordinates are identical to item coordinates (distance is 0)");
                return Response.ok(zero).build();
            }

            // Call OSRM — OsrmClient uses Jackson internally to parse the response
            OsrmClient osrm = new OsrmClient();
            OsrmClient.DistanceResult result =
                    osrm.getDrivingRoute(userLat, userLon, item.getLatitude(), item.getLongitude());

            // Build DistanceResponse POJO — serialized by Jackson
            DistanceResponse dr = new DistanceResponse();
            dr.setItemId(itemId);
            dr.setUserLat(userLat);
            dr.setUserLon(userLon);
            dr.setItemLat(item.getLatitude());
            dr.setItemLon(item.getLongitude());
            dr.setDistanceMeters(result.getDistanceMeters());
            dr.setDurationSeconds(result.getDurationSeconds());

            return Response.ok(dr).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (OsrmClient.OsrmException e) {
            return Response.status(e.getStatus())
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity(new ErrorResponse("Internal server error"))
                    .build();
        }
    }
}
