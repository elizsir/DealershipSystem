package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.users.User;

@AllArgsConstructor
public class TestDriveRequestMapper {
    private final ModelMapper modelMapper;

    public TestDriveRequest toModel(TestDriveRequestDTO testDriveRequestDTO, User client, Car car){
        return new TestDriveRequest(
                client,
                car,
                testDriveRequestDTO.getStartTime(),
                testDriveRequestDTO.getRequestId());
    }

    public TestDriveRequestDTO toDTO(TestDriveRequest testDriveRequest){
        return new TestDriveRequestDTO(
                testDriveRequest.getClient().getId(),
                testDriveRequest.getCar().getId(),
                testDriveRequest.getStartTime(),
                testDriveRequest.getId()
        );
    }
}