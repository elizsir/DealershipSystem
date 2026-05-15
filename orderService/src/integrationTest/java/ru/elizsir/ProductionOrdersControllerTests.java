package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.ProductionOrderRequestDTO;
import ru.elizsir.application.dto.response.ProductionOrderResponseDTO;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductionOrdersControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/orders/production";

    @Test
    void shouldCreateOrder_whenValidRequest() {
        // Arrange
        ProductionOrderRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        new HttpEntity<>(request, headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        createdProductionOrder.add(response.getBody().getOrderId());
        assertThat(response.getBody().getOrderId()).isNotNull();
        assertThat(response.getBody().getClientId()).isNotNull();
        assertThat(response.getBody().getCarModelId())
                .isEqualTo(request.getCarModelId());
    }

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        ProductionOrderRequestDTO request = createRequest();

        // Act
        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        BASE_URL,
                        request,
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldReturnAllOrders_whenAuthenticated() {
        // Arrange
        createTestOrder();
        HttpHeaders headers = createAuthHeaders(adminToken);

        // Act
        ResponseEntity<List<ProductionOrderResponseDTO>> response =
                restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        new ParameterizedTypeReference<>() {}
                );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    void shouldReturnOrder_whenOwnerRequests() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/" + created.getOrderId(),
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getOrderId())
                .isEqualTo(created.getOrderId());
    }

    @Test
    void shouldReturnNotFound_whenOrderDoesNotExist() {
        // Arrange
        HttpHeaders headers = createAuthHeaders(adminToken);

        // Act
        ResponseEntity<String> response =
                restTemplate.exchange(
                        BASE_URL + "/" + UUID.randomUUID(),
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldAcceptOrder_whenManagerAccepts() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/accept/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCarShopManagerId())
                .isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserAcceptsOrder() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<String> response =
                restTemplate.exchange(
                        BASE_URL + "/accept/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldApproveOrder_whenAcceptedManagerApproves() {
        // Arrange
        ProductionOrderResponseDTO created = createAcceptedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/approve/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserApprovesOrder() {
        // Arrange
        ProductionOrderResponseDTO created = createAcceptedOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<String> response =
                restTemplate.exchange(
                        BASE_URL + "/approve/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldAwaitPayment_whenAssignedManagerRequests() {
        // Arrange
        ProductionOrderResponseDTO created = createApprovedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/await-payment/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldCancelOrder_whenOwnerCancels() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/cancel/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenManagerCancelsOrder() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<String> response =
                restTemplate.exchange(
                        BASE_URL + "/cancel/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldPayOrder_whenOwnerPays() {
        // Arrange
        ProductionOrderResponseDTO created = createOrderAwaitingPayment();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/pay/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        ProductionOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesOrder() {
        // Arrange
        ProductionOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<String> response =
                restTemplate.exchange(
                        BASE_URL + "/" + created.getOrderId(),
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers),
                        String.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ProductionOrderRequestDTO createRequest() {
        return new ProductionOrderRequestDTO(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "WHITE"
        );
    }

    private ProductionOrderResponseDTO createTestOrder() {
        ProductionOrderRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);

        ResponseEntity<ProductionOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        new HttpEntity<>(request, headers),
                        ProductionOrderResponseDTO.class
                );

        createdProductionOrder.add(response.getBody().getOrderId());
        return response.getBody();
    }

    private ProductionOrderResponseDTO createAcceptedOrder() {
        ProductionOrderResponseDTO order = createTestOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        restTemplate.exchange(
                BASE_URL + "/accept/" + order.getOrderId(),
                HttpMethod.PUT,
                new HttpEntity<>(headers),
                ProductionOrderResponseDTO.class
        );

        return order;
    }

    private ProductionOrderResponseDTO createApprovedOrder() {
        ProductionOrderResponseDTO order = createAcceptedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        restTemplate.exchange(
                BASE_URL + "/approve/" + order.getOrderId(),
                HttpMethod.PUT,
                new HttpEntity<>(headers),
                ProductionOrderResponseDTO.class
        );

        return order;
    }

    private ProductionOrderResponseDTO createOrderAwaitingPayment() {
        ProductionOrderResponseDTO order = createApprovedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        restTemplate.exchange(
                BASE_URL + "/await-payment/" + order.getOrderId(),
                HttpMethod.PUT,
                new HttpEntity<>(headers),
                ProductionOrderResponseDTO.class
        );

        return order;
    }

    private ProductionOrderResponseDTO createPaidOrder() {
        ProductionOrderResponseDTO order = createOrderAwaitingPayment();
        HttpHeaders headers = createAuthHeaders(userToken);

        restTemplate.exchange(
                BASE_URL + "/pay/" + order.getOrderId(),
                HttpMethod.PUT,
                new HttpEntity<>(headers),
                ProductionOrderResponseDTO.class
        );

        return order;
    }
}