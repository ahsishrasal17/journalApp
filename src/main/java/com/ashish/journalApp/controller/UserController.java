package com.ashish.journalApp.controller;

import com.ashish.journalApp.entity.JournalEntry;
import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAll();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User entry) {
        try
        {
            userService.saveEntry(entry);
            return ResponseEntity.ok(entry);
        } catch (DuplicateKeyException e) {
            log.warn("Rejected user creation because the username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        } catch (RuntimeException e) {
            log.error("Failed to create user", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{userName}")
    public ResponseEntity<?> updateUser(@PathVariable String userName, @RequestBody User entry) {
        User user = userService.findByUserName(userName);

        if (user == null)
        {
            return ResponseEntity.notFound().build();
        }

        try
        {
            user.setUserName(entry.getUserName());
            user.setPassword(entry.getPassword());
            userService.saveEntry(user);
            return ResponseEntity.ok(user);
        } catch (DuplicateKeyException e)
        {
            log.warn("Rejected rename because the username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        }
    }
}
