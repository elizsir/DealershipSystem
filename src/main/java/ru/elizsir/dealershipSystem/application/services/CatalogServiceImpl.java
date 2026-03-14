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
import ru.elizsir.dealershipSystem.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.domain.storages.CarModelsStorage;
import ru.elizsir.dealershipSystem.domain.storages.CarsStorage;
import ru.elizsir.dealershipSystem.domain.storages.SparePartsStorage;

import java.util.*;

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
    public Car saveCar(CarDTO carDTO){
        Optional<CarModel> carModel = carModelsStorage.findById(carDTO.getCarModelId());

        if (carModel.isEmpty()){
            throw new SearchException("Car model not found");
        }

        Optional<SparePart> wheels = sparePartsStorage.findById(carDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePart> transmission = sparePartsStorage.findById(carDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePart> rudder = sparePartsStorage.findById(carDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePart> interior = sparePartsStorage.findById(carDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        Car car = carMapper.toModel(carDTO, carModel.get(), wheels.get(), transmission.get(), interior.get(), rudder.get());

        if (car.getId() != null && carsStorage.findById(car.getId()).isEmpty()){
            throw new SearchException("Car not found");
        }

        return carsStorage.save(car);
    }

    @Override
    public void deleteCar(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        carsStorage.deleteById(id);
    }

    @Override
    public Car findCarById(UUID id){
        if (carsStorage.findById(id).isEmpty()){
            throw new SearchException("Car not found");
        }

        return carsStorage.findById(id).get();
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
    public SparePart saveSparePart(SparePartDTO sparePartDTO){
        Set<UUID> uuidCompatibleModels = sparePartDTO.getCompatibleModels();
        Set<CarModel> compatibleModels = new HashSet<CarModel>();

        for (UUID id : uuidCompatibleModels){
            Optional<CarModel> carModel = carModelsStorage.findById(id);

            if (carModel.isEmpty()){
                throw new SearchException("Car Model not found");
            }

            compatibleModels.add(carModel.get());
        }

        SparePart sparePart = sparePartMapper.toModel(sparePartDTO, compatibleModels);

        if (sparePart.getId() != null && sparePartsStorage.findById(sparePart.getId()).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        return sparePartsStorage.save(sparePart);
    }

    @Override
    public void deleteSparePart(UUID id){

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        sparePartsStorage.deleteById(id);
    }

    @Override
    public SparePart findSparePartById(UUID id){

        if (sparePartsStorage.findById(id).isEmpty()){
            throw new SearchException("Spare part not found");
        }

        return sparePartsStorage.findById(id).get();
    }

    @Override
    public List<SparePart> findAllSpareParts(){
        return sparePartsStorage.findAll();
    }


    @Override
    public CarModel saveCarModel(CarModelDTO carModelDTO){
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

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels.get(), interior.get(), rudder.get(), transmission.get());

        if (carModel.getId() != null && carModelsStorage.findById(carModel.getId()).isEmpty()){
            throw new SearchException("Car model not found");
        }

        return carModelsStorage.save(carModel);
    }

    @Override
    public void deleteCarModel(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        carModelsStorage.deleteById(id);
    }

    @Override
    public CarModel findCarModelById(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        return carModelsStorage.findById(id).get();
    }

    @Override
    public List<CarModel> findAllCarModels(){
        return carModelsStorage.findAll();
    }
}