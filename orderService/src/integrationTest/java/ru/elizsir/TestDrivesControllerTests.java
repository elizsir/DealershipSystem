package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.application.dto.response.TestDriveResponseDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class TestDrivesControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/test-drives";

    @Test
    void shouldCreateTestDriveRequest_whenValidRequest() {
        // Arrange
        UUID carId = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO request = new TestDriveRequestDTO(carId, startTime);
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(request, headers);

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                TestDriveResponseDTO.class
        );

        createdTestDriveRequest.add(response.getBody().getRequestId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRequestId()).isNotNull();
        assertThat(response.getBody().getClientId()).isNotNull();
        assertThat(response.getBody().getCarId()).isEqualTo(carId);
        assertThat(response.getBody().getStartTime()).isEqualTo(startTime);
        assertThat(response.getBody().getCreatedAt()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        UUID carId = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        TestDriveRequestDTO request = new TestDriveRequestDTO(carId, startTime);

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                BASE_URL,
                request,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldReturnListOfTestDriveRequests_whenAuthenticated() {
        // Arrange
        createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<List<TestDriveResponseDTO>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnTestDriveRequest_whenOwnerRequests() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getRequestId(),
                HttpMethod.GET,
                entity,
                TestDriveResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRequestId()).isEqualTo(created.getRequestId());
    }

    @Test
    void shouldReturnNotFound_whenTestDriveRequestDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + nonExistentId,
                HttpMethod.GET,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesTestDriveRequest() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getRequestId(),
                HttpMethod.DELETE,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldApproveTestDrive_whenManagerApproves() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(managerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/approve/" + created.getRequestId(),
                HttpMethod.PUT,
                entity,
                TestDriveResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserApprovesTestDrive() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/approve/" + created.getRequestId(),
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldCancelTestDrive_whenOwnerCancels() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/cancel/" + created.getRequestId(),
                HttpMethod.PUT,
                entity,
                TestDriveResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenManagerCancelsTestDrive() {
        // Arrange
        TestDriveResponseDTO created = createTestDriveRequest();
        HttpHeaders headers = createAuthHeaders(managerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/cancel/" + created.getRequestId(),
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private TestDriveResponseDTO createTestDriveRequest() {
        UUID carId = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        TestDriveRequestDTO request = new TestDriveRequestDTO(carId, startTime);

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                TestDriveResponseDTO.class
        );

        createdTestDriveRequest.add(response.getBody().getRequestId());
        return response.getBody();
    }
}