package com.cgarcia.excercise.service;

import com.cgarcia.excercise.dto.UserRequest;
import com.cgarcia.excercise.dto.UserResponse;

public interface UserService {
    UserResponse register(UserRequest request);
}
