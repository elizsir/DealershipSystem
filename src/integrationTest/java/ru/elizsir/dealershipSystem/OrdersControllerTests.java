package ru.elizsir.dealershipSystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.elizsir.dealershipSystem.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.OrderRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.request.UserRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.OrderResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.SparePartResponseDTO;
import ru.elizsir.dealershipSystem.application.dto.response.UserResponseDTO;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class OrdersControllerTests extends BaseIntegrationTests {

    private UUID clientId;
    private UUID carShopManagerId;
    private UUID carId;
    private UUID carModelId;
    private UUID wheelsId;
    private UUID transmissionId;
    private UUID rudderId;
    private UUID interiorId;

    @BeforeEach
    void setUp() {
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

        CarRequestDTO carRequest = new CarRequestDTO(
                carModelId, "DIESEL", "FRONT", "STOCK",
                5000000.0, "WHITE",
                null, null, null, null
        );
        ResponseEntity<CarResponseDTO> carResponse = restTemplate.postForEntity(
                "/api/v1/catalog/cars", carRequest, CarResponseDTO.class
        );
        carId = carResponse.getBody().getCarId();
        createdCar.add(carId);

        UserRequestDTO clientRequest = new UserRequestDTO(
                "test_client_" + System.currentTimeMillis(),
                "client@test.com",
                "CLIENT"
        );
        ResponseEntity<UserResponseDTO> clientResponse = restTemplate.postForEntity(
                "/api/v1/users", clientRequest, UserResponseDTO.class
        );
        clientId = clientResponse.getBody().getId();
        createdUser.add(clientId);

        UserRequestDTO managerRequest = new UserRequestDTO(
                "test_manager_",
                "manager@test.com",
                "MANAGER"
        );
        ResponseEntity<UserResponseDTO> managerResponse = restTemplate.postForEntity(
                "/api/v1/users", managerRequest, UserResponseDTO.class
        );
        carShopManagerId = managerResponse.getBody().getId();
        createdUser.add(carShopManagerId);
    }

    private UUID createSparePart(String category, String model) {
        SparePartRequestDTO request = new SparePartRequestDTO(
                90000.0, category, model, Set.of()
        );
        ResponseEntity<SparePartResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/catalog/spare-parts", request, SparePartResponseDTO.class
        );
        UUID id = response.getBody().getSparePartId();
        createdSparePart.add(id);
        return id;
    }

    @Test
    void shouldCreateOrder_whenValidRequest() {
        // Arrange
        OrderRequestDTO request = new OrderRequestDTO(
                clientId,
                carShopManagerId,
                carId
        );

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/orders", request, OrderResponseDTO.class
        );

        createdOrder.add(response.getBody().getOrderId());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOrderId()).isNotNull();
        assertThat(response.getBody().getClientId()).isEqualTo(clientId);
        assertThat(response.getBody().getCarShopManagerId()).isEqualTo(carShopManagerId);
        assertThat(response.getBody().getCarId()).isEqualTo(carId);
        assertThat(response.getBody().getState()).isNotNull();
    }

    @Test
    void shouldReturnNotFound_whenClientDoesNotExist() {
        // Arrange
        UUID nonExistentClientId = UUID.randomUUID();
        OrderRequestDTO request = new OrderRequestDTO(
                nonExistentClientId,
                carShopManagerId,
                carId
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/orders", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnNotFound_whenCarDoesNotExist() {
        // Arrange
        UUID nonExistentCarId = UUID.randomUUID();
        OrderRequestDTO request = new OrderRequestDTO(
                clientId,
                carShopManagerId,
                nonExistentCarId
        );

        // Act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/orders", request, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnListOfOrders_whenFindAll() {
        // Act
        ResponseEntity<OrderResponseDTO[]> response = restTemplate.getForEntity(
                "/api/v1/orders", OrderResponseDTO[].class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.getForEntity(
                "/api/v1/orders/" + created.getOrderId(), OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOrderId()).isEqualTo(created.getOrderId());
    }

    @Test
    void shouldReturnNotFound_whenOrderDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/orders/" + nonExistentId, String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldUpdateOrder_whenValidUpdateRequest() {
        // Arrange
        OrderResponseDTO created = createTestOrder();
        UUID newCarId = carId;
        OrderRequestDTO updateRequest = new OrderRequestDTO(
                clientId,
                carShopManagerId,
                newCarId
        );

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/" + created.getOrderId(),
                HttpMethod.PUT,
                new org.springframework.http.HttpEntity<>(updateRequest),
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarId()).isEqualTo(newCarId);
    }

    @Test
    void shouldDeleteOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/orders/" + created.getOrderId(),
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnNotFound_whenDeletingNonExistentOrder() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/orders/" + nonExistentId,
                HttpMethod.DELETE, null, Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldApproveOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/approve/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("approved");
    }

    @Test
    void shouldAwaitPaymentOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();
        restTemplate.put("/api/v1/orders/approve/" + created.getOrderId(), null);

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/await-payment/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("await_payment");
    }

    @Test
    void shouldCancelOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/cancel/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("cancelled");
    }

    @Test
    void shouldCompleteOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        restTemplate.put("/api/v1/orders/approve/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/await-payment/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/pay/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/ready/" + created.getOrderId(), null);

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/complete/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("completed");
    }

    @Test
    void shouldPayOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        restTemplate.put("/api/v1/orders/approve/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/await-payment/" + created.getOrderId(), null);

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/pay/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("paid");
    }

    @Test
    void shouldReadyOrder_whenOrderExists() {
        // Arrange
        OrderResponseDTO created = createTestOrder();

        restTemplate.put("/api/v1/orders/approve/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/await-payment/" + created.getOrderId(), null);
        restTemplate.put("/api/v1/orders/pay/" + created.getOrderId(), null);

        // Act
        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
                "/api/v1/orders/ready/" + created.getOrderId(),
                HttpMethod.PUT,
                null,
                OrderResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getState()).isEqualTo("ready");
    }

    private OrderResponseDTO createTestOrder() {
        OrderRequestDTO request = new OrderRequestDTO(
                clientId,
                carShopManagerId,
                carId
        );

        ResponseEntity<OrderResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/orders", request, OrderResponseDTO.class
        );

        createdOrder.add(response.getBody().getOrderId());

        return response.getBody();
    }
}