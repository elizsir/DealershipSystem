package ru.elizsir.dealershipSystem.application.services;

import lombok.AllArgsConstructor;
import ru.elizsir.dealershipSystem.application.contracts.CatalogService;
import ru.elizsir.dealershipSystem.application.contracts.FilterCarsService;
import ru.elizsir.dealershipSystem.application.contracts.models.FilterParameters;
import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.CarFilterDTO;
import ru.elizsir.dealershipSystem.application.dto.CarModelDTO;
import ru.elizsir.dealershipSystem.application.dto.SparePartDTO;
import ru.elizsir.dealershipSystem.application.mapping.CarMapper;
import ru.elizsir.dealershipSystem.application.mapping.CarModelMapper;
import ru.elizsir.dealershipSystem.application.mapping.FilterMapper;
import ru.elizsir.dealershipSystem.application.mapping.SparePartMapper;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;
import ru.elizsir.dealershipSystem.domain.storages.CarModelsStorage;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.SparePartsStorage;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CarsStorage carsStorage;
    private final FilterCarsService filterCarsService;
    private final SparePartsStorage sparePartsStorage;
    private final CarModelsStorage carModelsStorage;
    private final CarMapper carMapper;
    private final FilterMapper filterMapper;
    private final SparePartMapper sparePartMapper;
    private final CarModelMapper carModelMapper;

    @Override
    public void addCar(CarDTO carDTO){
        CarModel carModel = carModelsStorage.findById(carDTO.getCarModelId());
        SparePart wheels = sparePartsStorage.findByID(carDTO.getWheelsId());
        SparePart transmission = sparePartsStorage.findByID(carDTO.getTransmissionId());
        SparePart rudder = sparePartsStorage.findByID(carDTO.getRudderId());
        SparePart interior = sparePartsStorage.findByID(carDTO.getInteriorId());

        Car car = carMapper.toModel(carDTO, carModel, wheels, transmission, interior, rudder);

        carsStorage.add(car);
    }

    @Override
    public void deleteCar(UUID id){
        carsStorage.delete(id);
    }

    @Override
    public Car findCarById(UUID id){
        return carsStorage.findById(id);
    }

    @Override
    public List<Car> findAllCars(){
        return carsStorage.findAll();
    }

    @Override
    public List<Car> findAllCars(CarFilterDTO carFilterDTO) {

        List<Car> cars = carsStorage.findAll();
        FilterParameters filterParameters = filterMapper.toModel(carFilterDTO);

        cars = filterCarsService.filterByTarget(cars, filterParameters.getTargets());
        cars = filterCarsService.filterByCost(cars, filterParameters.getMinCost(), filterParameters.getMaxCost());
        cars = filterCarsService.filterByBrand(cars, filterParameters.getBrands());
        cars = filterCarsService.filterByModel(cars, filterParameters.getModels());
        cars = filterCarsService.filterByBody(cars, filterParameters.getBodies());
        cars = filterCarsService.filterByFuel(cars, filterParameters.getFuels());
        cars = filterCarsService.filterByPower(cars, filterParameters.getMinPower(), filterParameters.getMaxPower());
        cars = filterCarsService.filterByEngineCapacity(cars, filterParameters.getMinEngineCapacity(), filterParameters.getMaxEngineCapacity());
        cars = filterCarsService.filterByVehicleDrive(cars, filterParameters.getVehicleDrives());
        cars = filterCarsService.filterByColor(cars, filterParameters.getColors());
        cars = filterCarsService.filterByTransmission(cars, filterParameters.getTransmissions());

        return cars;
    }

    @Override
    public void updateCar(CarDTO carDTO){
        carsStorage.delete(carDTO.getCarId());
        addCar(carDTO);
    }


    @Override
    public void addSparePart(SparePartDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID id : uuidCompatibleModels){
            compatibleModels.add(carModelsStorage.findById(id));
        }

        SparePart sparePart = sparePartMapper.toModel(sparePartDTO, compatibleModels);

        sparePartsStorage.add(sparePart);
    }

    @Override
    public void deleteSparePart(UUID id){
        sparePartsStorage.delete(id);
    }

    @Override
    public SparePart findSparePartById(UUID id){
        return sparePartsStorage.findByID(id);
    }

    @Override
    public List<SparePart> findAllSpareParts(){
        return sparePartsStorage.findAll();
    }

    @Override
    public void updateSparePart(SparePartDTO sparePartDTO){
        sparePartsStorage.delete(sparePartDTO.getSparePartId());
        addSparePart(sparePartDTO);
    }


    @Override
    public void addCarModel(CarModelDTO carModelDTO){
        SparePart wheels = sparePartsStorage.findByID(carModelDTO.getWheelsId());
        SparePart transmission = sparePartsStorage.findByID(carModelDTO.getTransmissionId());
        SparePart rudder = sparePartsStorage.findByID(carModelDTO.getRudderId());
        SparePart interior = sparePartsStorage.findByID(carModelDTO.getInteriorId());

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels, interior, rudder, transmission);

        carModelsStorage.add(carModel);
    }

    @Override
    public void deleteCarModel(UUID id){
        carModelsStorage.delete(id);
    }

    @Override
    public CarModel findCarModelById(UUID id){
        return carModelsStorage.findById(id);
    }

    @Override
    public List<CarModel> findAllCarModels(){
        return carModelsStorage.findAll();
    }

    @Override
    public void updateCarModel(CarModelDTO carModelDTO){
        carModelsStorage.delete(carModelDTO.getCarModelId());
        addCarModel(carModelDTO);
    }
}