package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.cars.CarFilterParameters;
import ru.elizsir.application.contracts.services.CarsService;
import ru.elizsir.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.application.dto.request.CarRequestDTO;
import ru.elizsir.application.dto.request.CheckOrderCarRequestDTO;
import ru.elizsir.application.dto.request.CheckTestDriveCarRequestDTO;
import ru.elizsir.application.dto.response.CarResponseDTO;
import ru.elizsir.application.mapping.CarFilterMapper;
import ru.elizsir.application.mapping.CarMapper;
import ru.elizsir.domain.entities.cars.Car;
import ru.elizsir.domain.entities.cars.CarBuilder;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.enums.CarTarget;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.CarModelsStorage;
import ru.elizsir.domain.storages.CarsStorage;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.SparePartsInfoStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.infrastructure.database.specifications.CarSpecifications;
import ru.elizsir.infrastructure.kafka.exceptions.ConversionException;
import ru.elizsir.messages.response.FailureOrderOperationMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CarsServiceImpl implements CarsService {
    private final CarSpecifications carSpecifications;
    private final CarsStorage carsStorage;
    private final SparePartsInfoStorage sparePartsInfoStorage;
    private final CarModelsStorage carModelsStorage;
    private final CarMapper carMapper;
    private final CarFilterMapper filterMapper;
    private final OutboxEventsStorage outboxEventsStorage;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public CarResponseDTO createCar(CarRequestDTO carDTO) {
        Optional<CarModel> carModel = carModelsStorage.findByIdAndIsDeletedFalse(carDTO.getCarModelId());

        if (carModel.isEmpty()) {
            throw new SearchException("Car model not found");
        }

        SparePartInfo wheels = carDTO.getWheelsId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getWheelsId()).get();
        SparePartInfo transmission = carDTO.getTransmissionId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getTransmissionId()).get();
        SparePartInfo rudder = carDTO.getRudderId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getRudderId()).get();
        SparePartInfo interior = carDTO.getInteriorId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getInteriorId()).get();

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels, transmission, interior, rudder, null);
        ;

        Car result = carsStorage.save(car);

        return carMapper.toDTO(carsStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public CarResponseDTO updateCar(UUID id, CarRequestDTO carDTO) {
        Optional<CarModel> carModel = carModelsStorage.findByIdAndIsDeletedFalse(carDTO.getCarModelId());

        if (carModel.isEmpty()) {
            throw new SearchException("Car model not found");
        }

        SparePartInfo wheels = carDTO.getWheelsId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getWheelsId()).get();
        SparePartInfo transmission = carDTO.getTransmissionId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getTransmissionId()).get();
        SparePartInfo rudder = carDTO.getRudderId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getRudderId()).get();
        SparePartInfo interior = carDTO.getInteriorId() == null ? null : sparePartsInfoStorage.findByIdAndIsDeletedFalse(carDTO.getInteriorId()).get();

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels, transmission, interior, rudder, id);

        if (carsStorage.findByIdAndIsDeletedFalse(id).isEmpty()) {
            throw new SearchException("Car not found");
        } else {
            car = new CarBuilder()
                    .withId(id)
                    .withCreatedAt(carsStorage.findByIdAndIsDeletedFalse(id).get().getCreatedAt())
                    .withIsDeleted(carsStorage.findByIdAndIsDeletedFalse(id).get().isDeleted())
                    .withCarModel(car.getCarModel())
                    .withCarTarget(car.getTarget())
                    .withColor(car.getColor())
                    .withInterior(car.getInterior())
                    .withRudder(car.getRudder())
                    .withTransmission(car.getTransmission())
                    .withWheels(car.getWheels())
                    .build();
        }

        Car result = carsStorage.save(car);

        return carMapper.toDTO(carsStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public void deleteCarById(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        Car car = carsStorage.findById(id).get();

        car.setDeleted(true);

        carsStorage.save(car);
    }

    @Override
    @Transactional
    public CarResponseDTO restoreCarById(UUID id){
        if (carsStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        Car car = carsStorage.findByIdAndIsDeletedFalse(id).get();
        car.setDeleted(false);

        return carMapper.toDTO(carsStorage.save(car));
    }

    @Override
    public CarResponseDTO findCarById(UUID id){
        if (carsStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        return carMapper.toDTO(carsStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Override
    public List<CarResponseDTO> findAllCars(CarFilterRequestDTO carFilterDTO) {
        CarFilterParameters filterParameters = filterMapper.toModel(carFilterDTO);

        List<Car> cars = carsStorage.findAll(carSpecifications.filter(filterParameters));

        return cars.stream().map(carMapper::toDTO).toList();
    }

    @Override
    @Transactional
    public CarResponseDTO addCarForTestDrive(UUID id){

        Optional<Car> car = carsStorage.findByIdAndIsDeletedFalse(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        return updateCar(id, new CarRequestDTO(car.get().getCarModel().getId(),"test_drive",
                car.get().getColor().name(), car.get().getWheels().getId(), car.get().getTransmission().getId(),
                car.get().getRudder().getId(), car.get().getInterior().getId()));
    }

    @Override
    @Transactional
    public void deleteCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findByIdAndIsDeletedFalse(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new SearchException("Car not found");
        }

        Car newCar = new CarBuilder()
                .withCarModel(car.get().getCarModel())
                .withTransmission(car.get().getTransmission())
                .withRudder(car.get().getRudder())
                .withInterior(car.get().getInterior())
                .withCreatedAt(car.get().getCreatedAt())
                .withCarTarget(CarTarget.FREE)
                .withId(car.get().getId())
                .withWheels(car.get().getWheels())
                .withIsDeleted(car.get().isDeleted())
                .withColor(car.get().getColor())
                .build();
        carsStorage.save(newCar);
    }

    @Override
    public List<CarResponseDTO> findAllCarsForTestDrives(CarFilterRequestDTO carFilterDTO){
        List<String> targets = new ArrayList<>();
        targets.add("TEST_DRIVE");

        CarFilterRequestDTO newCarFilterDTO = new CarFilterRequestDTO(carFilterDTO.getMinCost(), carFilterDTO.getMaxCost(),
                carFilterDTO.getBrands(), carFilterDTO.getModels(), carFilterDTO.getBodies(), carFilterDTO.getFuels(),
                carFilterDTO.getMinPower(), carFilterDTO.getMaxPower(), carFilterDTO.getMinEngineCapacity(),
                carFilterDTO.getMaxEngineCapacity(), carFilterDTO.getVehicleDrives(), carFilterDTO.getTransmissions(),
                targets, carFilterDTO.getColors());

        CarFilterParameters filterParameters = filterMapper.toModel(newCarFilterDTO);

        List<Car> cars = carsStorage.findAll(carSpecifications.filter(filterParameters));

        return cars.stream().map(carMapper::toDTO).toList();
    }

    @Override
    public CarResponseDTO findCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findByIdAndIsDeletedFalse(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new SearchException("Car not found");
        }

        return carMapper.toDTO(car.get());
    }


    @Override
    public void checkTestDriveCar(CheckTestDriveCarRequestDTO checkTestDriveCarRequestDTO) {
        if (carsStorage.findByIdAndIsDeletedFalse(checkTestDriveCarRequestDTO.getCarId()).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(checkTestDriveCarRequestDTO.getTestDriveId())
                    .comment("Car not found")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .eventType("cancel test drive")
                        .json(objectMapper.writeValueAsString(message))
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        Car car = carsStorage.findByIdAndIsDeletedFalse(checkTestDriveCarRequestDTO.getCarId()).get();

        if (car.getTarget() != CarTarget.TEST_DRIVE){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(checkTestDriveCarRequestDTO.getTestDriveId())
                    .comment("Car is not for test drive")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel test drive")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }
    }

    @Override
    public void checkOrderCar(CheckOrderCarRequestDTO checkOrderCarRequestDTO) {
        if (carsStorage.findByIdAndIsDeletedFalse(checkOrderCarRequestDTO.getCarId()).isEmpty()){

            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(checkOrderCarRequestDTO.getOrderId())
                    .comment("Car not found")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }

        Car car = carsStorage.findByIdAndIsDeletedFalse(checkOrderCarRequestDTO.getCarId()).get();

        if (car.getTarget() != CarTarget.FREE){
            String traceIdStr = MDC.get("traceId");
            UUID traceId = UUIDConverter.fromString(traceIdStr);

            FailureOrderOperationMessage message = FailureOrderOperationMessage
                    .builder()
                    .orderId(checkOrderCarRequestDTO.getOrderId())
                    .comment("Car is not for order")
                    .orderType("stock")
                    .traceId(traceId)
                    .build();

            try {
                log.info("Saving to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);

                outboxEventsStorage.save(OutboxEvent.builder()
                        .json(objectMapper.writeValueAsString(message))
                        .eventType("cancel order")
                        .traceId(traceId)
                        .build());

                log.info("Saved to outbox: orderId={}, traceId={}", message.getOrderId(), traceId);
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize: orderId={}, traceId={}", message.getOrderId(), traceId, e);

                throw new ConversionException();
            }
        }
    }
}
