package hamza.patient.net.registre_tva_hamza_benchekchou.controller;

import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleCheckoutDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleRegisterDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import hamza.patient.net.registre_tva_hamza_benchekchou.exception.ResourceNotFoundException;
import hamza.patient.net.registre_tva_hamza_benchekchou.service.VehicleEntryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing vehicle entries
 * Provides endpoints for CRUD operations and custom queries
 */
@RestController
@RequestMapping("/vehicles")
@CrossOrigin(origins = "*") // Allow requests from any frontend
public class VehicleController {

    private final VehicleEntryService vehicleEntryService;
    
    // Map of operation codes (integer to string)
    private static final Map<Integer, String> OPERATION_CODES = new HashMap<>();
    
    static {
        OPERATION_CODES.put(1, "A1");
        OPERATION_CODES.put(2, "B2");
        OPERATION_CODES.put(3, "C3");
        OPERATION_CODES.put(4, "D4");
    }

    @Autowired
    public VehicleController(VehicleEntryService vehicleEntryService) {
        this.vehicleEntryService = vehicleEntryService;
    }

    /**
     * Get all vehicles
     * @return list of all vehicles
     */
    @GetMapping
    public List<VehicleEntry> getAllVehicles() {
        return vehicleEntryService.getAllVehicles();
    }
    
    /**
     * Get all vehicles with pagination
     * @param pageable pagination information (page, size, sort)
     * @return page of vehicles
     * 
     * Example: GET /vehicles/paged?page=0&size=10&sort=entryDate,desc
     */
    @GetMapping("/paged")
    public Page<VehicleEntry> getAllVehiclesPaged(@PageableDefault(size = 10, sort = "entryDate") Pageable pageable) {
        return vehicleEntryService.getAllVehicles(pageable);
    }

    /**
     * Get a vehicle by ID
     * @param id the vehicle ID
     * @return the vehicle if found, or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<VehicleEntry> getVehicleById(@PathVariable Long id) {
        try {
            VehicleEntry vehicle = vehicleEntryService.getVehicleById(id);
            return new ResponseEntity<>(vehicle, HttpStatus.OK);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Register a new vehicle
     * @param registerDTO the vehicle registration data
     * @return the created vehicle with 201 Created status
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Object> registerVehicle(@Valid @RequestBody VehicleRegisterDTO registerDTO) {
        try {
            VehicleEntry createdVehicle = vehicleEntryService.registerVehicle(registerDTO);
            return new ResponseEntity<>(createdVehicle, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Checkout a vehicle
     * @param id the ID of the vehicle to checkout
     * @param checkoutDTO the checkout data
     * @return the updated vehicle, or 404 Not Found
     */
    @PatchMapping("/{id}/checkout")
    public ResponseEntity<Object> checkoutVehicle(@PathVariable Long id, @Valid @RequestBody VehicleCheckoutDTO checkoutDTO) {
        try {
            VehicleEntry updatedVehicle = vehicleEntryService.checkoutVehicle(id, checkoutDTO);
            return new ResponseEntity<>(updatedVehicle, HttpStatus.OK);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Delete a vehicle
     * @param id the ID of the vehicle to delete
     * @return 204 No Content on success, or 404 Not Found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        try {
            vehicleEntryService.deleteVehicle(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find a vehicle by license plate
     * @param licensePlate the license plate to search for
     * @return the vehicle if found, or 404 Not Found
     */
    @GetMapping("/license-plate/{licensePlate}")
    public ResponseEntity<VehicleEntry> getVehicleByLicensePlate(@PathVariable String licensePlate) {
        try {
            VehicleEntry vehicle = vehicleEntryService.getVehicleByLicensePlate(licensePlate);
            return new ResponseEntity<>(vehicle, HttpStatus.OK);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find a vehicle by chassis number
     * @param chassisNumber the chassis number to search for
     * @return the vehicle if found, or 404 Not Found
     */
    @GetMapping("/chassis-number/{chassisNumber}")
    public ResponseEntity<VehicleEntry> getVehicleByChassisNumber(@PathVariable String chassisNumber) {
        try {
            VehicleEntry vehicle = vehicleEntryService.getVehicleByChassisNumber(chassisNumber);
            return new ResponseEntity<>(vehicle, HttpStatus.OK);
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find vehicles by operation code
     * @param operationCode the operation code to search for
     * @return list of vehicles with the specified operation code
     */
    @GetMapping("/operation-code/{operationCode}")
    public List<VehicleEntry> getVehiclesByOperationCode(@PathVariable Integer operationCode) {
        return vehicleEntryService.getVehiclesByOperationCode(operationCode);
    }
    
    /**
     * Find vehicles by operation code with pagination
     * @param operationCode the operation code to search for
     * @param pageable pagination information (page, size, sort)
     * @return page of vehicles with the specified operation code
     * 
     * Example: GET /vehicles/operation-code/{operationCode}/paged?page=0&size=10&sort=entryDate,desc
     */
    @GetMapping("/operation-code/{operationCode}/paged")
    public Page<VehicleEntry> getVehiclesByOperationCodePaged(
            @PathVariable Integer operationCode,
            @PageableDefault(size = 10, sort = "entryDate") Pageable pageable) {
        return vehicleEntryService.getVehiclesByOperationCode(operationCode, pageable);
    }

    /**
     * Find vehicles by client VAT number
     * @param clientVatNumber the client VAT number to search for
     * @return list of vehicles with the specified client VAT number
     */
    @GetMapping("/vat-number/{clientVatNumber}")
    public List<VehicleEntry> getVehiclesByClientVatNumber(@PathVariable String clientVatNumber) {
        return vehicleEntryService.getVehiclesByClientVatNumber(clientVatNumber);
    }
    
    /**
     * Find vehicles by client VAT number with pagination
     * @param clientVatNumber the client VAT number to search for
     * @param pageable pagination information (page, size, sort)
     * @return page of vehicles with the specified client VAT number
     * 
     * Example: GET /vehicles/vat-number/{clientVatNumber}/paged?page=0&size=10&sort=entryDate,desc
     */
    @GetMapping("/vat-number/{clientVatNumber}/paged")
    public Page<VehicleEntry> getVehiclesByClientVatNumberPaged(
            @PathVariable String clientVatNumber,
            @PageableDefault(size = 10, sort = "entryDate") Pageable pageable) {
        return vehicleEntryService.getVehiclesByClientVatNumber(clientVatNumber, pageable);
    }

    /**
     * Find vehicles entered after a specific date
     * @param date the date to search from (format: yyyy-MM-dd)
     * @return list of vehicles entered after the specified date
     */
    @GetMapping("/entered-after")
    public List<VehicleEntry> getVehiclesEnteredAfter(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return vehicleEntryService.getVehiclesEnteredAfter(date);
    }
    
    /**
     * Find vehicles entered after a specific date with pagination
     * @param date the date to search from (format: yyyy-MM-dd)
     * @param pageable pagination information (page, size, sort)
     * @return page of vehicles entered after the specified date
     * 
     * Example: GET /vehicles/entered-after/paged?date=2023-01-01&page=0&size=10&sort=entryDate,desc
     */
    @GetMapping("/entered-after/paged")
    public Page<VehicleEntry> getVehiclesEnteredAfterPaged(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @PageableDefault(size = 10, sort = "entryDate") Pageable pageable) {
        return vehicleEntryService.getVehiclesEnteredAfter(date, pageable);
    }

    /**
     * Find vehicles entered on a specific date
     * @param date the date to search for (format: yyyy-MM-dd)
     * @return list of vehicles entered on the specified date
     */
    @GetMapping("/entered-on")
    public List<VehicleEntry> getVehiclesEnteredOn(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return vehicleEntryService.getVehiclesEnteredOn(date);
    }
    
    /**
     * Find vehicles entered on a specific date with pagination
     * @param date the date to search for (format: yyyy-MM-dd)
     * @param pageable pagination information (page, size, sort)
     * @return page of vehicles entered on the specified date
     * 
     * Example: GET /vehicles/entered-on/paged?date=2023-01-01&page=0&size=10&sort=entryDate,desc
     */
    @GetMapping("/entered-on/paged")
    public Page<VehicleEntry> getVehiclesEnteredOnPaged(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @PageableDefault(size = 10, sort = "entryDate") Pageable pageable) {
        return vehicleEntryService.getVehiclesEnteredOn(date, pageable);
    }
    
    /**
     * Get all available operation codes
     * @return map of operation codes (integer to string)
     */
    @GetMapping("/operation-codes")
    public Map<Integer, String> getOperationCodes() {
        return OPERATION_CODES;
    }
}