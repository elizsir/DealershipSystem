package ru.elizsir.dealershipSystem.application.contracts;

import ru.elizsir.dealershipSystem.application.dto.CarDTO;
import ru.elizsir.dealershipSystem.application.dto.CarFilterDTO;
import ru.elizsir.dealershipSystem.application.dto.CarModelDTO;
import ru.elizsir.dealershipSystem.application.dto.SparePartDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.cars.CarModel;
import ru.elizsir.dealershipSystem.domain.entities.spareParts.SparePart;

import java.util.List;
import java.util.UUID;

public interface CatalogService{

    Car saveCar(CarDTO carDTO);
    void deleteCar(UUID id);
    Car findCarById(UUID id);
    List<Car> findAllCars();
    List<Car> findAllCars(CarFilterDTO carFilterDTO);


    SparePart saveSparePart(SparePartDTO sparePartDTO);
    void deleteSparePart(UUID id);
    SparePart findSparePartById(UUID id);
    List<SparePart> findAllSpareParts();


    CarModel saveCarModel(CarModelDTO carModelDTO);
    void deleteCarModel(UUID id);
    CarModel findCarModelById(UUID id);
    List<CarModel> findAllCarModels();
}