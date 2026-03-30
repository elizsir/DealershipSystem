package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.util.UUID;

@Component
@AllArgsConstructor
public class TestDriveRequestMapper {
    private final ModelMapper modelMapper;

    public TestDriveRequest toModel(TestDriveRequestDTO testDriveRequestDTO, User client, Car car, UUID id){

        return TestDriveRequest.builder()
                .client(client)
                .car(car)
                .startTime(testDriveRequestDTO.getStartTime())
                .id(id)
                .build();
    }

    public TestDriveResponseDTO toDTO(TestDriveRequest testDriveRequest){
        return new TestDriveResponseDTO(
                testDriveRequest.getClient().getId(),
                testDriveRequest.getCar().getId(),
                testDriveRequest.getStartTime(),
                testDriveRequest.getId(),
                testDriveRequest.getCreatedAt().toString(),
                testDriveRequest.getUpdatedAt().toString(),
                testDriveRequest.isDeleted()
        );
    }
}