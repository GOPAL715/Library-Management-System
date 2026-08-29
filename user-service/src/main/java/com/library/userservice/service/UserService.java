package com.library.userservice.service;

import com.library.userservice.dto.UserRequestDTO;
import com.library.userservice.dto.UserResponseDTO;
import org.springframework.data.domain.Page;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);
    UserResponseDTO updateUser(Long id, UserRequestDTO request);
    void deleteUser(Long id);
    UserResponseDTO getUserById(Long id);
    Page<UserResponseDTO> getAllUsers(String search, int page, int size, String sortBy, String direction);
}
