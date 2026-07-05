/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.store;

/**
 *
 * @author adeye
 */
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.cyclenestorchestrator.db.ItemDao;
import com.mycompany.cyclenestorchestrator.model.Item;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.*;

public class ItemStore {

    private static List<Item> cachedItems;

    private static final String SMALL_JSON = "items.json";

    public static List<Item> getItems() {
        if (cachedItems == null) {
            cachedItems = loadFromJsonSnakeCase(SMALL_JSON);
            seedDbIfEmpty(cachedItems);
        }
        return cachedItems;
    }

    private static List<Item> loadFromJsonSnakeCase(String resourceName) {
        ObjectMapper mapper = new ObjectMapper();

        try (InputStream is0 = ItemStore.class.getClassLoader().getResourceAsStream(resourceName)) {

            if (is0 == null) {
                System.out.println("INFO: " + resourceName + " not found in src/main/resources/");
                return Collections.emptyList();
            }

            BufferedInputStream is = new BufferedInputStream(is0);
            is.mark(1);
            int firstByte = is.read();
            if (firstByte == -1) {
                System.out.println("INFO: " + resourceName + " is EMPTY (0 bytes).");
                return Collections.emptyList();
            }
            is.reset();

            List<Map<String, Object>> raw =
                    mapper.readValue(is, new TypeReference<List<Map<String, Object>>>() {});

            List<Item> items = new ArrayList<>();

            for (Map<String, Object> m : raw) {
                Item i = new Item();

                i.setItemId(asString(firstNonNull(m, "itemId", "item_id", "id")));
                i.setOwnerId(asString(firstNonNull(m, "ownerId", "owner_id")));
                i.setName(asString(firstNonNull(m, "name")));
                i.setCategory(asString(firstNonNull(m, "category")));
                i.setLocation(asString(firstNonNull(m, "location")));

                Object dr = firstNonNull(m, "dailyRate", "daily_rate");
                if (dr instanceof Number) i.setDailyRate(((Number) dr).doubleValue());
                else if (dr != null) i.setDailyRate(Double.parseDouble(dr.toString()));

                Object av = firstNonNull(m, "availability", "available");
                if (av instanceof Boolean) i.setAvailability((Boolean) av);
                else if (av instanceof Number) i.setAvailability(((Number) av).intValue() == 1);
                else if (av != null) i.setAvailability(Boolean.parseBoolean(av.toString()));

                i.setCondition(asString(firstNonNull(m, "condition")));
                i.setDescription(asString(firstNonNull(m, "description")));

                Object lat = firstNonNull(m, "latitude", "lat");
                if (lat instanceof Number) i.setLatitude(((Number) lat).doubleValue());
                else if (lat != null && !lat.toString().isBlank()) i.setLatitude(Double.parseDouble(lat.toString()));

                Object lon = firstNonNull(m, "longitude", "lon", "lng");
                if (lon instanceof Number) i.setLongitude(((Number) lon).doubleValue());
                else if (lon != null && !lon.toString().isBlank()) i.setLongitude(Double.parseDouble(lon.toString()));

                if (i.getItemId() == null || i.getOwnerId() == null || i.getName() == null) {
                    System.out.println("Skipping invalid item row: " + m);
                    continue;
                }

                items.add(i);
            }

            System.out.println("Loaded items from " + resourceName + ": " + items.size());
            return items;

        } catch (Exception e) {
            System.out.println("ERROR reading " + resourceName + ": " + e);
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    private static void seedDbIfEmpty(List<Item> items) {
        try {
            if (items == null || items.isEmpty()) {
                System.out.println("No items loaded from JSON, skipping DB seed.");
                return;
            }

            int existing = ItemDao.count();
            if (existing == 0) {
                for (Item i : items) ItemDao.insert(i);
                System.out.println("Seeded DB with " + items.size() + " items");
            } else {
                System.out.println("DB already has " + existing + " items, skipping seed.");
            }
        } catch (Exception e) {
            System.out.println("ERROR seeding DB: " + e);
            e.printStackTrace();
        }
    }

    private static Object firstNonNull(Map<String, Object> m, String... keys) {
        for (String k : keys) if (m.containsKey(k) && m.get(k) != null) return m.get(k);
        return null;
    }

    private static String asString(Object o) {
        return o == null ? null : o.toString();
    }
}
