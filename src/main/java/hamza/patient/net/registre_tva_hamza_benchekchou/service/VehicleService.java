package hamza.patient.net.registre_tva_hamza_benchekchou.service;

import hamza.patient.net.registre_tva_hamza_benchekchou.exception.ResourceNotFoundException;
import hamza.patient.net.registre_tva_hamza_benchekchou.model.Vehicle;
import hamza.patient.net.registre_tva_hamza_benchekchou.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing vehicle operations
 */
@Service
public class VehicleService {

    private VehicleRepository vehicleRepository;
    
    @Autowired
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Get all vehicles in the registry
     * @return list of all vehicles
     */
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    /**
     * Get a vehicle by its ID
     * @param id the vehicle ID
     * @return the vehicle with the specified ID
     * @throws ResourceNotFoundException if no vehicle is found with the given ID
     */
    public Vehicle getVehicleById(Long id) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(id);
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
    public Vehicle getVehicleByLicensePlate(String licensePlate) {
        Optional<Vehicle> vehicle = vehicleRepository.findByLicensePlate(licensePlate);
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
    public Vehicle getVehicleByChassisNumber(String chassisNumber) {
        Optional<Vehicle> vehicle = vehicleRepository.findByChassisNumber(chassisNumber);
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
        Optional<Vehicle> vehicleWithHighestSeq = vehicleRepository.findWithHighestSequenceNumber();
        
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
     * Validate and save a new vehicle or update an existing one
     * @param vehicle the vehicle to save
     * @return the saved vehicle
     * @throws IllegalArgumentException if the entry date is in the future
     */
    @Transactional
    public Vehicle saveVehicle(Vehicle vehicle) {
        // Validate entry date is not in the future
        if (vehicle.getEntryDate() != null && vehicle.getEntryDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Entry date cannot be in the future");
        }
        
        // Set default entry date to today if not provided
        if (vehicle.getEntryDate() == null) {
            vehicle.setEntryDate(LocalDate.now());
        }
        
        // Generate sequence number for new vehicles
        if (vehicle.getId() == null && (vehicle.getSequenceNumber() == null || vehicle.getSequenceNumber().isEmpty())) {
            vehicle.setSequenceNumber(generateSequenceNumber());
        }
        
        return vehicleRepository.save(vehicle);
    }

    /**
     * Delete a vehicle by its ID
     * @param id the ID of the vehicle to delete
     * @throws ResourceNotFoundException if no vehicle is found with the given ID
     */
    @Transactional
    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + id);
        }
        vehicleRepository.deleteById(id);
    }

    /**
     * Get all vehicles with a specific operation code
     * @param operationCode the operation code to search for
     * @return list of vehicles with the specified operation code
     */
    public List<Vehicle> getVehiclesByOperationCode(Integer operationCode) {
        return vehicleRepository.findByOperationCode(operationCode);
    }

    /**
     * Get all vehicles with a specific client VAT number
     * @param clientVatNumber the client VAT number to search for
     * @return list of vehicles with the specified client VAT number
     */
    public List<Vehicle> getVehiclesByClientVatNumber(String clientVatNumber) {
        return vehicleRepository.findByClientVatNumber(clientVatNumber);
    }

    /**
     * Get all vehicles entered after a specific date
     * @param date the date to search from
     * @return list of vehicles entered after the specified date
     */
    public List<Vehicle> getVehiclesEnteredAfter(LocalDate date) {
        return vehicleRepository.findByEntryDateAfter(date);
    }

    /**
     * Get all vehicles entered on a specific date
     * @param date the date to search for
     * @return list of vehicles entered on the specified date
     */
    public List<Vehicle> getVehiclesEnteredOn(LocalDate date) {
        return vehicleRepository.findByEntryDate(date);
    }
}