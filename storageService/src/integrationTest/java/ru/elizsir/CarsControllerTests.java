package ru.elizsir;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class CarsControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/cars";

    private UUID carModelId;
    private UUID wheelsId;
    private UUID transmissionId;
    private UUID rudderId;
    private UUID interiorId;

    @BeforeEach
    void setUp() {
        wheelsId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        transmissionId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        rudderId = UUID.fromString("33333333-3333-3333-3333-333333333333");
        interiorId = UUID.fromString("44444444-4444-4444-4444-444444444444");

        CarModelRequestDTO modelRequest = new CarModelRequestDTO(
                "Sedan", 150, 2000, "Toyota", "Camry",
                wheelsId, transmissionId, rudderId, interiorId, 2500000.00,
                "PETROL", "FRONT_WHEEL_DRIVE"
        );

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(modelRequest, headers);

        ResponseEntity<CarModelResponseDTO> modelResponse = restTemplate.exchange(
                "/api/v1/car-models",
                HttpMethod.POST,
                entity,
                CarModelResponseDTO.class
        );

        if (modelResponse.getBody() != null) {
            carModelId = modelResponse.getBody().getCarModelId();
            createdCarModel.add(carModelId);
        }
    }

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        CarRequestDTO request = createRequest();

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
    void shouldReturnForbidden_whenUserCreatesCar() {
        // Arrange
        CarRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);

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
    void shouldUpdateCar_whenValidRequest() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        CarRequestDTO updateRequest = new CarRequestDTO(
                carModelId, "FREE", "BLACK",
                wheelsId, transmissionId, rudderId, interiorId
        );
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.PUT,
                entity,
                CarResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getColor()).isEqualTo("BLACK");
    }

    @Test
    void shouldReturnForbidden_whenUserUpdatesCar() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        CarRequestDTO updateRequest = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldDeleteCar_whenAdminDeletes() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesCar() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.DELETE,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldRestoreCar_whenAdminRestores() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.PATCH,
                entity,
                CarResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnForbidden_whenUserRestoresCar() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders adminHeaders = createAuthHeaders(adminToken);
        HttpEntity<Void> adminEntity = new HttpEntity<>(adminHeaders);

        restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.DELETE,
                adminEntity,
                Void.class
        );

        HttpHeaders userHeaders = createAuthHeaders(userToken);
        HttpEntity<Void> userEntity = new HttpEntity<>(userHeaders);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.PATCH,
                userEntity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnCar_whenExists() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + created.getCarId(),
                HttpMethod.GET,
                entity,
                CarResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarId()).isEqualTo(created.getCarId());
    }

    @Test
    void shouldReturnNotFound_whenCarDoesNotExist() {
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
    void shouldReturnAllCars_whenAuthenticated() {
        // Arrange
        createCar();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<List<CarResponseDTO>> response = restTemplate.exchange(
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
    void shouldAddCarForTestDrive_whenAdminOrManager() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(managerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/test-drive/" + created.getCarId(),
                HttpMethod.PUT,
                entity,
                CarResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserAddsCarForTestDrive() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/test-drive/" + created.getCarId(),
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldDeleteCarForTestDrive_whenAdminOrManager() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(managerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                BASE_URL + "/test-drive/" + created.getCarId(),
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesCarForTestDrive() {
        // Arrange
        CarResponseDTO created = createCar();
        if (created == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/test-drive/" + created.getCarId(),
                HttpMethod.DELETE,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnAllCarsForTestDrives_whenAuthenticated() {
        // Arrange
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<List<CarResponseDTO>> response = restTemplate.exchange(
                BASE_URL + "/test-drives",
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    private CarRequestDTO createRequest() {
        return new CarRequestDTO(
                carModelId,
                "FREE",
                "WHITE",
                wheelsId,
                transmissionId,
                rudderId,
                interiorId
        );
    }

    private CarResponseDTO createCar() {
        CarRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                CarResponseDTO.class
        );

        if (response.getBody() != null) {
            createdCar.add(response.getBody().getCarId());
            return response.getBody();
        }
        return null;
    }
}