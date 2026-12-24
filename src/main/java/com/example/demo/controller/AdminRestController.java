package com.example.demo.controller;


import com.example.demo.model.Role;
import com.example.demo.model.User;

import com.example.demo.service.RoleService;
import com.example.demo.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {


    private final UserDetailsServiceImpl userDetailsService;
    private final RoleService roleService;

    public AdminRestController(UserDetailsServiceImpl userDetailsService, RoleService roleService) {
        this.userDetailsService = userDetailsService;
        this.roleService = roleService;
    }


    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userDetailsService.findAllUsers());
    }


    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userDetailsService.findUserById(id);
        return ResponseEntity.ok(user);
    }


    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.findAll());
    }


    @PostMapping("/users")
    public ResponseEntity<?> createUser(@Valid @RequestBody User user, BindingResult bindingResult) {
        if (user.getSelectedRoleIds() == null || user.getSelectedRoleIds().isEmpty()) {
            bindingResult.rejectValue("selectedRoleIds", "error.user", "Please select at least one role");
        }

        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }

        Set<Role> selectedRoles = new HashSet<>(roleService.findAllById(user.getSelectedRoleIds()));
        User saved = userDetailsService.registerUserByAdmin(
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                selectedRoles
        );

        return ResponseEntity.created(URI.create("/api/admin/users" + saved.getId())).body(saved);
    }


    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @Valid @RequestBody User form,
                                        BindingResult bindingResult) {
        if (form.getSelectedRoleIds() == null || form.getSelectedRoleIds().isEmpty()) {
            bindingResult.rejectValue("selectedRoleIds", "error.user", "Please select at least one role");
        }

        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }

        userDetailsService.updateUser(id, form);
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userDetailsService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}

