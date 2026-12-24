package com.ashish.journalApp.controller;

import com.ashish.journalApp.entity.JournalEntry;
import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.repository.UserRepository;
import com.ashish.journalApp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

   /* @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAll();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }*/

    @PutMapping()
    public ResponseEntity<?> updateUser(@RequestBody User entry) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);
        try
        {
            user.setUserName(entry.getUserName());
            user.setPassword(entry.getPassword());
            userService.saveNewUser(user);
            return ResponseEntity.ok(user);
        } catch (DuplicateKeyException e)
        {
            log.warn("Rejected rename because the username already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteUserById() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        userRepository.deleteByUserName(authentication.getName());
        return ResponseEntity.noContent().build();
        }
    }

