package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.CreateUserDTO;
import com.lcudo03.medicalclinic.dto.PageDTO;
import com.lcudo03.medicalclinic.dto.UpdateUserDTO;
import com.lcudo03.medicalclinic.dto.UserDTO;
import com.lcudo03.medicalclinic.service.UserService;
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

    @GetMapping
    public PageDTO<UserDTO> getUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return PageDTO.from(service.getUsers(page, size));
    }

    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable Long id) {
        return service.getUser(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO addUser(@Valid @RequestBody CreateUserDTO dto) {
        return service.addUser(dto);
    }

    @PutMapping("/{id}")
    public UserDTO modifyUser(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto) {
        return service.modifyUser(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeUser(@PathVariable Long id) {
        service.removeUser(id);
    }
}