package ru.elizsir.application.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.CarModelsService;
import ru.elizsir.application.dto.request.CarModelRequestDTO;
import ru.elizsir.application.dto.response.CarModelResponseDTO;
import ru.elizsir.application.mapping.CarModelMapper;
import ru.elizsir.domain.entities.cars.CarModel;
import ru.elizsir.domain.entities.cars.CarModelBuilder;
import ru.elizsir.domain.entities.spareParts.SparePartInfo;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.storages.CarModelsStorage;
import ru.elizsir.domain.storages.SparePartsInfoStorage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CarModelsServiceImpl implements CarModelsService {
    private final CarModelsStorage carModelsStorage;
    private final CarModelMapper carModelMapper;
    private final SparePartsInfoStorage sparePartsInfoStorage;

    @Override
    @Transactional
    public CarModelResponseDTO createCarModel(CarModelRequestDTO carModelDTO){
        Optional<SparePartInfo> wheels = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePartInfo> transmission = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePartInfo> rudder = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePartInfo> interior = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels.get(), interior.get(), rudder.get(), transmission.get(), null);;

        CarModel result = carModelsStorage.save(carModel);

        return carModelMapper.toDTO(carModelsStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public CarModelResponseDTO updateCarModel(UUID id, CarModelRequestDTO carModelDTO){
        Optional<SparePartInfo> wheels = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getWheelsId());

        if (wheels.isEmpty()){
            throw new SearchException("Wheels not found");
        }

        Optional<SparePartInfo> transmission = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getTransmissionId());

        if (transmission.isEmpty()){
            throw new SearchException("Transmission not found");
        }

        Optional<SparePartInfo> rudder = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getRudderId());

        if (rudder.isEmpty()){
            throw new SearchException("Rudder not found");
        }

        Optional<SparePartInfo> interior = sparePartsInfoStorage.findByIdAndIsDeletedFalse(carModelDTO.getInteriorId());

        if (interior.isEmpty()){
            throw new SearchException("Interior not found");
        }

        CarModel carModel = carModelMapper.toModel(carModelDTO, wheels.get(), interior.get(), rudder.get(), transmission.get(), id);;


        if (carModelsStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Car model not found");
        } else{
            carModel = new CarModelBuilder()
                    .withId(id)
                    .withCreatedAt(carModelsStorage.findByIdAndIsDeletedFalse(id).get().getCreatedAt())
                    .withIsDeleted(carModelsStorage.findByIdAndIsDeletedFalse(id).get().isDeleted())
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

        return carModelMapper.toDTO(carModelsStorage.findByIdAndIsDeletedFalse(result.getId()).get());
    }

    @Override
    @Transactional
    public void deleteCarModelById(UUID id){

        if (carModelsStorage.findById(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        CarModel carModel = carModelsStorage.findById(id).get();
        carModel.setDeleted(true);

        carModelsStorage.save(carModel);
    }

    @Override
    @Transactional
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

        if (carModelsStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Car model not found");
        }

        return carModelMapper.toDTO(carModelsStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Override
    public List<CarModelResponseDTO> findAllCarModels(){
        return carModelsStorage.findAll().stream().map(carModelMapper::toDTO).toList();
    }
}
