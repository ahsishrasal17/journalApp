package com.ashish.journalApp.controller;

import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public")
@Slf4j
public class PublicController {

    @Autowired
    UserService userService;

    @PostMapping("/create-user")
    public ResponseEntity<?> createUser(@RequestBody User entry) {
        try
        {
            userService.saveNewUser(entry);
            return ResponseEntity.ok(entry);
        } catch (DuplicateKeyException e) {
            log.warn("Rejected user creation because the username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        } catch (RuntimeException e) {
            log.error("Failed to create user", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
