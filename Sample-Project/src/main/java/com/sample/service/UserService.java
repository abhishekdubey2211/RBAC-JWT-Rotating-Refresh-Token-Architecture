package com.sample.service;

import com.sample.model.dto.UserCreateRequestDTO;
import com.sample.model.dto.UserResponseDTO;

public interface UserService {

    UserResponseDTO createUser(UserCreateRequestDTO userDTO) throws Exception;
}