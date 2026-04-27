//package ru.elizsir.dealershipSystem;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.*;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.SparePartRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.SparePartResponseDTO;
//
//import java.util.Set;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class CatalogControllerTests extends BaseIntegrationTests {
//
//    private UUID carModelId;
//    private UUID wheelsId;
//    private UUID transmissionId;
//    private UUID rudderId;
//    private UUID interiorId;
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
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarModelRequestDTO> entity = new HttpEntity<>(modelRequest, headers);
//
//        ResponseEntity<CarModelResponseDTO> modelResponse = restTemplate.exchange(
//                "/api/v1/catalog/car-models",
//                HttpMethod.POST,
//                entity,
//                CarModelResponseDTO.class
//        );
//        carModelId = modelResponse.getBody().getCarModelId();
//        createdCarModel.add(carModelId);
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
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        UUID id = response.getBody().getSparePartId();
//        createdSparePart.add(id);
//        return id;
//    }
//
//    @Test
//    void shouldCreateCar_whenValidRequest() {
//        // Arrange
//        CarRequestDTO request = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                null, null, null, null
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                CarResponseDTO.class
//        );
//
//        createdCar.add(response.getBody().getCarId());
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getCarId()).isNotNull();
//        assertThat(response.getBody().getCarModelId()).isEqualTo(carModelId);
//        assertThat(response.getBody().getFuel()).isEqualTo("DIESEL");
//        assertThat(response.getBody().getVehicleDrive()).isEqualTo("FRONT");
//        assertThat(response.getBody().getTarget()).isEqualTo("STOCK");
//        assertThat(response.getBody().getCost()).isEqualTo(5000000.0);
//        assertThat(response.getBody().getColor()).isEqualTo("WHITE");
//    }
//
//    @Test
//    void shouldReturnForbidden_whenCreatingCarWithoutAdminRole() {
//        // Arrange
//        CarRequestDTO request = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                null, null, null, null
//        );
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                CarResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldReturnBadRequest_whenFuelIsInvalid() {
//        // Arrange
//        CarRequestDTO request = new CarRequestDTO(
//                carModelId, "INVALID_FUEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                wheelsId, transmissionId, rudderId, interiorId
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
//    }
//
//    @Test
//    void shouldReturnConflict_whenWheelsAreIncompatibleWithCarModel() {
//        // Arrange
//        SparePartRequestDTO request = new SparePartRequestDTO(
//                90000.0, "wheels", "incompatible_wheels", Set.of()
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
//
//        UUID incompatibleWheelsId = response.getBody().getSparePartId();
//        createdSparePart.add(incompatibleWheelsId);
//
//        CarRequestDTO carRequest = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                incompatibleWheelsId, transmissionId, rudderId, interiorId
//        );
//
//        HttpEntity<CarRequestDTO> carEntity = new HttpEntity<>(carRequest, headers);
//
//        ResponseEntity<String> carResponse = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                carEntity,
//                String.class
//        );
//
//        // Assert
//        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
//    }
//
//    @Test
//    void shouldReturnListOfCars_whenFindAll() {
//        // Act
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        ResponseEntity<CarResponseDTO[]> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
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
//    void shouldReturnCar_whenCarExists() {
//        // Arrange
//        CarResponseDTO created = createTestCar();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/cars/" + created.getCarId(),
//                HttpMethod.GET,
//                entity,
//                CarResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getCarId()).isEqualTo(created.getCarId());
//    }
//
//    @Test
//    void shouldReturnNotFound_whenCarDoesNotExist() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/catalog/cars/" + nonExistentId,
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
//    void shouldDeleteCar_whenCarExists() {
//        // Arrange
//        CarResponseDTO created = createTestCar();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/catalog/cars/" + created.getCarId(),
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
//    void shouldReturnForbidden_whenDeletingCarWithoutAdminRole() {
//        // Arrange
//        CarResponseDTO created = createTestCar();
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/catalog/cars/" + created.getCarId(),
//                HttpMethod.DELETE,
//                entity,
//                Void.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldReturnOnlyCarsWithSpecifiedColor_whenColorFilterApplied() {
//        // Arrange
//        createTestCarWithColor("WHITE");
//        createTestCarWithColor("BLACK");
//        createTestCarWithColor("WHITE");
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<CarResponseDTO[]> response = restTemplate.exchange(
//                "/api/v1/catalog/cars?colors=WHITE",
//                HttpMethod.GET,
//                entity,
//                CarResponseDTO[].class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        for (CarResponseDTO car : response.getBody()) {
//            assertThat(car.getColor()).isEqualTo("WHITE");
//        }
//    }
//
//    private CarResponseDTO createTestCar() {
//        CarRequestDTO request = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                null, null, null, null
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                CarResponseDTO.class
//        );
//        createdCar.add(response.getBody().getCarId());
//        return response.getBody();
//    }
//
//    private CarResponseDTO createTestCarWithColor(String color) {
//        CarRequestDTO request = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, color,
//                null, null, null, null
//        );
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<CarRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        ResponseEntity<CarResponseDTO> response = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                entity,
//                CarResponseDTO.class
//        );
//        createdCar.add(response.getBody().getCarId());
//        return response.getBody();
//    }
//}