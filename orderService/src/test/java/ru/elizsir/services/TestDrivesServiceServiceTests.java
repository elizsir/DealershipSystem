package ru.elizsir.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.elizsir.application.dto.request.TestDriveRequestDTO;
import ru.elizsir.application.dto.response.TestDriveResponseDTO;
import ru.elizsir.application.mapping.TestDriveRequestMapper;
import ru.elizsir.application.services.TestDrivesServiceImpl;
import ru.elizsir.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.domain.entities.testDrive.testDriveStates.ApprovedTestDriveState;
import ru.elizsir.domain.entities.testDrive.testDriveStates.BaseTestDriveState;
import ru.elizsir.domain.exceptions.SearchException;
import ru.elizsir.domain.exceptions.TestDriveBookingException;
import ru.elizsir.domain.storages.OutboxEventsStorage;
import ru.elizsir.domain.storages.TestDrivesStorage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TestDrivesServiceServiceTests {

    private final UUID clientId = UUID.randomUUID();
    private final UUID carId = UUID.randomUUID();
    private final UUID testDriveId = UUID.randomUUID();

    @Mock
    private TestDrivesStorage testDrivesStorage;
    @Mock
    private TestDriveRequestMapper testDriveRequestMapper;
    @Mock
    private OutboxEventsStorage outboxEventsStorage;
    @Mock
    private BaseTestDriveState testDriveState;
    @Mock
    private TestDriveRequest testDriveRequest;
    @Mock
    private TestDriveResponseDTO testDriveResponseDTO;

    private ObjectMapper objectMapper;

    @InjectMocks
    private TestDrivesServiceImpl testDrivesService;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        try {
            var field = TestDrivesServiceImpl.class.getDeclaredField("objectMapper");
            field.setAccessible(true);
            field.set(testDrivesService, objectMapper);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject objectMapper", e);
        }
    }

    @Test
    public void shouldAddTestDriveRequestSuccess() throws Exception {
        // Arrange
        LocalDateTime startTime = LocalDateTime.now().plusHours(2);
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, startTime);

        when(testDrivesStorage.findAll()).thenReturn(new ArrayList<>());
        when(testDriveRequestMapper.toModel(eq(testDriveRequestDTO), eq(clientId), eq(null)))
                .thenReturn(testDriveRequest);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO);

        // Assert
        assertNotNull(result);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void shouldAddTestDriveRequestBusyCarFailure() {
        // Arrange
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(carId, startTime);

        TestDriveRequest existingRequest = mock(TestDriveRequest.class);
        when(existingRequest.getCarId()).thenReturn(carId);
        when(existingRequest.getStartTime()).thenReturn(startTime.plusMinutes(10));
        when(existingRequest.getState()).thenReturn(new ApprovedTestDriveState());

        List<TestDriveRequest> requests = new ArrayList<>();
        requests.add(existingRequest);

        when(testDrivesStorage.findAll()).thenReturn(requests);

        // Act and Assert
        TestDriveBookingException exception = assertThrows(TestDriveBookingException.class,
                () -> testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO));
        assertEquals("This car is not free on this time", exception.getMessage());
        verify(testDrivesStorage, never()).save(any());
    }

    @Test
    public void shouldAddTestDriveRequestWithEmptyCarId() throws Exception {
        // Arrange
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        TestDriveRequestDTO testDriveRequestDTO = new TestDriveRequestDTO(null, startTime);

        when(testDrivesStorage.findAll()).thenReturn(new ArrayList<>());
        when(testDriveRequestMapper.toModel(eq(testDriveRequestDTO), eq(clientId), eq(null)))
                .thenReturn(testDriveRequest);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
        when(testDriveRequest.getId()).thenReturn(testDriveId);
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.createTestDriveRequest(clientId, testDriveRequestDTO);

        // Assert
        assertNotNull(result);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
        verify(outboxEventsStorage, times(1)).save(any());
    }

    @Test
    public void findTestDriveRequestByIdSuccess() {
        // Arrange
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.findTestDriveRequestById(testDriveId);

        // Assert
        assertNotNull(result);
        verify(testDrivesStorage, atLeast(1)).findByIdAndIsDeletedFalse(testDriveId);
    }

    @Test
    public void findTestDriveRequestByIdNotFoundFailure() {
        // Arrange
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> testDrivesService.findTestDriveRequestById(testDriveId));
        assertEquals("Test drive request not found", exception.getMessage());
    }

    @Test
    public void deleteTestDriveRequestByIdSuccess() {
        // Arrange
        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        doNothing().when(testDriveRequest).setDeleted(true);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);

        // Act and Assert
        assertDoesNotThrow(() -> testDrivesService.deleteTestDriveRequestById(testDriveId));
        verify(testDriveRequest, times(1)).setDeleted(true);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
    }

    @Test
    public void deleteTestDriveRequestByIdNotFoundFailure() {
        // Arrange
        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> testDrivesService.deleteTestDriveRequestById(testDriveId));
        assertEquals("Test drive request not found", exception.getMessage());
        verify(testDrivesStorage, never()).save(any());
    }

    @Test
    public void restoreTestDriveRequestByIdSuccess() {
        // Arrange
        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        doNothing().when(testDriveRequest).setDeleted(false);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.restoreTestDriveRequestById(testDriveId);

        // Assert
        assertNotNull(result);
        verify(testDriveRequest, times(1)).setDeleted(false);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
    }

    @Test
    public void restoreTestDriveRequestByIdNotFoundFailure() {
        // Arrange
        when(testDrivesStorage.findById(testDriveId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> testDrivesService.restoreTestDriveRequestById(testDriveId));
        assertEquals("Test drive request not found", exception.getMessage());
    }

    @Test
    public void approveTestDriveRequestSuccess() {
        // Arrange
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        when(testDriveRequest.getState()).thenReturn(testDriveState);
        doNothing().when(testDriveState).approve(testDriveRequest);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.approveTestDriveRequest(testDriveId);

        // Assert
        assertNotNull(result);
        verify(testDriveState, times(1)).approve(testDriveRequest);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
    }

    @Test
    public void approveTestDriveRequestNotFoundFailure() {
        // Arrange
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> testDrivesService.approveTestDriveRequest(testDriveId));
        assertEquals("Test drive not found", exception.getMessage());
    }

    @Test
    public void cancelTestDriveRequestSuccess() {
        // Arrange
        String cancellationReason = "Client cancelled";
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        when(testDriveRequest.getState()).thenReturn(testDriveState);
        doNothing().when(testDriveState).cancel(testDriveRequest, cancellationReason);
        when(testDrivesStorage.save(testDriveRequest)).thenReturn(testDriveRequest);
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.of(testDriveRequest));
        when(testDriveRequestMapper.toDTO(testDriveRequest)).thenReturn(testDriveResponseDTO);

        // Act
        TestDriveResponseDTO result = testDrivesService.cancelTestDriveRequest(testDriveId, cancellationReason);

        // Assert
        assertNotNull(result);
        verify(testDriveState, times(1)).cancel(testDriveRequest, cancellationReason);
        verify(testDrivesStorage, times(1)).save(testDriveRequest);
    }

    @Test
    public void cancelTestDriveRequestNotFoundFailure() {
        // Arrange
        when(testDrivesStorage.findByIdAndIsDeletedFalse(testDriveId)).thenReturn(Optional.empty());

        // Act and Assert
        SearchException exception = assertThrows(SearchException.class,
                () -> testDrivesService.cancelTestDriveRequest(testDriveId, "Some reason"));
        assertEquals("Test drive not found", exception.getMessage());
    }
}