package hamza.patient.net.registre_tva_hamza_benchekchou.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleCheckoutDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleRegisterDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import hamza.patient.net.registre_tva_hamza_benchekchou.exception.ResourceNotFoundException;
import hamza.patient.net.registre_tva_hamza_benchekchou.service.VehicleEntryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VehicleController.class)
public class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VehicleEntryService vehicleEntryService;

    @Autowired
    private ObjectMapper objectMapper;

    private VehicleEntry testVehicle1;
    private VehicleEntry testVehicle2;
    private VehicleRegisterDTO registerDTO;
    private VehicleCheckoutDTO checkoutDTO;

    @BeforeEach
    public void setup() {
        // Setup test vehicles
        testVehicle1 = new VehicleEntry();
        testVehicle1.setId(1L);
        testVehicle1.setLicensePlate("ABC123");
        testVehicle1.setChassisNumber("CHASSIS123");
        testVehicle1.setOperationCode(1);
        testVehicle1.setEntryDate(LocalDate.now());
        testVehicle1.setSequenceNumber("0001");

        testVehicle2 = new VehicleEntry();
        testVehicle2.setId(2L);
        testVehicle2.setLicensePlate("XYZ789");
        testVehicle2.setChassisNumber("CHASSIS789");
        testVehicle2.setOperationCode(2);
        testVehicle2.setEntryDate(LocalDate.now());
        testVehicle2.setSequenceNumber("0002");

        // Setup register DTO
        registerDTO = new VehicleRegisterDTO();
        registerDTO.setLicensePlate("NEW123");
        registerDTO.setChassisNumber("NEWCHASSIS123");
        registerDTO.setOperationCode(3);
        registerDTO.setDescription("New test vehicle");

        // Setup checkout DTO
        checkoutDTO = new VehicleCheckoutDTO();
        checkoutDTO.setCheckoutDate(LocalDate.now());
        checkoutDTO.setCheckoutNote("Vehicle checked out");
    }

    @Test
    public void testGetAllVehicles_ShouldReturnAllVehicles() throws Exception {
        // Arrange
        List<VehicleEntry> vehicles = Arrays.asList(testVehicle1, testVehicle2);
        when(vehicleEntryService.getAllVehicles()).thenReturn(vehicles);

        // Act & Assert
        mockMvc.perform(get("/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].licensePlate", is("ABC123")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].licensePlate", is("XYZ789")));
    }

    @Test
    public void testGetVehicleById_WithExistingId_ShouldReturnVehicle() throws Exception {
        // Arrange
        when(vehicleEntryService.getVehicleById(1L)).thenReturn(testVehicle1);

        // Act & Assert
        mockMvc.perform(get("/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.licensePlate", is("ABC123")))
                .andExpect(jsonPath("$.chassisNumber", is("CHASSIS123")));
    }

    @Test
    public void testGetVehicleById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(vehicleEntryService.getVehicleById(999L)).thenThrow(new ResourceNotFoundException("Vehicle not found with ID: 999"));

        // Act & Assert
        mockMvc.perform(get("/vehicles/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRegisterVehicle_WithValidData_ShouldReturnCreatedVehicle() throws Exception {
        // Arrange
        VehicleEntry createdVehicle = new VehicleEntry();
        createdVehicle.setId(3L);
        createdVehicle.setLicensePlate(registerDTO.getLicensePlate());
        createdVehicle.setChassisNumber(registerDTO.getChassisNumber());
        createdVehicle.setOperationCode(registerDTO.getOperationCode());
        createdVehicle.setDescription(registerDTO.getDescription());
        createdVehicle.setEntryDate(LocalDate.now());
        createdVehicle.setSequenceNumber("0003");

        when(vehicleEntryService.registerVehicle(any(VehicleRegisterDTO.class))).thenReturn(createdVehicle);

        // Act & Assert
        mockMvc.perform(post("/vehicles/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.licensePlate", is("NEW123")))
                .andExpect(jsonPath("$.chassisNumber", is("NEWCHASSIS123")))
                .andExpect(jsonPath("$.sequenceNumber", is("0003")));
    }

    @Test
    public void testRegisterVehicle_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        VehicleRegisterDTO invalidDTO = new VehicleRegisterDTO();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/vehicles/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testCheckoutVehicle_WithValidData_ShouldReturnUpdatedVehicle() throws Exception {
        // Arrange
        VehicleEntry checkedOutVehicle = new VehicleEntry();
        checkedOutVehicle.setId(1L);
        checkedOutVehicle.setLicensePlate("ABC123");
        checkedOutVehicle.setChassisNumber("CHASSIS123");
        checkedOutVehicle.setOperationCode(1);
        checkedOutVehicle.setEntryDate(LocalDate.now().minusDays(1));
        checkedOutVehicle.setCheckoutDate(LocalDate.now());
        checkedOutVehicle.setNote("Checkout: Vehicle checked out");
        checkedOutVehicle.setSequenceNumber("0001");

        when(vehicleEntryService.checkoutVehicle(eq(1L), any(VehicleCheckoutDTO.class))).thenReturn(checkedOutVehicle);

        // Act & Assert
        mockMvc.perform(patch("/vehicles/1/checkout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(checkoutDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.checkoutDate", notNullValue()))
                .andExpect(jsonPath("$.note", is("Checkout: Vehicle checked out")));
    }

    @Test
    public void testCheckoutVehicle_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(vehicleEntryService.checkoutVehicle(eq(999L), any(VehicleCheckoutDTO.class)))
                .thenThrow(new ResourceNotFoundException("Vehicle not found with ID: 999"));

        // Act & Assert
        mockMvc.perform(patch("/vehicles/999/checkout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(checkoutDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteVehicle_WithExistingId_ShouldReturnNoContent() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/vehicles/1"))
                .andExpect(status().isNoContent());
    }
}