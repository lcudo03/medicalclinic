
package com.lcudo03.medicalclinic;

import com.lcudo03.medicalclinic.dto.CreateUserDTO;
import com.lcudo03.medicalclinic.dto.UpdateUserDTO;
import com.lcudo03.medicalclinic.dto.UserDTO;
import com.lcudo03.medicalclinic.mapper.UserMapper;
import com.lcudo03.medicalclinic.model.User;
import com.lcudo03.medicalclinic.repository.PatientRepository;
import com.lcudo03.medicalclinic.repository.UserRepository;
import com.lcudo03.medicalclinic.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

public class UserServiceTest {

    UserService userService;
    UserRepository userRepository;
    PatientRepository patientRepository;
    UserMapper userMapper;

    @BeforeEach
    void setup() {
        userRepository = Mockito.mock(UserRepository.class);
        patientRepository = Mockito.mock(PatientRepository.class);
        userMapper = Mappers.getMapper(UserMapper.class);
        userService = new UserService(userRepository, patientRepository, userMapper);
    }

    @Test
    void getUsers_UsersExist_UsersReturned() {
        // given
        User user1 = createUser(1L, "jan@gmail.com", "Jan");
        User user2 = createUser(2L, "anna@gmail.com", "Anna");
        when(userRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(user1, user2)));

        // when
        Page<UserDTO> page = userService.getUsers(0, 10);
        List<UserDTO> result = page.getContent();

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(2, result.size()),
                () -> Assertions.assertEquals("jan@gmail.com", result.get(0).email()),
                () -> Assertions.assertEquals("Anna", result.get(1).firstName())
        );
    }

    @Test
    void getUser_UserExists_UserReturned() {
        // given
        User user = createUser(1L, "jan@gmail.com", "Jan");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // when
        UserDTO result = userService.getUser(1L);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(1L, result.id()),
                () -> Assertions.assertEquals("jan@gmail.com", result.email()),
                () -> Assertions.assertEquals("Jan", result.firstName())
        );
    }

    @Test
    void addUser_ValidData_UserAdded() {
        // given
        CreateUserDTO dto = new CreateUserDTO("jan@gmail.com", "password123", "Jan", "Kowalski", "123456789");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        // when
        UserDTO result = userService.addUser(dto);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(1L, result.id()),
                () -> Assertions.assertEquals("jan@gmail.com", result.email()),
                () -> Assertions.assertEquals("Jan", result.firstName()),
                () -> Assertions.assertEquals("Kowalski", result.lastName())
        );
        verify(userRepository).save(any(User.class));
    }

    @Test
    void modifyUser_ValidData_UserUpdated() {
        // given
        User user = createUser(1L, "jan@gmail.com", "Jan");
        UpdateUserDTO dto = new UpdateUserDTO("Janusz", "Nowak", "987654321");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        // when
        UserDTO result = userService.modifyUser(1L, dto);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals("Janusz", result.firstName()),
                () -> Assertions.assertEquals("Nowak", result.lastName()),
                () -> Assertions.assertEquals("987654321", result.phoneNumber()),
                () -> Assertions.assertEquals("jan@gmail.com", result.email()),
                () -> Assertions.assertEquals("password123", user.getPassword())
        );
        verify(userRepository).save(user);
    }

    @Test
    void removeUser_UserExists_UserRemoved() {
        // given
        User user = createUser(1L, "jan@gmail.com", "Jan");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(1L)).thenReturn(false);

        // when
        userService.removeUser(1L);

        // then
        verify(userRepository).delete(user);
    }

    @Test
    void getUser_UserNotFound_ExceptionThrown() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> userService.getUser(99L));

        // then
        Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void addUser_EmailAlreadyExists_ExceptionThrown() {
        // given
        CreateUserDTO dto = new CreateUserDTO("jan@gmail.com", "password123", "Jan", "Kowalski", "123456789");
        when(userRepository.existsByEmail(dto.email())).thenReturn(true);

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> userService.addUser(dto));

        // then
        Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void removeUser_HasPatientProfile_ExceptionThrown() {
        // given
        User user = createUser(1L, "jan@gmail.com", "Jan");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(1L)).thenReturn(true);

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> userService.removeUser(1L));

        // then
        Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).delete(any(User.class));
    }

    private User createUser(Long id, String email, String firstName) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setPassword("password123");
        user.setFirstName(firstName);
        user.setLastName("Kowalski");
        user.setPhoneNumber("123456789");
        return user;
    }
}