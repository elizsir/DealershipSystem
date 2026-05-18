package ru.elizsir;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.infrastructure.grpc.CarsStorageClientImpl;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CarsStorageClientTests extends BaseIntegrationTests {

    @Autowired
    private CarsStorageClientImpl carsStorageClient;

    @Test
    void getAvailableCars_ShouldReturnListOfCars() {
        // Act
        List<CarResponseDTO> cars = carsStorageClient.getAvailableCars();

        // Assert
        assertThat(cars).isNotNull();
    }

    @Test
    void getCarById_ShouldThrowSearchException_WhenCarNotFound() {
        // Arrange
        String nonExistentId = UUID.randomUUID().toString();

        // Act and Assert
        assertThrows(SearchException.class, () -> carsStorageClient.getCarById(nonExistentId));
    }
}