package ru.elizsir;

import common.grpc.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.elizsir.domain.storages.CarsStorage;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CarStorageServiceTests extends BaseIntegrationTests {

    @Autowired
    private CarsStorage carsStorage;

    private ManagedChannel channel;
    private CarStorageServiceGrpc.CarStorageServiceBlockingStub stub;

    @BeforeEach
    void setUp() {
        channel = ManagedChannelBuilder.forAddress("localhost", 9091)
                .usePlaintext()
                .build();
        stub = CarStorageServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void cleanUp() {
        if (channel != null) {
            channel.shutdown();
        }
    }

    @Test
    void getAvailableCars_ShouldConnectAndReturnResponse() {
        // Act
        CarListResponse response = stub.getAvailableCars(EmptyRequest.newBuilder().build());

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getCarsList()).isNotNull();
    }

    @Test
    void getCarById_ShouldThrowNotFound_WhenCarNotExists() {
        // Arrange
        String nonExistentId = UUID.randomUUID().toString();

        // Act and Assert
        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.getCarById(CarIdRequest.newBuilder().setId(nonExistentId).build())
        );

        // Assert
        assertThat(exception.getStatus().getCode()).isEqualTo(io.grpc.Status.Code.NOT_FOUND);
    }
}