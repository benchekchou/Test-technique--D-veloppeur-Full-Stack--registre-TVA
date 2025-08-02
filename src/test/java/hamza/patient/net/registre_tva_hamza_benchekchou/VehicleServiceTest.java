package hamza.patient.net.registre_tva_hamza_benchekchou;

import hamza.patient.net.registre_tva_hamza_benchekchou.model.Vehicle;
import hamza.patient.net.registre_tva_hamza_benchekchou.repository.VehicleRepository;
import hamza.patient.net.registre_tva_hamza_benchekchou.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testSaveVehicle_WithValidData_ShouldSaveVehicle() {
        // Arrange
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");
        vehicle.setEntryDate(LocalDate.now());
        vehicle.setOperationCode(1);
        vehicle.setDescription("Test Vehicle");

        when(vehicleRepository.findWithHighestSequenceNumber()).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle savedVehicle = invocation.getArgument(0);
            savedVehicle.setId(1L);
            return savedVehicle;
        });

        // Act
        Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);

        // Assert
        assertNotNull(savedVehicle);
        assertEquals("0001", savedVehicle.getSequenceNumber());
        verify(vehicleRepository, times(1)).save(vehicle);
    }

    @Test
    public void testSaveVehicle_WithFutureEntryDate_ShouldThrowException() {
        // Arrange
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");
        vehicle.setEntryDate(LocalDate.now().plusDays(1)); // Future date
        vehicle.setOperationCode(1);
        vehicle.setDescription("Test Vehicle");

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            vehicleService.saveVehicle(vehicle);
        });

        assertEquals("Entry date cannot be in the future", exception.getMessage());
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    public void testSaveVehicle_WithNullEntryDate_ShouldSetTodayDate() {
        // Arrange
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");
        vehicle.setEntryDate(null); // Null date should be set to today
        vehicle.setOperationCode(1);
        vehicle.setDescription("Test Vehicle");

        when(vehicleRepository.findWithHighestSequenceNumber()).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle savedVehicle = invocation.getArgument(0);
            savedVehicle.setId(1L);
            return savedVehicle;
        });

        // Act
        Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);

        // Assert
        assertNotNull(savedVehicle);
        assertEquals(LocalDate.now(), savedVehicle.getEntryDate());
        verify(vehicleRepository, times(1)).save(vehicle);
    }

    @Test
    public void testSaveVehicle_WithExistingSequence_ShouldIncrementSequence() {
        // Arrange
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");
        vehicle.setEntryDate(LocalDate.now());
        vehicle.setOperationCode(1);
        vehicle.setDescription("Test Vehicle");

        Vehicle existingVehicle = new Vehicle();
        existingVehicle.setSequenceNumber("0042");

        when(vehicleRepository.findWithHighestSequenceNumber()).thenReturn(Optional.of(existingVehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle savedVehicle = invocation.getArgument(0);
            savedVehicle.setId(1L);
            return savedVehicle;
        });

        // Act
        Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);

        // Assert
        assertNotNull(savedVehicle);
        assertEquals("0043", savedVehicle.getSequenceNumber());
        verify(vehicleRepository, times(1)).save(vehicle);
    }

    @Test
    public void testSaveVehicle_WithMaxSequence_ShouldResetToOne() {
        // Arrange
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");
        vehicle.setEntryDate(LocalDate.now());
        vehicle.setOperationCode(1);
        vehicle.setDescription("Test Vehicle");

        Vehicle existingVehicle = new Vehicle();
        existingVehicle.setSequenceNumber("9999");

        when(vehicleRepository.findWithHighestSequenceNumber()).thenReturn(Optional.of(existingVehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle savedVehicle = invocation.getArgument(0);
            savedVehicle.setId(1L);
            return savedVehicle;
        });

        // Act
        Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);

        // Assert
        assertNotNull(savedVehicle);
        assertEquals("0001", savedVehicle.getSequenceNumber());
        verify(vehicleRepository, times(1)).save(vehicle);
    }
}