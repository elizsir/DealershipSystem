//package ru.elizsir.dealershipSystem;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.*;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.request.OrderRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.request.SparePartRequestDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
//import ru.elizsir.dealershipSystem.orderService.application.dto.response.OrderResponseDTO;
//import ru.elizsir.dealershipSystem.storageService.application.dto.response.SparePartResponseDTO;
//
//import java.util.Set;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class OrdersControllerTests extends BaseIntegrationTests {
//
//    private UUID carId;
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
//        CarRequestDTO carRequest = new CarRequestDTO(
//                carModelId, "DIESEL", "FRONT", "STOCK",
//                5000000.0, "WHITE",
//                null, null, null, null
//        );
//
//        HttpEntity<CarRequestDTO> carEntity = new HttpEntity<>(carRequest, adminHeaders);
//
//        ResponseEntity<CarResponseDTO> carResponse = restTemplate.exchange(
//                "/api/v1/catalog/cars",
//                HttpMethod.POST,
//                carEntity,
//                CarResponseDTO.class
//        );
//        carId = carResponse.getBody().getCarId();
//        createdCar.add(carId);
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
//    void shouldCreateOrder_whenValidRequest() {
//        // Arrange
//        OrderRequestDTO request = new OrderRequestDTO(carId);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<OrderRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders",
//                HttpMethod.POST,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        createdOrder.add(response.getBody().getOrderId());
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getOrderId()).isNotNull();
//        assertThat(response.getBody().getCarId()).isEqualTo(carId);
//        assertThat(response.getBody().getClientId()).isNotNull();
//        assertThat(response.getBody().getState()).isNotNull();
//    }
//
//    @Test
//    void shouldReturnUnauthorized_whenCreatingOrderWithoutAuth() {
//        // Arrange
//        OrderRequestDTO request = new OrderRequestDTO(carId);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.postForEntity(
//                "/api/v1/orders", request, OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenCarDoesNotExist() {
//        // Arrange
//        UUID nonExistentCarId = UUID.randomUUID();
//        OrderRequestDTO request = new OrderRequestDTO(nonExistentCarId);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<OrderRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/orders",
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
//    void shouldReturnListOfOrders_whenFindAllAsAdmin() {
//        // Arrange
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO[]> response = restTemplate.exchange(
//                "/api/v1/orders",
//                HttpMethod.GET,
//                entity,
//                OrderResponseDTO[].class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//    }
//
//    @Test
//    void shouldReturnOrder_whenOrderExistsAndUserIsOwner() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/" + created.getOrderId(),
//                HttpMethod.GET,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getOrderId()).isEqualTo(created.getOrderId());
//    }
//
//    @Test
//    void shouldReturnForbidden_whenUserTriesToAccessOtherOrder() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        // Act
//        HttpHeaders otherUserHeaders = createAuthHeaders(getAnotherUserToken());
//        HttpEntity<Void> entity = new HttpEntity<>(otherUserHeaders);
//
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/" + created.getOrderId(),
//                HttpMethod.GET,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldReturnNotFound_whenOrderDoesNotExist() {
//        // Arrange
//        UUID nonExistentId = UUID.randomUUID();
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/orders/" + nonExistentId,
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
//    void shouldUpdateOrder_whenValidUpdateRequestAndUserIsOwner() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders managerHeaders = createAuthHeaders(managerToken);
//        restTemplate.exchange(
//                "/api/v1/orders/accept/" + created.getOrderId(),
//                HttpMethod.PUT,
//                new HttpEntity<>(managerHeaders),
//                String.class
//        );
//
//        OrderRequestDTO updateRequest = new OrderRequestDTO(carId);
//
//        HttpHeaders userHeaders = createAuthHeaders(userToken);
//        HttpEntity<OrderRequestDTO> entity = new HttpEntity<>(updateRequest, userHeaders);
//
//        // Act
//        ResponseEntity<String> response = restTemplate.exchange(
//                "/api/v1/orders/" + created.getOrderId(),
//                HttpMethod.PUT,
//                entity,
//                String.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldDeleteOrder_whenOrderExistsAndUserIsAdmin() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(adminToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/orders/" + created.getOrderId(),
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
//    void shouldReturnForbidden_whenDeletingOrderWithoutAdminRole() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<Void> response = restTemplate.exchange(
//                "/api/v1/orders/" + created.getOrderId(),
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
//    void shouldReturnForbidden_whenUserTriesToApproveOrder() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/approve/" + created.getOrderId(),
//                HttpMethod.PUT,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldCancelOrder_whenOrderExistsAndUserIsOwner() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/cancel/" + created.getOrderId(),
//                HttpMethod.PUT,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getState().toUpperCase()).isEqualTo("CANCELLED");
//    }
//
//    @Test
//    void shouldReturnForbidden_whenOtherUserTriesToCancelOrder() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        HttpHeaders headers = createAuthHeaders(getAnotherUserToken());
//        HttpEntity<Void> entity = new HttpEntity<>(headers);
//
//        // Act
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/cancel/" + created.getOrderId(),
//                HttpMethod.PUT,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    void shouldAcceptOrder_whenManagerAcceptsOrder() {
//        // Arrange
//        OrderResponseDTO created = createTestOrderAsUser();
//
//        // Act
//        HttpHeaders managerHeaders = createAuthHeaders(managerToken);
//        HttpEntity<Void> entity = new HttpEntity<>(managerHeaders);
//
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders/accept/" + created.getOrderId(),
//                HttpMethod.PUT,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        // Assert
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getCarShopManagerId()).isNotNull();
//    }
//
//    private OrderResponseDTO createTestOrderAsUser() {
//        OrderRequestDTO request = new OrderRequestDTO(carId);
//
//        HttpHeaders headers = createAuthHeaders(userToken);
//        HttpEntity<OrderRequestDTO> entity = new HttpEntity<>(request, headers);
//
//        ResponseEntity<OrderResponseDTO> response = restTemplate.exchange(
//                "/api/v1/orders",
//                HttpMethod.POST,
//                entity,
//                OrderResponseDTO.class
//        );
//
//        createdOrder.add(response.getBody().getOrderId());
//        return response.getBody();
//    }
//
//    private String getAnotherUserToken() {
//        return managerToken;
//    }
//}