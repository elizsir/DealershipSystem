package ru.elizsir.infrastructure.grpc;

import common.grpc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import ru.elizsir.application.contracts.grps.CarsStorageClient;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.domain.enums.CarColor;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.infrastructure.grpc.exceptions.UnavailableException;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarsStorageClientImpl implements CarsStorageClient {

    @GrpcClient("storage-service")
    private CarStorageServiceGrpc.CarStorageServiceBlockingStub stub;

    public List<CarResponseDTO> getAvailableCars() {
        log.info("Calling gRPC: getAvailableCars");
        try {
            CarListResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getAvailableCars(EmptyRequest.newBuilder().build());

            int count = response.getCarsList().size();
            log.info("Received {} cars from storage service", count);

            return response.getCarsList().stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC call failed: getAvailableCars, status={}", e.getStatus(), e);
            throw new UnavailableException("Storage service unavailable");
        }
    }

    public CarResponseDTO getCarById(String id) {
        log.info("Calling gRPC: getCarById, id={}", id);
        try {
            CarResponse response = stub.withDeadlineAfter(5, TimeUnit.SECONDS)
                    .getCarById(CarIdRequest.newBuilder().setId(id).build());

            log.info("Car found: id={}, brand={}, model={}",
                    response.getCarId(), response.getBrand(), response.getModel());

            return toDto(response);
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                log.warn("Car not found: id={}", id);
                throw new SearchException("Car not found");
            }
            log.error("gRPC call failed: getCarById, id={}, status={}", id, e.getStatus(), e);
            throw new UnavailableException("Storage service unavailable");
        }
    }

    private CarResponseDTO toDto(CarResponse proto) {
        log.debug("Converting proto to DTO: carId={}", proto.getCarId());

        return new CarResponseDTO(
                proto.getCarId(),
                proto.getBrand(),
                proto.getModel(),
                proto.getCost(),
                CarColor.valueOf(proto.getColor().name()),
                proto.getTransmission(),
                proto.getRudder(),
                proto.getInterior(),
                proto.getWheels(),
                proto.getFuel().name(),
                proto.getVehicleDrive().name(),
                (int) proto.getPower(),
                (int) proto.getEngineCapacity(),
                proto.getBody().name()
        );
    }
}