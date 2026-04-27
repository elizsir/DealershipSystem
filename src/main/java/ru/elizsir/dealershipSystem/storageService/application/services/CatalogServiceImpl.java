package ru.elizsir.dealershipSystem.storageService.application.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.storageService.application.contracts.CatalogService;
import ru.elizsir.dealershipSystem.storageService.application.contracts.models.CarFilterParameters;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarFilterRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarModelRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.CarRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.request.SparePartRequestDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarModelResponseDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.CarResponseDTO;
import ru.elizsir.dealershipSystem.storageService.application.dto.response.SparePartResponseDTO;
import ru.elizsir.dealershipSystem.storageService.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.storageService.application.mapping.CarModelMapper;
import ru.elizsir.dealershipSystem.storageService.application.mapping.CarFilterMapper;
import ru.elizsir.dealershipSystem.storageService.application.mapping.SparePartMapper;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.storageService.domain.entities.cars.CarModelBuilder;
import ru.elizsir.dealershipSystem.storageService.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.storageService.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.storageService.domain.storages.CarModelsStorage;
import ru.elizsir.dealershipSystem.storageService.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.storageService.domain.storages.SparePartsStorage;
import ru.elizsir.dealershipSystem.storageService.infrastructure.CarSpecifications;

import java.util.*;

@Service
@AllArgsConstructor
public class CatalogServiceImpl implements CatalogService {
    private final CarSpecifications carSpecifications;
    private final CarsStorage carsStorage;
    private final SparePartsStorage sparePartsStorage;
    private final CarModelsStorage carModelsStorage;
    private final CarMapper carMapper;
    private final CarFilterMapper filterMapper;
    private final SparePartMapper sparePartMapper;
    private final CarModelMapper carModelMapper;

    @Override
    public CarResponseDTO createCar(CarRequestDTO carDTO){
        Optional<CarModel> carModel = carModelsStorage.findById(carDTO.getCarModelId());

        if (carModel.isEmpty()){
            throw new SearchException("Car model not found");
        }

        SparePart wheels = carDTO.getWheelsId() == null ? null : sparePartsStorage.findById(carDTO.getWheelsId()).get();
        SparePart transmission = carDTO.getTransmissionId() == null ? null : sparePartsStorage.findById(carDTO.getTransmissionId()).get();
        SparePart rudder = carDTO.getRudderId() == null ? null : sparePartsStorage.findById(carDTO.getRudderId()).get();
        SparePart interior = carDTO.getInteriorId() == null ? null : sparePartsStorage.findById(carDTO.getInteriorId()).get();

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels, transmission, interior, rudder, null);;

        Car result = carsStorage.save(car);

        return carMapper.toDTO(carsStorage.findById(result.getId()).get());
    }

    @Override
    public CarResponseDTO updateCar(UUID id, CarRequestDTO carDTO){
        Optional<CarModel> carModel = carModelsStorage.findById(carDTO.getCarModelId());

        if (carModel.isEmpty()){
            throw new SearchException("Car model not found");
        }

        SparePart wheels = carDTO.getWheelsId() == null ? null : sparePartsStorage.findById(carDTO.getWheelsId()).get();
        SparePart transmission = carDTO.getTransmissionId() == null ? null : sparePartsStorage.findById(carDTO.getTransmissionId()).get();
        SparePart rudder = carDTO.getRudderId() == null ? null : sparePartsStorage.findById(carDTO.getRudderId()).get();
        SparePart interior = carDTO.getInteriorId() == null ? null : sparePartsStorage.findById(carDTO.getInteriorId()).get();

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels, transmission, interior, rudder, id);

        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        } else{
            car = new CarBuilder()
                    .withId(id)
                    .withCreatedAt(carsStorage.findById(id).get().getCreatedAt())
                    .withIsDeleted(carsStorage.findById(id).get().isDeleted())
                    .withCarModel(car.getCarModel())
                    .withCarTarget(car.getTarget())
                    .withColor(car.getColor())
                    .withFuel(car.getFuel())
                    .withInterior(car.getInterior())
                    .withRudder(car.getRudder())
                    .withTransmission(car.getTransmission())
                    .withVehicleDrive(car.getVehicleDrive())
                    .withWheels(car.getWheels())
                    .build();
        }

        Car result = carsStorage.save(car);

        return carMapper.toDTO(carsStorage.findById(result.getId()).get());
    }

    @Override
    public void deleteCarById(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        Car car = carsStorage.findById(id).get();

        car.setDeleted(true);

        carsStorage.save(car);
    }

    @Override
    public CarResponseDTO restoreCarById(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        Car car = carsStorage.findById(id).get();
        car.setDeleted(false);

        return carMapper.toDTO(carsStorage.save(car));
    }

    @Override
    public CarResponseDTO findCarById(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        return carMapper.toDTO(carsStorage.findById(id).get());
    }

    @Override
    public List<CarResponseDTO> findAllCars(CarFilterRequestDTO carFilterDTO) {
        CarFilterParameters filterParameters = filterMapper.toModel(carFilterDTO);

        List<Car> cars = carsStorage.findAll(carSpecifications.filter(filterParameters));

        return cars.stream().map(carMapper::toDTO).toList();
    }

    @Override
    public SparePartResponseDTO createSparePart(SparePartRequestDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID modelId : uuidCompatibleModels){
            Optional<CarModel> carModel = carModelsStorage.findById(modelId);

            if (carModel.isEmpty()){
                throw new SearchException("Car Model not found");
            }

            compatibleModels.add(carModel.get());
        }

        SparePart sparePart = sparePartMapper.toModel(sparePartDTO, compatibleModels, null);

        SparePart result = sparePartsStorage.save(sparePart);

        return sparePartMapper.toDTO(sparePartsStorage.findById(result.getId()).get());
    }

    @Override
    public SparePartResponseDTO updateSparePart(UUID id, SparePartRequestDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID modelId : uuidCompatibleModels){
            Optional<CarModel> carModel = carModelsStorage.findById(modelId);

            if (carModel.isEmpty()){
                throw new SearchException("Car Model not found");
            }

            compatibleModels.add(carModel.get());
        }

        SparePart sparePart = sparePartMapper.toModel(sparePartDTO, compatibleModels, id);;

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        } else{
            sparePart = SparePart.builder()
                    .cost(sparePart.getCost())
                    .model(sparePart.getModel())
                    .category(sparePart.getCategory())
                    .createdAt(sparePartsStorage.findById(id).get().getCreatedAt())
                    .id(sparePart.getId())
                    .isDeleted(sparePartsStorage.findById(id).get().isDeleted())
                    .compatibleModels(sparePart.getCompatibleModels())
                    .build();
        }

        SparePart result = sparePartsStorage.save(sparePart);

        return sparePartMapper.toDTO(sparePartsStorage.findById(result.getId()).get());
    }

    @Override
    public void deleteSparePartById(UUID id){

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        SparePart sparePart = sparePartsStorage.findById(id).get();
        sparePart.setDeleted(true);

        sparePartsStorage.save(sparePart);
    }

    @Override
    public SparePartResponseDTO restoreSparePartById(UUID id){

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        SparePart sparePart = sparePartsStorage.findById(id).get();
        sparePart.setDeleted(false);

        return sparePartMapper.toDTO(sparePartsStorage.save(sparePart));
    }

    @Override
    public SparePartResponseDTO findSparePartById(UUID id){

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        return sparePartMapper.toDTO(sparePartsStorage.findById(id).get());
    }

    @Override
    public List<SparePartResponseDTO> findAllSpareParts(){
        return sparePartsStorage.findAll().stream().map(sparePartMapper::toDTO).toList();
    }


    @Override
    public CarModelResponseDTO createCarModel(CarModelRequestDTO carModelDTO){
        Optional<SparePart> wheels = sparePartsStorage.findById(carModelDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePart> transmission = sparePartsStorage.findById(carModelDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePart> rudder = sparePartsStorage.findById(carModelDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePart> interior = sparePartsStorage.findById(carModelDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels.get(), interior.get(), rudder.get(), transmission.get(), null);;

        CarModel result = carModelsStorage.save(carModel);

        return carModelMapper.toDTO(carModelsStorage.findById(result.getId()).get());
    }

    @Override
    public CarModelResponseDTO updateCarModel(UUID id, CarModelRequestDTO carModelDTO){
        Optional<SparePart> wheels = sparePartsStorage.findById(carModelDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePart> transmission = sparePartsStorage.findById(carModelDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePart> rudder = sparePartsStorage.findById(carModelDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePart> interior = sparePartsStorage.findById(carModelDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels.get(), interior.get(), rudder.get(), transmission.get(), id);;


        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        } else{
            carModel = new CarModelBuilder()
                    .withId(id)
                    .withCreatedAt(carModelsStorage.findById(id).get().getCreatedAt())
                    .withIsDeleted(carModelsStorage.findById(id).get().isDeleted())
                    .withInterior(carModel.getInterior())
                    .withRudder(carModel.getRudder())
                    .withTransmission(carModel.getTransmission())
                    .withWheels(carModel.getWheels())
                    .withBody(carModel.getBody())
                    .withModel(carModel.getModel())
                    .withBrand(carModel.getModel())
                    .withCost(carModel.getBaseCost())
                    .withEngineCapacity(carModel.getEngineCapacity())
                    .withPower(carModel.getPower())
                    .build();
        }

        CarModel result = carModelsStorage.save(carModel);

        return carModelMapper.toDTO(carModelsStorage.findById(result.getId()).get());
    }

    @Override
    public void deleteCarModelById(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        CarModel carModel = carModelsStorage.findById(id).get();
        carModel.setDeleted(true);

        carModelsStorage.save(carModel);
    }

    @Override
    public CarModelResponseDTO restoreCarModelById(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        CarModel carModel = carModelsStorage.findById(id).get();
        carModel.setDeleted(false);

        return carModelMapper.toDTO(carModelsStorage.save(carModel));
    }

    @Override
    public CarModelResponseDTO findCarModelById(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        return carModelMapper.toDTO(carModelsStorage.findById(id).get());
    }

    @Override
    public List<CarModelResponseDTO> findAllCarModels(){
        return carModelsStorage.findAll().stream().map(carModelMapper::toDTO).toList();
    }


    @Override
    public CarResponseDTO addCarForTestDrive(UUID id){

        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        return updateCar(id, new CarRequestDTO(car.get().getCarModel().getId(), car.get().getFuel()
                .name(), car.get().getVehicleDrive().name(), "test_drive", car.get().getCost().getCost(),
                car.get().getColor().name(), car.get().getWheels().getId(), car.get().getTransmission().getId(),
                car.get().getRudder().getId(), car.get().getInterior().getId()));
    }

    @Override
    public void deleteCarForTestDriveById(UUID id){
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        Car newCar = new CarBuilder()
                .withCarModel(car.get().getCarModel())
                .withVehicleDrive(car.get().getVehicleDrive())
                .withTransmission(car.get().getTransmission())
                .withRudder(car.get().getRudder())
                .withInterior(car.get().getInterior())
                .withCreatedAt(car.get().getCreatedAt())
                .withCarTarget(CarTarget.STOCK)
                .withId(car.get().getId())
                .withFuel(car.get().getFuel())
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
        Optional<Car> car = carsStorage.findById(id);

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drive");
        }

        return carMapper.toDTO(car.get());
    }
}