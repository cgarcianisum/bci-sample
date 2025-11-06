package com.cgarcia.excercise.service.impl;

import com.cgarcia.excercise.dto.PhoneRequest;
import com.cgarcia.excercise.dto.UserRequest;
import com.cgarcia.excercise.dto.UserResponse;
import com.cgarcia.excercise.entity.Phone;
import com.cgarcia.excercise.entity.User;
import com.cgarcia.excercise.repository.UserRepository;
import com.cgarcia.excercise.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // 1) Registro exitoso
    @Test
    void register_success() {
        // Arrange
        UserRequest req = new UserRequest();
        req.setName("Juan");
        req.setEmail("juan@test.com");
        req.setPassword("Password1");

        PhoneRequest phoneReq = new PhoneRequest();
        phoneReq.setCitycode("1");
        phoneReq.setContrycode("57");
        phoneReq.setNumber("1234567");

        req.setPhones(Collections.singletonList(phoneReq));

        when(userRepository.findByEmail("juan@test.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("Password1")).thenReturn("ENCODED");
        when(jwtUtil.generateToken("juan@test.com")).thenReturn("TOKEN123");

        // captura el usuario guardado
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return u; // return same instance
        });

        // Act
        UserResponse response = userService.register(req);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("TOKEN123", response.getToken());

        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();

        assertEquals("Juan", saved.getName());
        assertEquals("juan@test.com", saved.getEmail());
        assertEquals("ENCODED", saved.getPassword());
        assertTrue(saved.isActive());
        assertEquals(1, saved.getPhones().size());

        Phone savedPhone = saved.getPhones().get(0);
        assertEquals("1", savedPhone.getCitycode());
        assertEquals("57", savedPhone.getContrycode());
        assertEquals("1234567", savedPhone.getNumber());
        assertEquals(saved, savedPhone.getUser());
    }


    // 2) Email duplicado
    @Test
    void register_emailAlreadyExists() {
        UserRequest req = new UserRequest();
        req.setEmail("existing@test.com");

        when(userRepository.findByEmail("existing@test.com"))
                .thenReturn(Optional.of(new User()));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            userService.register(req);
        });

        assertEquals("El correo ya registrado", ex.getMessage());
    }

    // 3) Debe encriptar contraseña
    @Test
    void register_shouldEncryptPassword() {
        UserRequest req = new UserRequest();
        req.setName("Test");
        req.setEmail("test@test.com");
        req.setPassword("Password1");
        req.setPhones(Collections.emptyList());

        when(userRepository.findByEmail(req.getEmail()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("Password1")).thenReturn("HASHED");
        when(jwtUtil.generateToken(req.getEmail())).thenReturn("JWT123");

        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.register(req);

        assertNotNull(response);
        assertEquals("JWT123", response.getToken());

        verify(passwordEncoder).encode("Password1");
    }
}
