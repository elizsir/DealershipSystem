package ru.elizsir.application.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.elizsir.application.contracts.services.TestDrivesService;
import ru.elizsir.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.application.exceptions.ConversionException;
import ru.elizsir.application.mapping.TestDriveRequestMapper;
import ru.elizsir.converters.UUIDConverter;
import ru.elizsir.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.domain.entities.testDrive.testDriveStates.ApprovedTestDriveState;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.exceptions.TestDriveBookingException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.TestDrivesStorage;
import ru.elizsir.events.OutboxEvent;
import ru.elizsir.messages.request.TestDriveOperationMessage;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class TestDrivesServiceImpl implements TestDrivesService {

    private final TestDrivesStorage testDrivesStorage;
    private final TestDriveRequestMapper testDriveRequestMapper;
    private final ObjectMapper objectMapper;
    private final OutboxEventsStorage outboxEventsStorage;

    @Override
    public boolean isTestDriveOwner(UUID testDriveRequestId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        TestDriveResponseDTO testDrive = findTestDriveRequestById(testDriveRequestId);
        return testDrive.getClientId().equals(userId);
    }

    @Override
    public TestDriveResponseDTO createTestDriveRequest(UUID clientId, TestDriveRequestDTO testDriveRequestDTO){

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCarId().equals(testDriveRequestDTO.getCarId())){
                if ((Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30)
                        && (request.getState() instanceof ApprovedTestDriveState)){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveRequest testDriveRequest = testDriveRequestMapper.toModel(testDriveRequestDTO, clientId, null);

        TestDriveRequest result = testDrivesStorage.save(testDriveRequest);

        String traceIdStr = MDC.get("traceId");
        UUID traceId = UUIDConverter.fromString(traceIdStr);

        TestDriveOperationMessage message = TestDriveOperationMessage.builder()
                .testDriveId(result.getId())
                .carId(testDriveRequestDTO.getCarId())
                .traceId(traceId)
                .build();

        try {
            log.info("Saving to outbox: orderId={}, traceId={}", result.getId(), traceId);

            outboxEventsStorage.save(OutboxEvent.builder()
                    .eventType("check test drive car")
                    .json(objectMapper.writeValueAsString(message))
                    .traceId(traceId)
                    .build());

            log.info("Saved to outbox: orderId={}, traceId={}", result.getId(), traceId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize: orderId={}, traceId={}", result.getId(), traceId, e);
            throw new ConversionException();
        }

        return testDriveRequestMapper.toDTO(result);
    }

    @Override
    public List<TestDriveResponseDTO> findAllTestDriveRequests(Authentication authentication){
        List<TestDriveRequest> testDriveRequests = testDrivesStorage.findAll();

        if (authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER") ||
                        authority.getAuthority().equals("ROLE_WAREHOUSE_ADMIN") ||
                        authority.getAuthority().equals("ROLE_SYSTEM_ADMIN"))){
            testDriveRequests = testDriveRequests.stream().filter(order -> order.getClientId().equals(UUID.fromString(authentication.getName()))).toList();
        }


        return testDriveRequests.stream().map(testDriveRequestMapper::toDTO).toList();
    }

    @Override
    public TestDriveResponseDTO findTestDriveRequestById(UUID id){
        if (testDrivesStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        return testDriveRequestMapper.toDTO(testDrivesStorage.findByIdAndIsDeletedFalse(id).get());
    }

    @Override
    @Transactional
    public void deleteTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(true);

        testDrivesStorage.save(testDriveRequest);
    }

    @Override
    @Transactional
    public TestDriveResponseDTO restoreTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(false);

        return testDriveRequestMapper.toDTO(testDrivesStorage.save(testDriveRequest));
    }

    @Override
    @Transactional
    public TestDriveResponseDTO approveTestDriveRequest(UUID id) {
        if (testDrivesStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Test drive not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findByIdAndIsDeletedFalse(id).get();
        testDriveRequest.getState().approve(testDriveRequest);

        testDrivesStorage.save(testDriveRequest);

        return findTestDriveRequestById(id);
    }

    @Override
    @Transactional
    public TestDriveResponseDTO cancelTestDriveRequest(UUID id, String cancellationReason) {
        if (testDrivesStorage.findByIdAndIsDeletedFalse(id).isEmpty()){
            throw new SearchException("Test drive not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findByIdAndIsDeletedFalse(id).get();
        testDriveRequest.getState().cancel(testDriveRequest, cancellationReason);

        testDrivesStorage.save(testDriveRequest);

        return findTestDriveRequestById(id);
    }
}