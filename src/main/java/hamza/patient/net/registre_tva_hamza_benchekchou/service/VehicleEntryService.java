package hamza.patient.net.registre_tva_hamza_benchekchou.service;

import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleCheckoutDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleRegisterDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import hamza.patient.net.registre_tva_hamza_benchekchou.exception.ResourceNotFoundException;
import hamza.patient.net.registre_tva_hamza_benchekchou.mapper.VehicleMapper;
import hamza.patient.net.registre_tva_hamza_benchekchou.repository.VehicleEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing vehicle entry operations
 */
@Service
public class VehicleEntryService {

    private final VehicleEntryRepository vehicleEntryRepository;
    private final VehicleMapper vehicleMapper;
    
    @Autowired
    public VehicleEntryService(VehicleEntryRepository vehicleEntryRepository, VehicleMapper vehicleMapper) {
        this.vehicleEntryRepository = vehicleEntryRepository;
        this.vehicleMapper = vehicleMapper;
    }

    /**
     * Get all vehicles in the registry
     * @return list of all vehicles
     */
    public List<VehicleEntry> getAllVehicles() {
        return vehicleEntryRepository.findAll();
    }
    
    /**
     * Get all vehicles in the registry with pagination
     * @param pageable pagination information
     * @return page of vehicles
     */
    public Page<VehicleEntry> getAllVehicles(Pageable pageable) {
        return vehicleEntryRepository.findAll(pageable);
    }

    /**
     * Get a vehicle by its ID
     * @param id the vehicle ID
     * @return the vehicle with the specified ID
     * @throws ResourceNotFoundException if no vehicle is found with the given ID
     */
    public VehicleEntry getVehicleById(Long id) {
        Optional<VehicleEntry> vehicle = vehicleEntryRepository.findById(id);
        if (!vehicle.isPresent()) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + id);
        }
        return vehicle.get();
    }

    /**
     * Get a vehicle by its license plate
     * @param licensePlate the license plate
     * @return the vehicle with the specified license plate
     * @throws ResourceNotFoundException if no vehicle is found with the given license plate
     */
    public VehicleEntry getVehicleByLicensePlate(String licensePlate) {
        Optional<VehicleEntry> vehicle = vehicleEntryRepository.findByLicensePlate(licensePlate);
        if (!vehicle.isPresent()) {
            throw new ResourceNotFoundException("Vehicle not found with license plate: " + licensePlate);
        }
        return vehicle.get();
    }

    /**
     * Get a vehicle by its chassis number
     * @param chassisNumber the chassis number
     * @return the vehicle with the specified chassis number
     * @throws ResourceNotFoundException if no vehicle is found with the given chassis number
     */
    public VehicleEntry getVehicleByChassisNumber(String chassisNumber) {
        Optional<VehicleEntry> vehicle = vehicleEntryRepository.findByChassisNumber(chassisNumber);
        if (!vehicle.isPresent()) {
            throw new ResourceNotFoundException("Vehicle not found with chassis number: " + chassisNumber);
        }
        return vehicle.get();
    }

    /**
     * Generate a sequence number for a new vehicle
     * Format: 0001 to 9999
     * @return the generated sequence number
     */
    private String generateSequenceNumber() {
        Optional<VehicleEntry> vehicleWithHighestSeq = vehicleEntryRepository.findWithHighestSequenceNumber();
        
        int nextSeq = 1; // Start with 1 if no vehicles exist
        
        if (vehicleWithHighestSeq.isPresent()) {
            String currentHighestSeq = vehicleWithHighestSeq.get().getSequenceNumber();
            if (currentHighestSeq != null && !currentHighestSeq.isEmpty()) {
                try {
                    nextSeq = Integer.parseInt(currentHighestSeq) + 1;
                    if (nextSeq > 9999) {
                        nextSeq = 1; // Reset to 1 if we reach 9999
                    }
                } catch (NumberFormatException e) {
                    nextSeq = 1; // Start with 1 if parsing fails
                }
            }
        }
        
        // Format to 4 digits with leading zeros
        return String.format("%04d", nextSeq);
    }

    /**
     * Register a new vehicle
     * @param registerDTO the DTO containing vehicle registration information
     * @return the registered vehicle
     * @throws IllegalArgumentException if the entry date is in the future
     */
    @Transactional
    public VehicleEntry registerVehicle(VehicleRegisterDTO registerDTO) {
        VehicleEntry vehicle = vehicleMapper.toEntity(registerDTO);
        
        // Generate sequence number for new vehicles
        vehicle.setSequenceNumber(generateSequenceNumber());
        
        return vehicleEntryRepository.save(vehicle);
    }

    /**
     * Checkout a vehicle
     * @param id the ID of the vehicle to checkout
     * @param checkoutDTO the DTO containing checkout information
     * @return the updated vehicle
     * @throws ResourceNotFoundException if no vehicle is found with the given ID
     */
    @Transactional
    public VehicleEntry checkoutVehicle(Long id, VehicleCheckoutDTO checkoutDTO) {
        VehicleEntry vehicle = getVehicleById(id);
        
        // Apply checkout information
        vehicle = vehicleMapper.applyCheckout(vehicle, checkoutDTO);
        
        return vehicleEntryRepository.save(vehicle);
    }

    /**
     * Delete a vehicle by its ID
     * @param id the ID of the vehicle to delete
     * @throws ResourceNotFoundException if no vehicle is found with the given ID
     */
    @Transactional
    public void deleteVehicle(Long id) {
        if (!vehicleEntryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + id);
        }
        vehicleEntryRepository.deleteById(id);
    }

    /**
     * Get all vehicles with a specific operation code
     * @param operationCode the operation code to search for
     * @return list of vehicles with the specified operation code
     */
    public List<VehicleEntry> getVehiclesByOperationCode(Integer operationCode) {
        return vehicleEntryRepository.findByOperationCode(operationCode);
    }
    
    /**
     * Get all vehicles with a specific operation code with pagination
     * @param operationCode the operation code to search for
     * @param pageable pagination information
     * @return page of vehicles with the specified operation code
     */
    public Page<VehicleEntry> getVehiclesByOperationCode(Integer operationCode, Pageable pageable) {
        return vehicleEntryRepository.findByOperationCode(operationCode, pageable);
    }

    /**
     * Get all vehicles with a specific client VAT number
     * @param clientVatNumber the client VAT number to search for
     * @return list of vehicles with the specified client VAT number
     */
    public List<VehicleEntry> getVehiclesByClientVatNumber(String clientVatNumber) {
        return vehicleEntryRepository.findByClientVatNumber(clientVatNumber);
    }
    
    /**
     * Get all vehicles with a specific client VAT number with pagination
     * @param clientVatNumber the client VAT number to search for
     * @param pageable pagination information
     * @return page of vehicles with the specified client VAT number
     */
    public Page<VehicleEntry> getVehiclesByClientVatNumber(String clientVatNumber, Pageable pageable) {
        return vehicleEntryRepository.findByClientVatNumber(clientVatNumber, pageable);
    }

    /**
     * Get all vehicles entered after a specific date
     * @param date the date to search from
     * @return list of vehicles entered after the specified date
     */
    public List<VehicleEntry> getVehiclesEnteredAfter(LocalDate date) {
        return vehicleEntryRepository.findByEntryDateAfter(date);
    }
    
    /**
     * Get all vehicles entered after a specific date with pagination
     * @param date the date to search from
     * @param pageable pagination information
     * @return page of vehicles entered after the specified date
     */
    public Page<VehicleEntry> getVehiclesEnteredAfter(LocalDate date, Pageable pageable) {
        return vehicleEntryRepository.findByEntryDateAfter(date, pageable);
    }

    /**
     * Get all vehicles entered on a specific date
     * @param date the date to search for
     * @return list of vehicles entered on the specified date
     */
    public List<VehicleEntry> getVehiclesEnteredOn(LocalDate date) {
        return vehicleEntryRepository.findByEntryDate(date);
    }
    
    /**
     * Get all vehicles entered on a specific date with pagination
     * @param date the date to search for
     * @param pageable pagination information
     * @return page of vehicles entered on the specified date
     */
    public Page<VehicleEntry> getVehiclesEnteredOn(LocalDate date, Pageable pageable) {
        return vehicleEntryRepository.findByEntryDate(date, pageable);
    }
}