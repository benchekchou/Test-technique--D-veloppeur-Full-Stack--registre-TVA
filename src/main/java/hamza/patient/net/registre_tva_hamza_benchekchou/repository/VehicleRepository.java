package hamza.patient.net.registre_tva_hamza_benchekchou.repository;

import hamza.patient.net.registre_tva_hamza_benchekchou.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Vehicle entity
 * Provides CRUD operations and custom query methods
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    /**
     * Find a vehicle by its license plate
     * @param licensePlate the license plate to search for
     * @return an Optional containing the vehicle if found
     */
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    
    /**
     * Find a vehicle by its chassis number
     * @param chassisNumber the chassis number to search for
     * @return an Optional containing the vehicle if found
     */
    Optional<Vehicle> findByChassisNumber(String chassisNumber);
    
    /**
     * Find all vehicles with a specific operation code
     * @param operationCode the operation code to search for
     * @return a list of vehicles with the specified operation code
     */
    List<Vehicle> findByOperationCode(Integer operationCode);
    
    /**
     * Find all vehicles with a specific client VAT number
     * @param clientVatNumber the client VAT number to search for
     * @return a list of vehicles with the specified client VAT number
     */
    List<Vehicle> findByClientVatNumber(String clientVatNumber);
    
    /**
     * Find all vehicles entered after a specific date
     * @param date the date to search from
     * @return a list of vehicles entered after the specified date
     */
    List<Vehicle> findByEntryDateAfter(LocalDate date);
    
    /**
     * Find all vehicles entered on a specific date
     * @param date the date to search for
     * @return a list of vehicles entered on the specified date
     */
    List<Vehicle> findByEntryDate(LocalDate date);
    
    /**
     * Find the vehicle with the highest sequence number
     * @return an Optional containing the vehicle with the highest sequence number if found
     */
    @Query("SELECT v FROM Vehicle v WHERE v.sequenceNumber = (SELECT MAX(v2.sequenceNumber) FROM Vehicle v2)")
    Optional<Vehicle> findWithHighestSequenceNumber();
}