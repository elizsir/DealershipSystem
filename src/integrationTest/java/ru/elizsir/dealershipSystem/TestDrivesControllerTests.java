//package ru.elizsir.dealershipSystem;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.*;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.SparePartRequestDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.request.TestDriveRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.SparePartResponseDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.response.TestDriveResponseDTO;
//
//import java.time.LocalDateTime;
//import java.util.Set;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class TestDrivesControllerTests extends BaseIntegrationTests {
//
//    private UUID carModelId;
//    private UUID wheelsId;
//    private UUID transmissionId;
//    private UUID rudderId;
//    private UUID interiorId;
//    private UUID carId;
//
//    @BeforeEach
//    void setUp() {
//        wheelsId = createSparePart("wheels", "test_wheels");
//        transmissionId = createSparePart("transmission", "test_transmission");
//        rudderId = createSparePart("rudder", "test_rudder");
//        interiorId = createSparePart("interior", "test_interior");
//
//        CarModelRequestDTO modelRequest = new CarModelRequestDTO(
//                "sedan", 150, 2000, "BMW", "X5",
//                wheelsId, transmissionId, rudderId, interiorId, 5000000.00
//        );
//
//        HttpHeaders adminHeaders = createAuthHeaders(adminToken);
//        HttpEntity<CarModelRequestDTO> modelEntity = new HttpEntity<>(modelRequest, adminHeaders);
//
//        ResponseEntity<CarModelResponseDTO> modelResponse = restTemplate.exchange(
//                "/api/v1/catalog/car-models",
//                HttpMethod.POST,
//                modelEntity,
//                CarModelResponseDTO.class
//        );
//
//        carModelId = modelResponse.getBody().getCarModelId();
//        createdCarModel.add(carModelId);
//
//        SparePartRequestDTO wheelsUpdateRequest = new SparePartRequestDTO(90000.0, "wheels", "test_wheels", Set.of(carModelId));
//        HttpEntity<SparePartRequestDTO> wheelsEntity = new HttpEntity<>(wheelsUpdateRequest, adminHeaders);
//        restTemplate.exchange("/api/v1/catalog/spare-parts/" + wheelsId, HttpMethod.PUT, wheelsEntity, SparePartResponseDTO.class);
//
//        SparePartRequestDTO transmissionUpdateRequest = new SparePartRequestDTO(90000.0, "transmission", "test_transmission", Set.of(carModelId));
//        HttpEntity<SparePartRequestDTO> transmissionEntity = new HttpEntity<>(transmissionUpdateRequest, adminHeaders);
//        restTemplate.exchange("/api/v1/catalog/spare-parts/" + transmissionId, HttpMethod.PUT, transmissionEntity, SparePartResponseDTO.class);
//
//        SparePartRequestDTO rudderUpdateRequest = new SparePartRequestDTO(90000.0, "rudder", "test_rudder", Set.of(carModelId));
//        HttpEntity<SparePartRequestDTO> rudderEntity = new HttpEntity<>(rudderUpdateRequest, adminHeaders);
//        restTemplate.exchange("/api/v1/catalog/spare-parts/" + rudderId, HttpMethod.PUT, rudderEntity, SparePartResponseDTO.class);
//
//        SparePartRequestDTO interiorUpdateRequest = new SparePartRequestDTO(90000.0, "interior", "test_interior", Set.of(carModelId));
//        HttpEntity<SparePartRequestDTO> interiorEntity = new HttpEntity<>(interiorUpdateRequest, adminHeaders);
//        restTemplate.exchange("/api/v1/catalog/spare-parts/" + interiorId, HttpMethod.PUT, interiorEntity, SparePartResponseDTO.class);
//    }
//
//    private UUID createSparePart(String category, String model) {
//        SparePartRequestDTO request = new SparePartRequestDTO(
//                90000.0, category, model, Set.of()
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<SparePartRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/spare-parts",
//                HttpMethod.POST,
//                entity,
//                SparePartResponseDTO.class
//        );
//        UUID id = response.getBody().getSparePartId();
//        createdSparePart.add(id);
//        return id;
//    }
//
//    @Test
//    void shouldCreateTestDriveRequest_whenValidRequest() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//
//        TestDriveRequestDTO request = new TestDriveRequestDTO(carId, startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                entity,
//                TestDriveResponseDTO.class
//        );
//
//        createdTestDriveRequest.add(response.getBody().getRequestId());
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getRequestId()).isNotNull();
//        assertThat(response.getBody().getClientId()).isNotNull();
//        assertThat(response.getBody().getCarId()).isEqualTo(carId);
//        assertThat(response.getBody().getStartTime()).isEqualTo(startTime);
//        assertThat(response.getBody().getCreatedAt()).isNotNull();
//        assertThat(response.getBody().isDeleted()).isFalse();
//    }
//
//    @Test
//    void shouldReturnBadRequest_whenCarIsAlreadyBooked() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//
//        TestDriveRequestDTO firstRequest = new TestDriveRequestDTO(carId, startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(firstRequest, headers);
//
//        ResponseEntity<TestDriveResponseDTO> firstResponse = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                entity,
//                TestDriveResponseDTO.class
//        );
//        createdTestDriveRequest.add(firstResponse.getBody().getRequestId());
//        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//
//        // Act
//        TestDriveRequestDTO secondRequest = new TestDriveRequestDTO(carId, startTime.plusMinutes(15));
//        HttpEntity<TestDriveRequestDTO> secondEntity = new HttpEntity<>(secondRequest, headers);
//
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                secondEntity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
//    }
//
//    @Test
//    void shouldCreateTestDriveRequest_whenTimeIsMoreThan30MinutesAfterPrevious() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//
//        TestDriveRequestDTO firstRequest = new TestDriveRequestDTO(carId, startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(firstRequest, headers);
//
//        ResponseEntity<TestDriveResponseDTO> firstResponse = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                entity,
//                TestDriveResponseDTO.class
//        );
//        createdTestDriveRequest.add(firstResponse.getBody().getRequestId());
//        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//
//        // Act
//        TestDriveRequestDTO secondRequest = new TestDriveRequestDTO(carId, startTime.plusHours(1));
//        HttpEntity<TestDriveRequestDTO> secondEntity = new HttpEntity<>(secondRequest, headers);
//
//        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                secondEntity,
//                TestDriveResponseDTO.class
//        );
//        createdTestDriveRequest.add(response.getBody().getRequestId());
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        assertThat(response.getBody()).isNotNull();
//    }
//
//    @Test
//    void shouldReturnNotFound_whenCarDoesNotExist() {
//        // Arrange
//        UUID nonExistentCarId = UUID.randomUUID();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//
//        TestDriveRequestDTO request = new TestDriveRequestDTO(nonExistentCarId, startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    @Test
//    void shouldReturnListOfTestDriveRequests_whenFindAll() {
//        // Act
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        ResponseEntity<TestDriveResponseDTO[]> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.GET,
//                entity,
//                TestDriveResponseDTO[].class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//    }
//
//    @Test
//    void shouldReturnTestDriveRequest_whenRequestExists() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//        TestDriveResponseDTO created = createTestDriveRequest(startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests/" + created.getRequestId(),
//                HttpMethod.GET,
//                entity,
//                TestDriveResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getRequestId()).isEqualTo(created.getRequestId());
//    }
//
//    @Test
//    void shouldReturnNotFound_whenTestDriveRequestDoesNotExist() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests/" + nonExistentId,
//                HttpMethod.GET,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    @Test
//    void shouldUpdateTestDriveRequest_whenValidUpdateRequest() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//        TestDriveResponseDTO created = createTestDriveRequest(startTime);
//
//        LocalDateTime newStartTime = startTime.plusDays(2);
//        TestDriveRequestDTO updateRequest = new TestDriveRequestDTO(carId, newStartTime);
//
//        HttpHeaders headers = createAuthHeaders(adminToken); // @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(updateRequest, headers);
//
//        // Act
//        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests/" + created.getRequestId(),
//                HttpMethod.PUT,
//                entity,
//                TestDriveResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getStartTime()).isEqualTo(newStartTime);
//    }
//
//    @Test
//    void shouldDeleteTestDriveRequest_whenRequestExists() {
//        // Arrange
//        createCarForTestDrive();
//        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
//        TestDriveResponseDTO created = createTestDriveRequest(startTime);
//
//        HttpHeaders headers = createAuthHeaders(adminToken); // @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests/" + created.getRequestId(),
//                HttpMethod.DELETE,
//                entity,
//                Void.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenDeletingNonExistentTestDriveRequest() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests/" + nonExistentId,
//                HttpMethod.DELETE,
//                entity,
//                Void.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    @Test
//    void shouldReturnListOfCarsForTestDrives_whenFindAll() {
//        // Arrange
//        createCarForTestDrive();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO[]> response = restTemplate.exchange(
//                "/api/v1/test-drives/cars",
//                HttpMethod.GET,
//                entity,
//                CarResponseDTO[].class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//    }
//
//    @Test
//    void shouldReturnCarForTestDrive_whenCarExists() {
//        // Arrange
//        createCarForTestDrive();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/cars/" + carId,
//                HttpMethod.GET,
//                entity,
//                CarResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getCarId()).isEqualTo(carId);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenCarForTestDriveDoesNotExist() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/test-drives/cars/" + nonExistentId,
//                HttpMethod.GET,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenAddingNonExistentCarForTestDrive() {
//        // Arrange
//        UUID nonExistentCarId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/test-drives/cars/" + nonExistentCarId,
//                HttpMethod.PUT,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenDeletingNonExistentCarForTestDrive() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/test-drives/cars/" + nonExistentId,
//                HttpMethod.DELETE,
//                entity,
//                Void.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//    }
//
//    private TestDriveResponseDTO createTestDriveRequest(LocalDateTime startTime) {
//        TestDriveRequestDTO request = new TestDriveRequestDTO(carId, startTime);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<TestDriveRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        ResponseEntity<TestDriveResponseDTO> response = restTemplate.exchange(
//                "/api/v1/test-drives/requests",
//                HttpMethod.POST,
//                entity,
//                TestDriveResponseDTO.class
//        );
//
//        createdTestDriveRequest.add(response.getBody().getRequestId());
//        return response.getBody();
//    }
//
//    private void createCarForTestDrive() {
//        CarRequestDTO carRequest = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "TEST_DRIVE",
//                5000000.0, "WHITE",
//                wheelsId, transmissionId, rudderId, interiorId
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(carRequest, headers);
//
//        ResponseEntity<CarResponseDTO> carResponse = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                CarResponseDTO.class
//        );
//
//        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        carId = carResponse.getBody().getCarId();
//        createdCar.add(carId);
//    }
//}