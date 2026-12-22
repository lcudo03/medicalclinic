package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.CreateUserDTO;
import com.lcudo03.medicalclinic.dto.PageDTO;
import com.lcudo03.medicalclinic.dto.UpdateUserDTO;
import com.lcudo03.medicalclinic.dto.UserDTO;
import com.lcudo03.medicalclinic.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    @Operation(summary = "Get users", description = "Returns all users")
    @GetMapping
    public PageDTO<UserDTO> getUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return PageDTO.from(service.getUsers(page, size));
    }

    @Operation(summary = "Get user by ID", description = "Returns information about the user specified by ID")
    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable Long id) {
        return service.getUser(id);
    }

    @Operation(summary = "Create user", description = "Creates a new user using the provided information")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO addUser(@Valid @RequestBody CreateUserDTO dto) {
        return service.addUser(dto);
    }

    @Operation(summary = "Update user", description = "Updates the information of an existing user")
    @PutMapping("/{id}")
    public UserDTO modifyUser(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto) {
        return service.modifyUser(id, dto);
    }

    @Operation(summary = "Delete user", description = "Deletes the user specified by their ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeUser(@PathVariable Long id) {
        service.removeUser(id);
    }
}