package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;

import java.util.List;
import java.util.UUID;

public interface UsersService {
    UserResponseDTO saveUser(UUID id, UserRequestDTO userDTO);
    void deleteUserById(UUID id);
    UserResponseDTO restoreUserById(UUID id);
    UserResponseDTO findUserById(UUID id);
    List<UserResponseDTO> findAllUsers();
}