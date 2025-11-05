package com.cgarcia.excercise.service.impl;

import com.cgarcia.excercise.dto.*;
import com.cgarcia.excercise.entity.*;
import com.cgarcia.excercise.repository.UserRepository;
import com.cgarcia.excercise.service.UserService;
import com.cgarcia.excercise.util.JwtUtil;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public UserResponse register(UserRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            throw new RuntimeException("El correo ya registrado");
        });

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setId(UUID.randomUUID().toString());
        // Generate JWT token
        String token = jwtUtil.generateToken(request.getEmail());
        user.setToken(token);
        user.setCreated(LocalDateTime.now());
        user.setModified(LocalDateTime.now());
        user.setLastLogin(LocalDateTime.now());
        user.setActive(true);
        if (request.getPhones() != null) {
            List<Phone> phones = request.getPhones().stream()
                    .map(this::mapPhone)
                    .collect(Collectors.toList());
            phones.forEach(p -> p.setUser(user));
            user.setPhones(phones);
        }

        User saved = userRepository.save(user);

        return UserResponse.builder()
                .id(saved.getId())
                .created(saved.getCreated())
                .modified(saved.getModified())
                .lastLogin(saved.getLastLogin())
                .token(saved.getToken())
                .active(saved.isActive())
                .build();
    }

    private Phone mapPhone(PhoneRequest req) {
        return Phone.builder()
                .number(req.getNumber())
                .citycode(req.getCitycode())
                .contrycode(req.getContrycode())
                .build();
    }
}
