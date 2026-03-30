package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.application.contracts.UsersService;
import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;
import ru.elizsir.dealershipSystem.application.mapping.UserMapper;
import ru.elizsir.dealershipSystem.domain.exceptions.DomainValidationException;
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.UsersStorage;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class UsersServiceImpl implements UsersService {
    private final UsersStorage usersStorage;
    private final UserMapper userMapper;

    @Override
    public UserResponseDTO saveUser(UUID id, UserRequestDTO userDTO) {
        if (userDTO.getName().isEmpty()){
            throw new DomainValidationException("Name cannot be null or empty");
        }

        if (userDTO.getPassword().isEmpty()){
            throw new DomainValidationException("Password cannot be null or empty");
        }

        User user = userMapper.toModel(userDTO);

        if (id != null){
            if (usersStorage.findById(id).isEmpty()){
                throw new SearchException("User not found");
            } else{
                user = User.builder()
                        .role(user.getRole())
                        .name(user.getName())
                        .id(id)
                        .password(user.getPassword())
                        .createdAt(usersStorage.findById(id).get().getCreatedAt())
                        .build();
            }
        }

        User result = usersStorage.save(user);

        return userMapper.toDTO(usersStorage.findById(result.getId()).get());
    }

    @Override
    public void deleteUserById(UUID id) {
        if (usersStorage.findById(id).isEmpty()){
            throw new SearchException("User not found");
        }

        User user = usersStorage.findById(id).get();

        user.setDeleted(true);

        usersStorage.save(user);
    }

    @Override
    public UserResponseDTO restoreUserById(UUID id) {
        if (usersStorage.findById(id).isEmpty()){
            throw new SearchException("User not found");
        }

        User user = usersStorage.findById(id).get();
        user.setDeleted(false);

        return userMapper.toDTO(usersStorage.save(user));
    }

    @Override
    public UserResponseDTO findUserById(UUID id) {
        if (usersStorage.findById(id).isEmpty()){
            throw new SearchException("User not found");
        }

        return userMapper.toDTO(usersStorage.findById(id).get());
    }

    @Override
    public List<UserResponseDTO> findAllUsers() {
        return usersStorage.findAll().stream().map(userMapper::toDTO).toList();
    }
}