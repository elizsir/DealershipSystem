package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.StockOrderRequestDTO;
import ru.elizsir.application.dto.response.StockOrderResponseDTO;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class StockOrdersControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/orders/stock";

    @Test
    void shouldCreateOrder_whenValidRequest() {
        // Arrange
        StockOrderRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        new HttpEntity<>(request, headers),
                        StockOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        createdStockOrder.add(response.getBody().getOrderId());
        assertThat(response.getBody().getOrderId()).isNotNull();
        assertThat(response.getBody().getClientId()).isNotNull();
        assertThat(response.getBody().getCarId())
                .isEqualTo(request.getCarId());
    }

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        StockOrderRequestDTO request = createRequest();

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
        ResponseEntity<List<StockOrderResponseDTO>> response =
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
        StockOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/" + created.getOrderId(),
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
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
        StockOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/accept/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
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
        StockOrderResponseDTO created = createTestOrder();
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
    void shouldApproveOrder_whenAssignedManagerApproves() {
        // Arrange
        StockOrderResponseDTO created = createAcceptedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/approve/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserApprovesOrder() {
        // Arrange
        StockOrderResponseDTO created = createAcceptedOrder();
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
        StockOrderResponseDTO created = createApprovedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/await-payment/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldCancelOrder_whenOwnerCancels() {
        // Arrange
        StockOrderResponseDTO created = createTestOrder();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/cancel/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenManagerCancelsOrder() {
        // Arrange
        StockOrderResponseDTO created = createTestOrder();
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
        StockOrderResponseDTO created = createOrderAwaitingPayment();
        HttpHeaders headers = createAuthHeaders(userToken);

        // Act
        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/pay/" + created.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        // Assert
        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesOrder() {
        // Arrange
        StockOrderResponseDTO created = createTestOrder();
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

    private StockOrderRequestDTO createRequest() {
        return new StockOrderRequestDTO(UUID.randomUUID());
    }

    private StockOrderResponseDTO createTestOrder() {
        StockOrderRequestDTO request = createRequest();
        HttpHeaders headers = createAuthHeaders(userToken);

        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL,
                        HttpMethod.POST,
                        new HttpEntity<>(request, headers),
                        StockOrderResponseDTO.class
                );

        createdStockOrder.add(response.getBody().getOrderId());
        return response.getBody();
    }

    private StockOrderResponseDTO createAcceptedOrder() {
        StockOrderResponseDTO order = createTestOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/accept/" + order.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        return response.getBody();
    }

    private StockOrderResponseDTO createApprovedOrder() {
        StockOrderResponseDTO order = createAcceptedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/approve/" + order.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        return response.getBody();
    }

    private StockOrderResponseDTO createOrderAwaitingPayment() {
        StockOrderResponseDTO order = createApprovedOrder();
        HttpHeaders headers = createAuthHeaders(managerToken);

        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/await-payment/" + order.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        return response.getBody();
    }

    private StockOrderResponseDTO createPaidOrder() {
        StockOrderResponseDTO order = createOrderAwaitingPayment();
        HttpHeaders headers = createAuthHeaders(userToken);

        ResponseEntity<StockOrderResponseDTO> response =
                restTemplate.exchange(
                        BASE_URL + "/pay/" + order.getOrderId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(headers),
                        StockOrderResponseDTO.class
                );

        return response.getBody();
    }
}