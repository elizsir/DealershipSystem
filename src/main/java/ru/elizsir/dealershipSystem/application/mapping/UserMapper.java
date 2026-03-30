package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;
import ru.elizsir.dealershipSystem.domain.enums.UserRole;
import ru.elizsir.dealershipSystem.domain.users.User;

@AllArgsConstructor
@Component
public class UserMapper {
    private final ModelMapper modelMapper;

    public User toModel(UserRequestDTO userRequestDTO) {
        return User.builder()
                .role(modelMapper.map(userRequestDTO.getRole(), UserRole.class))
                .name(userRequestDTO.getName())
                .password(userRequestDTO.getPassword())
                .build();
    }

    public UserResponseDTO toDTO(User user){
        return new UserResponseDTO(user.getName(), user.getPassword(), user.getRole().name(), user.getId(), user.getCreatedAt().toString(), user.getUpdatedAt().toString(), user.isDeleted());
    }
}