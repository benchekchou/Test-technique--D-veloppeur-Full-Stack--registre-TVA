package hamza.patient.net.registre_tva_hamza_benchekchou;

import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleCheckoutDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleRegisterDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import hamza.patient.net.registre_tva_hamza_benchekchou.exception.ResourceNotFoundException;
import hamza.patient.net.registre_tva_hamza_benchekchou.mapper.VehicleMapper;
import hamza.patient.net.registre_tva_hamza_benchekchou.repository.VehicleEntryRepository;
import hamza.patient.net.registre_tva_hamza_benchekchou.service.VehicleEntryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class VehicleEntryServiceTest {

    @Mock
    private VehicleEntryRepository vehicleEntryRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleEntryService vehicleEntryService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllVehicles_ShouldReturnAllVehicles() {
        // Arrange
        VehicleEntry vehicle1 = new VehicleEntry();
        vehicle1.setId(1L);
        vehicle1.setLicensePlate("ABC123");
        
        VehicleEntry vehicle2 = new VehicleEntry();
        vehicle2.setId(2L);
        vehicle2.setLicensePlate("XYZ789");
        
        List<VehicleEntry> expectedVehicles = Arrays.asList(vehicle1, vehicle2);
        
        when(vehicleEntryRepository.findAll()).thenReturn(expectedVehicles);
        
        // Act
        List<VehicleEntry> actualVehicles = vehicleEntryService.getAllVehicles();
        
        // Assert
        assertEquals(expectedVehicles.size(), actualVehicles.size());
        assertEquals(expectedVehicles, actualVehicles);
        verify(vehicleEntryRepository, times(1)).findAll();
    }

    @Test
    public void testGetVehicleById_WithExistingId_ShouldReturnVehicle() {
        // Arrange
        Long id = 1L;
        VehicleEntry expectedVehicle = new VehicleEntry();
        expectedVehicle.setId(id);
        expectedVehicle.setLicensePlate("ABC123");
        
        when(vehicleEntryRepository.findById(id)).thenReturn(Optional.of(expectedVehicle));
        
        // Act
        VehicleEntry actualVehicle = vehicleEntryService.getVehicleById(id);
        
        // Assert
        assertEquals(expectedVehicle, actualVehicle);
        verify(vehicleEntryRepository, times(1)).findById(id);
    }

    @Test
    public void testGetVehicleById_WithNonExistingId_ShouldThrowException() {
        // Arrange
        Long id = 999L;
        when(vehicleEntryRepository.findById(id)).thenReturn(Optional.empty());
        
        // Act & Assert
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleEntryService.getVehicleById(id);
        });
        
        assertTrue(exception.getMessage().contains("Vehicle not found with ID: " + id));
        verify(vehicleEntryRepository, times(1)).findById(id);
    }

    @Test
    public void testRegisterVehicle_WithValidData_ShouldRegisterVehicle() {
        // Arrange
        VehicleRegisterDTO registerDTO = new VehicleRegisterDTO();
        registerDTO.setLicensePlate("ABC123");
        registerDTO.setOperationCode(1);
        registerDTO.setDescription("Test Vehicle");
        
        VehicleEntry vehicleEntry = new VehicleEntry();
        vehicleEntry.setLicensePlate("ABC123");
        vehicleEntry.setOperationCode(1);
        vehicleEntry.setDescription("Test Vehicle");
        vehicleEntry.setEntryDate(LocalDate.now());
        
        VehicleEntry savedVehicleEntry = new VehicleEntry();
        savedVehicleEntry.setId(1L);
        savedVehicleEntry.setLicensePlate("ABC123");
        savedVehicleEntry.setOperationCode(1);
        savedVehicleEntry.setDescription("Test Vehicle");
        savedVehicleEntry.setEntryDate(LocalDate.now());
        savedVehicleEntry.setSequenceNumber("0001");
        
        when(vehicleMapper.toEntity(registerDTO)).thenReturn(vehicleEntry);
        when(vehicleEntryRepository.findWithHighestSequenceNumber()).thenReturn(Optional.empty());
        when(vehicleEntryRepository.save(any(VehicleEntry.class))).thenReturn(savedVehicleEntry);
        
        // Act
        VehicleEntry result = vehicleEntryService.registerVehicle(registerDTO);
        
        // Assert
        assertNotNull(result);
        assertEquals("0001", result.getSequenceNumber());
        verify(vehicleMapper, times(1)).toEntity(registerDTO);
        verify(vehicleEntryRepository, times(1)).findWithHighestSequenceNumber();
        verify(vehicleEntryRepository, times(1)).save(any(VehicleEntry.class));
    }

    @Test
    public void testCheckoutVehicle_WithValidData_ShouldCheckoutVehicle() {
        // Arrange
        Long id = 1L;
        VehicleCheckoutDTO checkoutDTO = new VehicleCheckoutDTO();
        checkoutDTO.setCheckoutDate(LocalDate.now());
        checkoutDTO.setCheckoutNote("Vehicle checked out");
        
        VehicleEntry existingVehicle = new VehicleEntry();
        existingVehicle.setId(id);
        existingVehicle.setLicensePlate("ABC123");
        existingVehicle.setEntryDate(LocalDate.now().minusDays(1));
        
        VehicleEntry updatedVehicle = new VehicleEntry();
        updatedVehicle.setId(id);
        updatedVehicle.setLicensePlate("ABC123");
        updatedVehicle.setEntryDate(LocalDate.now().minusDays(1));
        updatedVehicle.setCheckoutDate(LocalDate.now());
        updatedVehicle.setNote("Checkout: Vehicle checked out");
        
        when(vehicleEntryRepository.findById(id)).thenReturn(Optional.of(existingVehicle));
        when(vehicleMapper.applyCheckout(existingVehicle, checkoutDTO)).thenReturn(updatedVehicle);
        when(vehicleEntryRepository.save(updatedVehicle)).thenReturn(updatedVehicle);
        
        // Act
        VehicleEntry result = vehicleEntryService.checkoutVehicle(id, checkoutDTO);
        
        // Assert
        assertNotNull(result);
        assertEquals(LocalDate.now(), result.getCheckoutDate());
        assertEquals("Checkout: Vehicle checked out", result.getNote());
        verify(vehicleEntryRepository, times(1)).findById(id);
        verify(vehicleMapper, times(1)).applyCheckout(existingVehicle, checkoutDTO);
        verify(vehicleEntryRepository, times(1)).save(updatedVehicle);
    }

    @Test
    public void testCheckoutVehicle_WithNonExistingId_ShouldThrowException() {
        // Arrange
        Long id = 999L;
        VehicleCheckoutDTO checkoutDTO = new VehicleCheckoutDTO();
        checkoutDTO.setCheckoutDate(LocalDate.now());
        
        when(vehicleEntryRepository.findById(id)).thenReturn(Optional.empty());
        
        // Act & Assert
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleEntryService.checkoutVehicle(id, checkoutDTO);
        });
        
        assertTrue(exception.getMessage().contains("Vehicle not found with ID: " + id));
        verify(vehicleEntryRepository, times(1)).findById(id);
        verify(vehicleMapper, never()).applyCheckout(any(), any());
        verify(vehicleEntryRepository, never()).save(any());
    }

    @Test
    public void testDeleteVehicle_WithExistingId_ShouldDeleteVehicle() {
        // Arrange
        Long id = 1L;
        when(vehicleEntryRepository.existsById(id)).thenReturn(true);
        
        // Act
        vehicleEntryService.deleteVehicle(id);
        
        // Assert
        verify(vehicleEntryRepository, times(1)).existsById(id);
        verify(vehicleEntryRepository, times(1)).deleteById(id);
    }

    @Test
    public void testDeleteVehicle_WithNonExistingId_ShouldThrowException() {
        // Arrange
        Long id = 999L;
        when(vehicleEntryRepository.existsById(id)).thenReturn(false);
        
        // Act & Assert
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleEntryService.deleteVehicle(id);
        });
        
        assertTrue(exception.getMessage().contains("Vehicle not found with ID: " + id));
        verify(vehicleEntryRepository, times(1)).existsById(id);
        verify(vehicleEntryRepository, never()).deleteById(any());
    }
}