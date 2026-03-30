package ru.elizsir.dealershipSystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.elizsir.dealershipSystem.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.SparePartResponseDTO;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class CatalogControllerTests extends BaseIntegrationTests {

    private UUID carModelId;
    private UUID wheelsId;
    private UUID transmissionId;
    private UUID rudderId;
    private UUID interiorId;

    @BeforeEach
    void setUp() {
        // Act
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
        carModelId = modelResponse.getBody().getCarModelId();
        createdCarModel.add(carModelId);
    }

    private UUID createSparePart(String category, String model) {
        // Act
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
    void shouldCreateCar_whenValidRequest() {
        // Arrange
        CarRequestDTO request = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                null, null, null, null
        );

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/cars", request, CarResponseDTO.class
        );

        createdCar.add(response.getBody().getCarId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarId()).isNotNull();
        assertThat(response.getBody().getCarModelId()).isEqualTo(carModelId);
        assertThat(response.getBody().getFuel()).isEqualTo("DIESEL");
        assertThat(response.getBody().getVehicleDrive()).isEqualTo("FRONT");
        assertThat(response.getBody().getTarget()).isEqualTo("STOCK");
        assertThat(response.getBody().getCost()).isEqualTo(5000000.0);
        assertThat(response.getBody().getColor()).isEqualTo("WHITE");
        assertThat(response.getBody().getWheelsId()).isEqualTo(wheelsId);
        assertThat(response.getBody().getTransmissionId()).isEqualTo(transmissionId);
        assertThat(response.getBody().getRudderId()).isEqualTo(rudderId);
        assertThat(response.getBody().getInteriorId()).isEqualTo(interiorId);
    }

    @Test
    void shouldReturnBadRequest_whenFuelIsInvalid() {
        // Arrange
        CarRequestDTO request = new CarRequestDTO(
                carModelId, "INVALID_FUEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                wheelsId, transmissionId, rudderId, interiorId
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/catalog/cars", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnBadRequest_whenWheelsAreIncompatibleWithCarModel() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "wheels", "incompatible_wheels", Set.of()
        );

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );

        // Arrange
        UUID incompatibleWheelsId = response.getBody().getSparePartId();
        createdSparePart.add(incompatibleWheelsId);

        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                incompatibleWheelsId, transmissionId, rudderId, interiorId
        );

        ResponseEntity<String> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, String.class
        );

        // Assert
        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldReturnBadRequest_whenTransmissionIsIncompatibleWithCarModel() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "transmission", "incompatible_transmission", Set.of()
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );
        UUID incompatibleTransmissionId = response.getBody().getSparePartId();
        createdSparePart.add(incompatibleTransmissionId);

        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                wheelsId, incompatibleTransmissionId, rudderId, interiorId
        );

        // Act
        ResponseEntity<String> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, String.class
        );

        // Assert
        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldReturnBadRequest_whenRudderIsIncompatibleWithCarModel() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "rudder", "incompatible_rudder", Set.of()
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );
        UUID incompatibleRudderId = response.getBody().getSparePartId();
        createdSparePart.add(incompatibleRudderId);

        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                wheelsId, transmissionId, incompatibleRudderId, interiorId
        );

        // Act
        ResponseEntity<String> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, String.class
        );

        // Assert
        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldReturnBadRequest_whenInteriorIsIncompatibleWithCarModel() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "interior", "incompatible_interior", Set.of()
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );
        UUID incompatibleInteriorId = response.getBody().getSparePartId();
        createdSparePart.add(incompatibleInteriorId);

        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                wheelsId, transmissionId, rudderId, incompatibleInteriorId
        );

        // Act
        ResponseEntity<String> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, String.class
        );

        // Assert
        assertThat(carResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldReturnListOfCars_whenFindAll() {
        // Act
        ResponseEntity<CarResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/catalog/cars", CarResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnCar_whenCarExists() {
        // Arrange
        CarResponseDTO created = createTestCar();

        // Act
        ResponseEntity<CarResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/catalog/cars/" + created.getCarId(), CarResponseDTO.class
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

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/catalog/cars/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldDeleteCar_whenCarExists() {
        // Arrange
        CarResponseDTO created = createTestCar();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/catalog/cars/" + created.getCarId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentCar() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/catalog/cars/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnOnlyCarsWithSpecifiedColor_whenColorFilterApplied() {
        // Arrange
        createTestCarWithColor("WHITE");
        createTestCarWithColor("BLACK");
        createTestCarWithColor("WHITE");

        // Act
        ResponseEntity<CarResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/catalog/cars?colors=WHITE", CarResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        for (CarResponseDTO car : response.getBody()) {
            assertThat(car.getColor()).isEqualTo("WHITE");
        }
    }

    @Test
    void shouldReturnOnlyCarsMatchingAllFilters_whenMultipleFiltersApplied() {
        // Arrange
        createTestCarWithColorAndFuel("WHITE", "DIESEL");
        createTestCarWithColorAndFuel("WHITE", "GASOLINE");
        createTestCarWithColorAndFuel("BLACK", "DIESEL");

        // Act
        ResponseEntity<CarResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/catalog/cars?colors=WHITE&fuels=DIESEL",
                CarResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        for (CarResponseDTO car : response.getBody()) {
            assertThat(car.getColor()).isEqualTo("WHITE");
            assertThat(car.getFuel()).isEqualTo("DIESEL");
        }
    }

    @Test
    void shouldCreateSparePart_whenValidRequest() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "wheels", "test_wheels", Set.of(carModelId)
        );

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );

        createdSparePart.add(response.getBody().getSparePartId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getSparePartId()).isNotNull();
        assertThat(response.getBody().getCost()).isEqualTo(90000.0);
        assertThat(response.getBody().getCategory()).isEqualTo("WHEELS");
        assertThat(response.getBody().getModel()).isEqualTo("test_wheels");
        assertThat(response.getBody().getCompatibleModels()).contains(carModelId);
    }

    @Test
    void shouldReturnBadRequest_whenSparePartCategoryIsInvalid() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "invalid_category", "test_wheels", Set.of(carModelId)
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnListOfSpareParts_whenFindAll() {
        // Act
        ResponseEntity<SparePartResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/catalog/spare-parts", SparePartResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnSparePart_whenSparePartExists() {
        // Arrange
        SparePartResponseDTO created = createTestSparePart();

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/catalog/spare-parts/" + created.getSparePartId(),
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getSparePartId()).isEqualTo(created.getSparePartId());
    }

    @Test
    void shouldReturnNotFound_whenSparePartDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/catalog/spare-parts/" + nonExistentId,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdateSparePart_whenValidUpdateRequest() {
        // Arrange
        SparePartResponseDTO created = createTestSparePart();
        SparePartRequestDTO updateRequest = new SparePartRequestDTO(
                100000.0, "transmission", "updated_wheels", Set.of(carModelId)
        );

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                "/api/v1/catalog/spare-parts/" + created.getSparePartId(),
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCost()).isEqualTo(100000.0);
        assertThat(response.getBody().getCategory()).isEqualTo("TRANSMISSION");
        assertThat(response.getBody().getModel()).isEqualTo("updated_wheels");
    }

    @Test
    void shouldDeleteSparePart_whenSparePartExists() {
        // Arrange
        SparePartResponseDTO created = createTestSparePart();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/catalog/spare-parts/" + created.getSparePartId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnListOfCarModels_whenFindAll() {
        // Act
        ResponseEntity<CarModelResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/catalog/car-models", CarModelResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnCarModel_whenCarModelExists() {
        // Arrange
        CarModelResponseDTO created = createTestCarModel();

        // Act
        ResponseEntity<CarModelResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/catalog/car-models/" + created.getCarModelId(), CarModelResponseDTO.class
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

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/catalog/car-models/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdateCarModel_whenValidUpdateRequest() {
        // Arrange
        CarModelResponseDTO created = createTestCarModel();
        CarModelRequestDTO updateRequest = new CarModelRequestDTO(
                "suv", 200, 3000, "BMW", "X6",
                wheelsId, transmissionId, rudderId, interiorId, 3000000.00
        );

        // Act
        ResponseEntity<CarModelResponseDTO> response = restTemplate.exchange(
                "/api/v1/catalog/car-models/" + created.getCarModelId(),
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                CarModelResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getModel()).isEqualTo("X6");
        assertThat(response.getBody().getPower()).isEqualTo(200);
        assertThat(response.getBody().getEngineCapacity()).isEqualTo(3000);
    }

    @Test
    void shouldDeleteCarModel_whenCarModelExists() {
        // Arrange
        CarModelResponseDTO created = createTestCarModel();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/catalog/car-models/" + created.getCarModelId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentCarModel() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/catalog/car-models/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }


    private CarResponseDTO createTestCar() {
        CarRequestDTO request = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                null, null, null, null
        );

        ResponseEntity<CarResponseDTO> response = restTemplate.postForEntity("/api/v1/catalog/cars", request, CarResponseDTO.class);
        createdCar.add(response.getBody().getCarId());
        return response.getBody();
    }

    private CarResponseDTO createTestCarWithColor(String color) {
        CarRequestDTO request = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, color,
                null, null, null, null
        );
        ResponseEntity<CarResponseDTO> response = restTemplate.postForEntity("/api/v1/catalog/cars", request, CarResponseDTO.class);
        createdCar.add(response.getBody().getCarId());
        return response.getBody();
    }

    private CarResponseDTO createTestCarWithColorAndFuel(String color, String fuel) {
        CarRequestDTO request = new CarRequestDTO(
                carModelId, fuel, "FRONT", "STOCK",
                5000000.0, color,
                null, null, null, null
        );
        ResponseEntity<CarResponseDTO> response = restTemplate.postForEntity("/api/v1/catalog/cars", request, CarResponseDTO.class);
        createdCar.add(response.getBody().getCarId());
        return response.getBody();
    }

    private SparePartResponseDTO createTestSparePart() {
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, "wheels", "test_wheels", Set.of(carModelId)
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity("/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class);
        createdSparePart.add(response.getBody().getSparePartId());
        return response.getBody();
    }

    private CarModelResponseDTO createTestCarModel() {
        CarModelRequestDTO request = new CarModelRequestDTO(
                "sedan", 150, 2000, "BMW", "X5",
                wheelsId, transmissionId, rudderId, interiorId, 5000000.00
        );
        ResponseEntity<CarModelResponseDTO> response = restTemplate.postForEntity("/api/v1/catalog/car-models", request, CarModelResponseDTO.class);
        createdCarModel.add(response.getBody().getCarModelId());
        return response.getBody();
    }
}