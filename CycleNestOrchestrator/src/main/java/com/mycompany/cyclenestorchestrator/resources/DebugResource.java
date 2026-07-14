/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.resources;

/**
 *
 * @author adeye
 */
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("debug")
public class DebugResource {

    @GET
    @Path("dbpath")
    public Response dbpath() {
        String catalinaBase = System.getProperty("catalina.base");
        String userHome = System.getProperty("user.home");
        String dbFile = (catalinaBase == null ? null : (catalinaBase + "/cyclenest.db"));

        Map<String, Object> out = new HashMap<>();
        out.put("catalina.base", catalinaBase);
        out.put("user.home", userHome);
        out.put("db.file", dbFile);

        return Response.ok(out).build();
    }
}