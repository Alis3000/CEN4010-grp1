package com.geektext;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Endpoint 1: Create a User
    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }
        userRepository.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully.");
    }

    // Endpoint 2: Retrieve a User by Username
    @GetMapping("/{username}")
    public ResponseEntity<?> getUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        return ResponseEntity.ok(user);
    }

    // Endpoint 3: Update a User (excluding email)
    @PatchMapping("/{username}")
    public ResponseEntity<String> updateUser(@PathVariable String username, @RequestBody User updatedUser) {
        User existing = userRepository.findByUsername(username);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        userRepository.updateUser(username, updatedUser);
        return ResponseEntity.ok("User updated successfully.");
    }

    // Endpoint 4: Create a Credit Card for a User
    @PostMapping("/{username}/credit-cards")
    public ResponseEntity<String> addCreditCard(@PathVariable String username, @RequestBody CreditCard card) {
        User existing = userRepository.findByUsername(username);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }
        userRepository.saveCreditCard(existing.getUserId(), card);
        return ResponseEntity.status(HttpStatus.CREATED).body("Credit card added successfully.");
    }
}
