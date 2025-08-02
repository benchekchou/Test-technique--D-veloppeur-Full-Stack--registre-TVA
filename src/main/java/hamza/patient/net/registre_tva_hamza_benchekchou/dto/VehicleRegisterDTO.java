package hamza.patient.net.registre_tva_hamza_benchekchou.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for registering a new vehicle
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRegisterDTO {

    @Size(max = 17, message = "License plate must not exceed 17 characters")
    private String licensePlate;

    @Size(max = 17, message = "Chassis number must not exceed 17 characters")
    private String chassisNumber;

    @NotNull(message = "Operation code is required")
    @Min(value = 1, message = "Operation code must be between 1 and 4")
    @Max(value = 4, message = "Operation code must be between 1 and 4")
    private Integer operationCode;

    @Size(max = 15, message = "VAT number must not exceed 15 characters")
    private String clientVatNumber;

    @Size(max = 50, message = "Description must not exceed 50 characters")
    private String description;

    @Size(max = 50, message = "Note must not exceed 50 characters")
    private String note;

    /**
     * Custom validation to ensure either license plate or chassis number is provided
     */
    @AssertTrue(message = "Either license plate or chassis number must be provided")
    private boolean isEitherLicensePlateOrChassisNumberProvided() {
        return (licensePlate != null && !licensePlate.trim().isEmpty()) || 
               (chassisNumber != null && !chassisNumber.trim().isEmpty());
    }
}