package com.gymforge.controller;

import com.gymforge.dto.request.CreateUserRequest;
import com.gymforge.dto.request.UpdateUserRequest;
import com.gymforge.dto.response.UserResponse;
import com.gymforge.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
//---------------------------------------------------------------------------------------------------------//
//CreateUser
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }
    //---------------------------------------------------------------------------------------------------------//
//GetUser
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    //---------------------------------------------------------------------------------------------------------//
//GetUserById
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
    //---------------------------------------------------------------------------------------------------------//
//UpdateUser
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Integer id,
                                                   @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }
    //---------------------------------------------------------------------------------------------------------//
//DeleteUser
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> userCount() {
        return ResponseEntity.ok(userService.userCount());
    }

    //Átírni
    @PutMapping("/isActiveTrue/{id}")
    public ResponseEntity<Void> UserIsActiveTrue(@PathVariable Integer id) {
        userService.UserIsActiveTrue(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/isActiveFalse/{id}")
    public ResponseEntity<Void> UserIsActiveFalse(@PathVariable Integer id) {
        userService.UserIsActiveFalse(id);
        return ResponseEntity.noContent().build();
    }

    }


