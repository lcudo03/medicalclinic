package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.dto.CreateUserDTO;
import com.lcudo03.medicalclinic.dto.UpdateUserDTO;
import com.lcudo03.medicalclinic.dto.UserDTO;
import com.lcudo03.medicalclinic.mapper.UserMapper;
import com.lcudo03.medicalclinic.model.User;
import com.lcudo03.medicalclinic.repository.PatientRepository;
import com.lcudo03.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public Page<UserDTO> getUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable).map(userMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public UserDTO getUser(Long id) {
        return userMapper.toDTO(findUser(id));
    }

    @Transactional
    public UserDTO addUser(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }
        User user = userMapper.toUser(dto);
        return userMapper.toDTO(userRepository.save(user));
    }

    @Transactional
    public UserDTO modifyUser(Long id, UpdateUserDTO dto) {
        User user = findUser(id);
        userMapper.updateUser(dto, user);
        return userMapper.toDTO(userRepository.save(user));
    }

    @Transactional
    public void removeUser(Long id) {
        User user = findUser(id);
        if (patientRepository.existsByUser_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User has a patient profile");
        }
        userRepository.delete(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}