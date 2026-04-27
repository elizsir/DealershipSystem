package ru.elizsir.dealershipSystem.orderService.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.dealershipSystem.orderService.domain.entities.testDrive.TestDriveRequest;

import java.util.UUID;

@Component
@AllArgsConstructor
public class TestDriveRequestMapper {
    private final ModelMapper modelMapper;

    public TestDriveRequest toModel(TestDriveRequestDTO testDriveRequestDTO, UUID clientId, UUID carId, UUID id){

        return TestDriveRequest.builder()
                .clientId(clientId)
                .carId(carId)
                .startTime(testDriveRequestDTO.getStartTime())
                .id(id)
                .build();
    }

    public TestDriveResponseDTO toDTO(TestDriveRequest testDriveRequest){
        return new TestDriveResponseDTO(
                testDriveRequest.getClientId(),
                testDriveRequest.getCarId(),
                testDriveRequest.getStartTime(),
                testDriveRequest.getId(),
                testDriveRequest.getCreatedAt().toString(),
                testDriveRequest.getUpdatedAt().toString(),
                testDriveRequest.isDeleted()
        );
    }
}