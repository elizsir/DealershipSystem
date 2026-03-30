package ru.elizsir.dealershipSystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class UsersControllerTests extends BaseIntegrationTests {

    private String name;
    private String password;
    private String role;

    @BeforeEach
    void setUp() {
        name = "Тестовый Пользователь " + System.currentTimeMillis();
        password = "password123";
        role = "CLIENT";
    }

    @Test
    void shouldCreateUser_whenValidRequest() {
        // Arrange
        UserRequestDTO request = new UserRequestDTO(
                name,
                password,
                role
        );

        // Act
        ResponseEntity<UserResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/users", request, UserResponseDTO.class
        );

        createdUser.add(response.getBody().getId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo(name);
        assertThat(response.getBody().getPassword()).isEqualTo(password);
        assertThat(response.getBody().getRole()).isEqualTo(role);
        assertThat(response.getBody().getCreatedAt()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnBadRequest_whenRoleIsInvalid() {
        // Arrange
        UserRequestDTO request = new UserRequestDTO(
                name,
                password,
                "INVALID_ROLE"
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/users", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnBadRequest_whenNameIsEmpty() {
        // Arrange
        UserRequestDTO request = new UserRequestDTO(
                "",
                password,
                role
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/users", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnBadRequest_whenPasswordIsEmpty() {
        // Arrange
        UserRequestDTO request = new UserRequestDTO(
                name,
                "",
                role
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/users", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnListOfUsers_whenFindAll() {
        // Act
        ResponseEntity<UserResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/users", UserResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnUser_whenUserExists() {
        // Arrange
        UserResponseDTO created = createTestUser();

        // Act
        ResponseEntity<UserResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/users/" + created.getId(), UserResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(created.getId());
    }

    @Test
    void shouldReturnNotFound_whenUserDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/users/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdateUser_whenValidUpdateRequest() {
        // Arrange
        UserResponseDTO created = createTestUser();

        String newName = "Обновленный Пользователь " + System.currentTimeMillis();
        String newPassword = "newpassword456";
        String newRole = "MANAGER";

        UserRequestDTO updateRequest = new UserRequestDTO(
                newName,
                newPassword,
                newRole
        );

        // Act
        ResponseEntity<UserResponseDTO> response = restTemplate.exchange(
                "/api/v1/users/" + created.getId(),
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                UserResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo(newName);
        assertThat(response.getBody().getPassword()).isEqualTo(newPassword);
        assertThat(response.getBody().getRole()).isEqualTo(newRole);
    }

    @Test
    void shouldDeleteUser_whenUserExists() {
        // Arrange
        UserResponseDTO created = createTestUser();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/users/" + created.getId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentUser() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/users/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private UserResponseDTO createTestUser() {
        String uniqueName = "Тестовый Пользователь " + System.currentTimeMillis();

        UserRequestDTO request = new UserRequestDTO(
                uniqueName,
                password,
                role
        );

        ResponseEntity<UserResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/users", request, UserResponseDTO.class
        );

        UserResponseDTO userResponse = response.getBody();
        createdUser.add(userResponse.getId());

        return userResponse;
    }
}