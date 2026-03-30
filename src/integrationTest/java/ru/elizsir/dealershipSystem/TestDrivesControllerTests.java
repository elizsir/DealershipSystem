package ru.elizsir.dealershipSystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.elizsir.dealershipSystem.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.SparePartResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class TestDrivesControllerTests extends BaseIntegrationTests {

    private UUID clientId;
    private UUID carModelId;
    private UUID wheelsId;
    private UUID transmissionId;
    private UUID rudderId;
    private UUID interiorId;
    private UUID carId;

    @BeforeEach
    void setUp() {
        UserRequestDTO clientRequest = new UserRequestDTO(
                "test_client_" + System.currentTimeMillis(),
                "password123",
                "CLIENT"
        );
        ResponseEntity<UserResponseDTO> clientResponse = restTemplate.postForEntity(
                "/api/v1/users", clientRequest, UserResponseDTO.class
        );
        assertThat(clientResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        clientId = clientResponse.getBody().getId();
        createdUser.add(clientId);

        wheelsId = createSparePart("wheels", "test_wheels");
        transmissionId = createSparePart("transmission", "test_transmission");
        rudderId = createSparePart("rudder", "test_rudder");
        interiorId = createSparePart("interior", "test_interior");

        CarModelRequestDTO modelRequest = new CarModelRequestDTO(
                "sedan", 150, 2000, "BMW", "X5",
                wheelsId, transmissionId, rudderId, interiorId, 5000000.00
        );
        ResponseEntity<CarModelResponseDTO> modelResponse = restTemplate.postForEntity(
                "/api/v1/catalog/car-models", modelRequest, CarModelResponseDTO.class
        );
        assertThat(modelResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        carModelId = modelResponse.getBody().getCarModelId();
        createdCarModel.add(carModelId);

        ResponseEntity<CarModelResponseDTO> wheelsResponse = restTemplate.exchange(
                "/api/v1/catalog/spare-parts" + wheelsId,
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(new SparePartRequestDTO(90000.0, "wheels", "test_wheels", Set.of(carModelId))),
                CarModelResponseDTO.class
        );
        ResponseEntity<CarModelResponseDTO> transmissionResponse = restTemplate.exchange(
                "/api/v1/catalog/spare-parts" + wheelsId,
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(new SparePartRequestDTO(90000.0, "transmission", "test_transmission", Set.of(carModelId))),
                CarModelResponseDTO.class
        );
        ResponseEntity<CarModelResponseDTO> rudderResponse = restTemplate.exchange(
                "/api/v1/catalog/spare-parts" + wheelsId,
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(new SparePartRequestDTO(90000.0, "rudder", "test_rudder", Set.of(carModelId))),
                CarModelResponseDTO.class
        );
        ResponseEntity<CarModelResponseDTO> interiorResponse = restTemplate.exchange(
                "/api/v1/catalog/spare-parts" + wheelsId,
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(new SparePartRequestDTO(90000.0, "interior", "test_interior", Set.of(carModelId))),
                CarModelResponseDTO.class
        );
    }

    private UUID createSparePart(String category, String model) {
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, category, model, Set.of()
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID id = response.getBody().getSparePartId();
        createdSparePart.add(id);
        return id;
    }

    @Test
    void shouldCreateTestDriveRequest_whenValidRequest() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO request = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime
        );

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", request, TestDriveResponseDTO.class
        );

        createdTestDriveRequest.add(response.getBody().getRequestId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRequestId()).isNotNull();
        assertThat(response.getBody().getClientId()).isEqualTo(clientId);
        assertThat(response.getBody().getCarId()).isEqualTo(carId);
        assertThat(response.getBody().getStartTime()).isEqualTo(startTime);
        assertThat(response.getBody().getCreatedAt()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnBadRequest_whenCarIsAlreadyBooked() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO firstRequest = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime
        );

        // Act
        ResponseEntity<TestDriveResponseDTO> firstResponse = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", firstRequest, TestDriveResponseDTO.class
        );
        createdTestDriveRequest.add(firstResponse.getBody().getRequestId());

        // Assert
        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Arrange
        TestDriveRequestDTO secondRequest = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime.plusMinutes(15)
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", secondRequest, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldCreateTestDriveRequest_whenTimeIsMoreThan30MinutesAfterPrevious() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO firstRequest = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime
        );

        // Act
        ResponseEntity<TestDriveResponseDTO> firstResponse = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", firstRequest, TestDriveResponseDTO.class
        );
        createdTestDriveRequest.add(firstResponse.getBody().getRequestId());

        TestDriveRequestDTO secondRequest = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime.plusHours(1)
        );

        ResponseEntity<TestDriveResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", secondRequest, TestDriveResponseDTO.class
        );
        createdTestDriveRequest.add(response.getBody().getRequestId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnNotFound_whenClientDoesNotExist() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentClientId = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO request = new TestDriveRequestDTO(
                nonExistentClientId,
                carId,
                startTime
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFound_whenCarDoesNotExist() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentCarId = UUID.randomUUID();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        TestDriveRequestDTO request = new TestDriveRequestDTO(
                clientId,
                nonExistentCarId,
                startTime
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnListOfTestDriveRequests_whenFindAll() {
        // Arrange
        createCarForTestDrive();

        // Act
        ResponseEntity<TestDriveResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/test-drives/requests", TestDriveResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnTestDriveRequest_whenRequestExists() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        TestDriveResponseDTO created = createTestDriveRequest(startTime);

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/test-drives/requests/" + created.getRequestId(), TestDriveResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRequestId()).isEqualTo(created.getRequestId());
    }

    @Test
    void shouldReturnNotFound_whenTestDriveRequestDoesNotExist() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/test-drives/requests/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdateTestDriveRequest_whenValidUpdateRequest() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        TestDriveResponseDTO created = createTestDriveRequest(startTime);

        LocalDateTime newStartTime = startTime.plusDays(2);
        TestDriveRequestDTO updateRequest = new TestDriveRequestDTO(
                clientId,
                carId,
                newStartTime
        );

        // Act
        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
                "/api/v1/test-drives/requests/" + created.getRequestId(),
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                TestDriveResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStartTime()).isEqualTo(newStartTime);
    }

    @Test
    void shouldDeleteTestDriveRequest_whenRequestExists() {
        // Arrange
        createCarForTestDrive();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        TestDriveResponseDTO created = createTestDriveRequest(startTime);

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/test-drives/requests/" + created.getRequestId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentTestDriveRequest() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/test-drives/requests/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnListOfCarsForTestDrives_whenFindAll() {
        // Arrange
        createCarForTestDrive();

        // Act
        ResponseEntity<CarResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/test-drives/cars", CarResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnCarForTestDrive_whenCarExists() {
        // Arrange
        createCarForTestDrive();

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.getForEntity(

                "/api/v1/test-drives/cars/" + carId, CarResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarId()).isEqualTo(carId);
    }

    @Test
    void shouldReturnNotFound_whenCarForTestDriveDoesNotExist() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/test-drives/cars/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFound_whenAddingNonExistentCarForTestDrive() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentCarId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/test-drives/cars/" + nonExistentCarId,
                HttpMethod.PUT,
                null,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentCarForTestDrive() {
        // Arrange
        createCarForTestDrive();
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/test-drives/cars/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private TestDriveResponseDTO createTestDriveRequest(LocalDateTime startTime) {
        TestDriveRequestDTO request = new TestDriveRequestDTO(
                clientId,
                carId,
                startTime
        );

        ResponseEntity<TestDriveResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/test-drives/requests", request, TestDriveResponseDTO.class
        );

        createdTestDriveRequest.add(response.getBody().getRequestId());

        return response.getBody();
    }

    private void createCarForTestDrive(){
        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "TEST_DRIVE",
                5000000.0, "WHITE",
                null, null, null, null
        );
        ResponseEntity<CarResponseDTO> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, CarResponseDTO.class
        );

        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        carId = carResponse.getBody().getCarId();
        createdCar.add(carId);
    }
}