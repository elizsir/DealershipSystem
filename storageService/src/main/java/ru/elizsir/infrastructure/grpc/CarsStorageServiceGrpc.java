package ru.elizsir.infrastructure.grpc;

import common.grpc.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.domain.entities.cars.Car;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.storages.CarsStorage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class CarsStorageServiceGrpc extends CarStorageServiceGrpc.CarStorageServiceImplBase {

    private final CarsStorage carsStorage;

    @Override
    @Transactional
    public void getAvailableCars(EmptyRequest request,
                                 StreamObserver<CarListResponse> responseObserver) {
        log.info("gRPC call: getAvailableCars");

        List<Car> cars = carsStorage.findAllByIsDeletedFalse();
        log.debug("Found {} not deleted cars", cars.size());

        List<Car> freeCars = cars.stream()
                .filter(car -> car.getTarget() == CarTarget.FREE)
                .collect(Collectors.toList());
        log.info("Returning {} available cars", freeCars.size());

        CarListResponse response = CarListResponse.newBuilder()
                .addAllCars(freeCars.stream()
                        .map(this::toProto)
                        .collect(Collectors.toList()))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info("gRPC call: getAvailableCars completed");
    }

    @Override
    @Transactional
    public void getCarById(CarIdRequest request,
                           StreamObserver<CarResponse> responseObserver) {
        String carId = request.getId();
        log.info("gRPC call: getCarById, carId={}", carId);

        Optional<Car> car = carsStorage.findByIdAndIsDeletedFalse(UUID.fromString(carId));

        if (car.isEmpty()) {
            log.warn("Car not found: carId={}", carId);
            responseObserver.onError(
                    io.grpc.Status.NOT_FOUND.withDescription("Car not found").asRuntimeException()
            );
            return;
        }

        log.debug("Car found, converting to proto");
        responseObserver.onNext(toProto(car.get()));
        responseObserver.onCompleted();
        log.info("gRPC call: getCarById completed, carId={}", carId);
    }

    private CarResponse toProto(Car car) {
        log.debug("Converting car to proto: carId={}", car.getId());

        return CarResponse.newBuilder()
                .setCarId(car.getId().toString())
                .setBody(CarBody.valueOf(car.getCarModel().getBody().toString()))
                .setBrand(car.getCarModel().getBrand())
                .setModel(car.getCarModel().getModel())
                .setCost(car.getCost().getCost())
                .setColor(CarColor.valueOf(car.getColor().toString()))
                .setEngineCapacity(car.getCarModel().getEngineCapacity().getEngineCapacity())
                .setFuel(CarFuel.valueOf(car.getCarModel().getFuel().toString()))
                .setInterior(car.getCarModel().getInterior().getModel())
                .setWheels(car.getCarModel().getWheels().getModel())
                .setTransmission(car.getCarModel().getTransmission().getModel())
                .setRudder(car.getCarModel().getRudder().getModel())
                .setPower(car.getCarModel().getPower().getPower())
                .setVehicleDrive(CarVehicleDrive.valueOf(car.getCarModel().getVehicleDrive().toString()))
                .build();
    }
}