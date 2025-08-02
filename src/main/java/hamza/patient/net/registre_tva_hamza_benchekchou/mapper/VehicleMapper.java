package hamza.patient.net.registre_tva_hamza_benchekchou.mapper;

import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleCheckoutDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.dto.VehicleRegisterDTO;
import hamza.patient.net.registre_tva_hamza_benchekchou.entity.VehicleEntry;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Mapper class for converting between VehicleEntry entity and DTOs
 */
@Component
public class VehicleMapper {

    /**
     * Convert VehicleRegisterDTO to VehicleEntry entity
     * @param dto the DTO to convert
     * @return the converted VehicleEntry entity
     */
    public VehicleEntry toEntity(VehicleRegisterDTO dto) {
        if (dto == null) {
            return null;
        }

        VehicleEntry vehicleEntry = new VehicleEntry();
        vehicleEntry.setLicensePlate(dto.getLicensePlate());
        vehicleEntry.setChassisNumber(dto.getChassisNumber());
        vehicleEntry.setOperationCode(dto.getOperationCode());
        vehicleEntry.setClientVatNumber(dto.getClientVatNumber());
        vehicleEntry.setDescription(dto.getDescription());
        vehicleEntry.setNote(dto.getNote());
        vehicleEntry.setEntryDate(LocalDate.now()); // Set entry date to current date

        return vehicleEntry;
    }

    /**
     * Convert VehicleEntry entity to VehicleRegisterDTO
     * @param entity the entity to convert
     * @return the converted VehicleRegisterDTO
     */
    public VehicleRegisterDTO toRegisterDto(VehicleEntry entity) {
        if (entity == null) {
            return null;
        }

        VehicleRegisterDTO dto = new VehicleRegisterDTO();
        dto.setLicensePlate(entity.getLicensePlate());
        dto.setChassisNumber(entity.getChassisNumber());
        dto.setOperationCode(entity.getOperationCode());
        dto.setClientVatNumber(entity.getClientVatNumber());
        dto.setDescription(entity.getDescription());
        dto.setNote(entity.getNote());

        return dto;
    }

    /**
     * Apply checkout information to a VehicleEntry entity
     * @param entity the entity to update
     * @param dto the checkout DTO with information to apply
     * @return the updated VehicleEntry entity
     */
    public VehicleEntry applyCheckout(VehicleEntry entity, VehicleCheckoutDTO dto) {
        if (entity == null || dto == null) {
            return entity;
        }

        // Set checkout date to the provided date or current date if not provided
        LocalDate checkoutDate = dto.getCheckoutDate() != null ? dto.getCheckoutDate() : LocalDate.now();
        entity.setCheckoutDate(checkoutDate);
        
        // Append checkout note to existing note if provided
        if (dto.getCheckoutNote() != null && !dto.getCheckoutNote().isEmpty()) {
            String currentNote = entity.getNote();
            String checkoutNote = dto.getCheckoutNote();
            
            if (currentNote != null && !currentNote.isEmpty()) {
                entity.setNote(currentNote + " | Checkout: " + checkoutNote);
            } else {
                entity.setNote("Checkout: " + checkoutNote);
            }
        }

        return entity;
    }
}