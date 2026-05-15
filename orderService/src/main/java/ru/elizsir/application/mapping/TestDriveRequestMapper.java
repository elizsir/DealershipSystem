package ru.elizsir.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ru.elizsir.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.domain.entities.testDrive.testDriveStates.CreatedTestDriveState;

import java.util.UUID;

@Component
@AllArgsConstructor
public class TestDriveRequestMapper {
    private final ModelMapper modelMapper;

    public TestDriveRequest toModel(TestDriveRequestDTO testDriveRequestDTO, UUID clientId, UUID id){

        return TestDriveRequest.builder()
                .clientId(clientId)
                .carId(testDriveRequestDTO.getCarId())
                .startTime(testDriveRequestDTO.getStartTime())
                .id(id)
                .state(new CreatedTestDriveState())
                .build();
    }

    public TestDriveResponseDTO toDTO(TestDriveRequest testDriveRequest){
        String cancellationReason = testDriveRequest.getCancellationReason().isEmpty() ? null : testDriveRequest.getCancellationReason().get();

        return new TestDriveResponseDTO(
                testDriveRequest.getClientId(),
                testDriveRequest.getCarId(),
                testDriveRequest.getStartTime(),
                testDriveRequest.getId(),
                testDriveRequest.getCreatedAt().toString(),
                testDriveRequest.getUpdatedAt().toString(),
                cancellationReason,
                testDriveRequest.isDeleted()
        );
    }
}