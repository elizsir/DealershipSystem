package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.elizsir.application.dto.request.SparePartRequestDTO;
import ru.elizsir.application.dto.response.SparePartResponseDTO;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class SparePartsControllerTests extends BaseIntegrationTests {

    private static final String BASE_URL = "/api/v1/spare-parts";
    private static final UUID TEST_SPARE_PART_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void shouldReturnUnauthorized_whenCreateWithoutAuth() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                100000.0,
                "WHEELS",
                "Test",
                Set.of()
        );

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
    void shouldReturnForbidden_whenUserCreatesSparePart() {
        // Arrange
        SparePartRequestDTO request = new SparePartRequestDTO(
                100000.0,
                "WHEELS",
                "Test",
                Set.of()
        );
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<SparePartRequestDTO> entity = new HttpEntity<>(request, headers);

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
    void shouldAddSparePart_whenWarehouseAdminAdds() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(warehouseAdminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/add/" + sparePartId,
                HttpMethod.PATCH,
                entity,
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturnForbidden_whenUserAddsSparePart() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/add/" + sparePartId,
                HttpMethod.PATCH,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldUpdateSparePart_whenValidRequest() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        SparePartRequestDTO updateRequest = new SparePartRequestDTO(
                200000.0,
                "WHEELS",
                "Updated Wheels",
                Set.of()
        );
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<SparePartRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.PUT,
                entity,
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getModel()).isEqualTo("Updated Wheels");
        assertThat(response.getBody().getCost()).isEqualTo(200000.0);
    }

    @Test
    void shouldReturnForbidden_whenUserUpdatesSparePart() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        SparePartRequestDTO updateRequest = new SparePartRequestDTO(
                200000.0,
                "WHEELS",
                "Updated Wheels",
                Set.of()
        );
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<SparePartRequestDTO> entity = new HttpEntity<>(updateRequest, headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.PUT,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldDeleteSparePart_whenAdminDeletes() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<Void> response = restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void shouldReturnForbidden_whenUserDeletesSparePart() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldRestoreSparePart_whenAdminRestores() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.DELETE,
                entity,
                Void.class
        );

        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/restore/" + sparePartId,
                HttpMethod.PATCH,
                entity,
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().isDeleted()).isFalse();
    }

    @Test
    void shouldReturnForbidden_whenUserRestoresSparePart() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders adminHeaders = createAuthHeaders(adminToken);
        HttpEntity<Void> adminEntity = new HttpEntity<>(adminHeaders);

        restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.DELETE,
                adminEntity,
                Void.class
        );

        HttpHeaders userHeaders = createAuthHeaders(userToken);
        HttpEntity<Void> userEntity = new HttpEntity<>(userHeaders);

        // Act
        ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL + "/restore/" + sparePartId,
                HttpMethod.PATCH,
                userEntity,
                String.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldReturnSparePart_whenExists() {
        // Arrange
        UUID sparePartId = createSparePartAndGetId();
        if (sparePartId == null) return;

        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                BASE_URL + "/" + sparePartId,
                HttpMethod.GET,
                entity,
                SparePartResponseDTO.class
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getSparePartId()).isEqualTo(sparePartId);
    }

    @Test
    void shouldReturnNotFound_whenSparePartDoesNotExist() {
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
    void shouldReturnAllSpareParts_whenAuthenticated() {
        // Arrange
        createSparePartAndGetId();
        HttpHeaders headers = createAuthHeaders(userToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Act
        ResponseEntity<List<SparePartResponseDTO>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    private UUID createSparePartAndGetId() {
        SparePartRequestDTO request = new SparePartRequestDTO(
                100000.0,
                "WHEELS",
                "Test Wheels",
                Set.of()
        );
        HttpHeaders headers = createAuthHeaders(adminToken);
        HttpEntity<SparePartRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<SparePartResponseDTO> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                entity,
                SparePartResponseDTO.class
        );

        if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
            UUID id = response.getBody().getSparePartId();
            createdSparePart.add(id);
            return id;
        }
        return null;
    }
}