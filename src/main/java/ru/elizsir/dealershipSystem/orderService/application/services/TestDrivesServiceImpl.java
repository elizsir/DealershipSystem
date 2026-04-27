package ru.elizsir.dealershipSystem.orderService.application.services;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import ru.elizsir.dealershipSystem.orderService.application.contracts.TestDrivesService;
import ru.elizsir.dealershipSystem.orderService.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.orderService.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.dealershipSystem.orderService.application.mapping.TestDriveRequestMapper;
import ru.elizsir.dealershipSystem.orderService.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.SearchException;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.TestDriveBookingException;
import ru.elizsir.dealershipSystem.orderService.domain.storages.TestDrivesStorage;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class TestDrivesServiceImpl implements TestDrivesService {

    private final TestDrivesStorage testDrivesStorage;
    private final TestDriveRequestMapper testDriveRequestMapper;

    @Override
    public boolean isTestDriveOwner(UUID testDriveRequestId, Authentication authentication){
        UUID userId = UUID.fromString(authentication.getName());
        TestDriveResponseDTO testDrive = findTestDriveRequestById(testDriveRequestId);
        return testDrive.getClientId().equals(userId);
    }

    @Override
    public TestDriveResponseDTO createTestDriveRequest(UUID clientId, TestDriveRequestDTO testDriveRequestDTO){

        Optional<Car> car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drives");
        }

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCar().equals(car.get())){
                if (Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveRequest testDriveRequest = testDriveRequestMapper.toModel(testDriveRequestDTO, clientId, car.get(), null);

        TestDriveRequest result = testDrivesStorage.save(testDriveRequest);

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(result.getId()).get());
    }

    @Override
    public TestDriveResponseDTO updateTestDriveRequest(UUID id, TestDriveRequestDTO testDriveRequestDTO){

        Optional<Car> car = carsStorage.findById(testDriveRequestDTO.getCarId());

        if (car.isEmpty()){
            throw new SearchException("Car not found");
        }

        if (car.get().getTarget() != CarTarget.TEST_DRIVE){
            throw new TestDriveBookingException("This car is not for test drives");
        }

        List<TestDriveRequest> requests = testDrivesStorage.findAll();

        for (TestDriveRequest request : requests){
            if (request.getCar().equals(car.get())){
                if (Math.abs(Duration.between(request.getStartTime(), testDriveRequestDTO.getStartTime()).toMinutes()) <= 30){
                    throw new TestDriveBookingException("This car is not free on this time");
                }
            }
        }

        TestDriveResponseDTO testDriveResponseDTO = findTestDriveRequestById(id);

        TestDriveRequest testDriveRequest = testDriveRequestMapper.toModel(testDriveRequestDTO, testDriveResponseDTO.getClientId(), car.get(), id);

        if (id != null){
            if (testDrivesStorage.findById(id).isEmpty()){
                throw new SearchException("Test drive request not found");
            } else{
                testDriveRequest = TestDriveRequest.builder()
                        .id(id)
                        .createdAt(testDrivesStorage.findById(id).get().getCreatedAt())
                        .isDeleted(testDrivesStorage.findById(id).get().isDeleted())
                        .carId(testDriveRequestDTO.getCarId())
                        .startTime(testDriveRequest.getStartTime())
                        .clientId(testDriveRequest.getClientId())
                        .build();
            }
        }

        TestDriveRequest result = testDrivesStorage.save(testDriveRequest);

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(result.getId()).get());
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
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        return testDriveRequestMapper.toDTO(testDrivesStorage.findById(id).get());
    }

    @Override
    public void deleteTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(true);

        testDrivesStorage.save(testDriveRequest);
    }

    @Override
    public TestDriveResponseDTO restoreTestDriveRequestById(UUID id){
        if (testDrivesStorage.findById(id).isEmpty()){
            throw new SearchException("Test drive request not found");
        }

        TestDriveRequest testDriveRequest = testDrivesStorage.findById(id).get();
        testDriveRequest.setDeleted(false);

        return testDriveRequestMapper.toDTO(testDrivesStorage.save(testDriveRequest));
    }
}