package hamza.patient.net.registre_tva_hamza_benchekchou.repository;

import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for VehicleEntry entity
 * Provides CRUD operations and custom query methods
 */
@Repository
public interface VehicleEntryRepository extends JpaRepository<VehicleEntry, Long> {

    /**
     * Find all vehicles with pagination support
     * @param pageable pagination information
     * @return a page of vehicles
     */
    @Override
    Page<VehicleEntry> findAll(Pageable pageable);

    /**
     * Find a vehicle by its license plate
     * @param licensePlate the license plate to search for
     * @return an Optional containing the vehicle if found
     */
    Optional<VehicleEntry> findByLicensePlate(String licensePlate);
    
    /**
     * Find a vehicle by its chassis number
     * @param chassisNumber the chassis number to search for
     * @return an Optional containing the vehicle if found
     */
    Optional<VehicleEntry> findByChassisNumber(String chassisNumber);
    
    /**
     * Find all vehicles with a specific operation code
     * @param operationCode the operation code to search for
     * @return a list of vehicles with the specified operation code
     */
    List<VehicleEntry> findByOperationCode(Integer operationCode);
    
    /**
     * Find all vehicles with a specific operation code with pagination support
     * @param operationCode the operation code to search for
     * @param pageable pagination information
     * @return a page of vehicles with the specified operation code
     */
    Page<VehicleEntry> findByOperationCode(Integer operationCode, Pageable pageable);
    
    /**
     * Find all vehicles with a specific client VAT number
     * @param clientVatNumber the client VAT number to search for
     * @return a list of vehicles with the specified client VAT number
     */
    List<VehicleEntry> findByClientVatNumber(String clientVatNumber);
    
    /**
     * Find all vehicles with a specific client VAT number with pagination support
     * @param clientVatNumber the client VAT number to search for
     * @param pageable pagination information
     * @return a page of vehicles with the specified client VAT number
     */
    Page<VehicleEntry> findByClientVatNumber(String clientVatNumber, Pageable pageable);
    
    /**
     * Find all vehicles entered after a specific date
     * @param date the date to search from
     * @return a list of vehicles entered after the specified date
     */
    List<VehicleEntry> findByEntryDateAfter(LocalDate date);
    
    /**
     * Find all vehicles entered after a specific date with pagination support
     * @param date the date to search from
     * @param pageable pagination information
     * @return a page of vehicles entered after the specified date
     */
    Page<VehicleEntry> findByEntryDateAfter(LocalDate date, Pageable pageable);
    
    /**
     * Find all vehicles entered on a specific date
     * @param date the date to search for
     * @return a list of vehicles entered on the specified date
     */
    List<VehicleEntry> findByEntryDate(LocalDate date);
    
    /**
     * Find all vehicles entered on a specific date with pagination support
     * @param date the date to search for
     * @param pageable pagination information
     * @return a page of vehicles entered on the specified date
     */
    Page<VehicleEntry> findByEntryDate(LocalDate date, Pageable pageable);
    
    /**
     * Find the vehicle with the highest sequence number
     * @return an Optional containing the vehicle with the highest sequence number if found
     */
    @Query("SELECT v FROM VehicleEntry v WHERE v.sequenceNumber = (SELECT MAX(v2.sequenceNumber) FROM VehicleEntry v2)")
    Optional<VehicleEntry> findWithHighestSequenceNumber();
}