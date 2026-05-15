package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class CarModelsControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/car-models";

    private UUID getWheelsId() {
        return UUID.fromString("11111111-1111-1111-1111-111111111111");
    }

    private UUID getTransmissionId() {
        return UUID.fromString("22222222-2222-2222-2222-222222222222");
    }

    private UUID getRudderId() {
        return UUID.fromString("33333333-3333-3333-3333-333333333333");
    }

    private UUID getInteriorId() {
        return UUID.fromString("44444444-4444-4444-4444-444444444444");
    }

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        CarModelRequestDTO request = createRequest();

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
    void shouldReturnForbidden_whenUserCreatesCarModel() {
        // Arrange
        CarModelRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(request, headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldUpdateCarModel_whenValidRequest() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        CarModelRequestDTO updateRequest = new CarModelRequestDTO(
                "SUV", 200, 2500, "BMW", "X6",
                getWheelsId(), getTransmissionId(), getRudderId(), getInteriorId(), 6000000.00,
                "PETROL", "FOUR_WHEEL_DRIVE"
        );
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<CarModelResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.PUT,
                entity,
                CarModelResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getModel()).isEqualTo("X6");
        assertThat(response.getBody().getBaseCost()).isEqualTo(6000000.00);
    }

    @Test
    void shouldReturnForbidden_whenUserUpdatesCarModel() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        CarModelRequestDTO updateRequest = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldDeleteCarModel_whenAdminDeletes() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesCarModel() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.DELETE,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldRestoreCarModel_whenAdminRestores() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        ResponseEntity<CarModelResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.PATCH,
                entity,
                CarModelResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnForbidden_whenUserRestoresCarModel() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        HttpHeaders adminHeaders = createAuthHeaders(adminToken);
        HttpEntity<Void> adminEntity = new HttpEntity<>(adminHeaders);

        restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.DELETE,
                adminEntity,
                Void.class
        );

        HttpHeaders userHeaders = createAuthHeaders(userToken);
        HttpEntity<Void> userEntity = new HttpEntity<>(userHeaders);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.PATCH,
                userEntity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnCarModel_whenExists() {
        // Arrange
        CarModelResponseDTO created = createCarModel();
        if (created == null) {
            return;
        }

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<CarModelResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarModelId(),
                HttpMethod.GET,
                entity,
                CarModelResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarModelId()).isEqualTo(created.getCarModelId());
    }

    @Test
    void shouldReturnNotFound_whenCarModelDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        HttpHeaders headers = createAuthHeaders(userToken);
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
    void shouldReturnAllCarModels_whenAuthenticated() {
        // Arrange
        createCarModel();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<List<CarModelResponseDTO>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    private CarModelRequestDTO createRequest() {
        return new CarModelRequestDTO(
                "Sedan",
                150,
                2000,
                "Toyota",
                "Camry",
                getWheelsId(),
                getTransmissionId(),
                getRudderId(),
                getInteriorId(),
                2500000.00,
                "PETROL",
                "FRONT_WHEEL_DRIVE"
        );
    }

    private CarModelResponseDTO createCarModel() {
        CarModelRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<CarModelResponseDTO> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                CarModelResponseDTO.class
        );

        if (response.getBody() != null) {
            createdCarModel.add(response.getBody().getCarModelId());
            return response.getBody();
        }
        return null;
    }
}