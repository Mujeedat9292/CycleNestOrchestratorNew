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
import com.mycompany.cyclenestorchestrator.db.UserDao;
import com.mycompany.cyclenestorchestrator.model.User;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;

public class UserStore {

    public static void seedIfEmpty() {
        try {
            if (UserDao.count() > 0) return;

            ObjectMapper mapper = new ObjectMapper();
            try (InputStream is = UserStore.class.getClassLoader().getResourceAsStream("user.json")) {
                if (is == null) {
                    System.out.println("ERROR: user.json not found in src/main/resources/");
                    return;
                }
                List<User> users = mapper.readValue(is, new TypeReference<List<User>>() {});
                for (User u : users) UserDao.insert(u);
                System.out.println("Seeded DB with " + users.size() + " users");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

