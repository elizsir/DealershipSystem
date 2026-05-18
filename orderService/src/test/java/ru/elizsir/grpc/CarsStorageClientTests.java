package ru.elizsir.grpc;

import common.grpc.*;
import io.grpc.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.infrastructure.grpc.CarsStorageClientImpl;
import ru.elizsir.infrastructure.grpc.exceptions.UnavailableException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarsStorageClientTests {

    @Mock
    private CarStorageServiceGrpc.CarStorageServiceBlockingStub stub;

    @InjectMocks
    private CarsStorageClientImpl carsStorageClient;

    @Test
    void getAvailableCars_ShouldReturnEmptyList_WhenResponseIsEmpty() {
        // Arrange
        CarListResponse emptyResponse = CarListResponse.newBuilder().build();
        when(stub.withDeadlineAfter(anyLong(), any()))
                .thenReturn(stub);
        when(stub.getAvailableCars(any(EmptyRequest.class)))
                .thenReturn(emptyResponse);

        // Act
        List<CarResponseDTO> result = carsStorageClient.getAvailableCars();

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void getAvailableCars_ShouldThrowUnavailableException_WhenServiceUnavailable() {
        // Arrange
        when(stub.withDeadlineAfter(anyLong(), any()))
                .thenReturn(stub);
        when(stub.getAvailableCars(any(EmptyRequest.class)))
                .thenThrow(Status.UNAVAILABLE.asRuntimeException());

        // Act and Assert
        assertThrows(UnavailableException.class, () -> carsStorageClient.getAvailableCars());
    }

    @Test
    void getAvailableCars_ShouldThrowUnavailableException_OnTimeout() {
        // Arrange
        when(stub.withDeadlineAfter(anyLong(), any()))
                .thenReturn(stub);
        when(stub.getAvailableCars(any(EmptyRequest.class)))
                .thenThrow(Status.DEADLINE_EXCEEDED.asRuntimeException());

        // Act and Assert
        assertThrows(UnavailableException.class, () -> carsStorageClient.getAvailableCars());
    }
}