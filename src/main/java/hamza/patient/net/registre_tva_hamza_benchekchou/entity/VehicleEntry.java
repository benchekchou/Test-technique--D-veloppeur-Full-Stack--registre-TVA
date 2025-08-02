package hamza.patient.net.registre_tva_hamza_benchekchou.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Entity representing a vehicle entry in the registry
 */
@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 17, message = "License plate must not exceed 17 characters")
    @Column(name = "license_plate")
    private String licensePlate;

    @Size(max = 17, message = "Chassis number must not exceed 17 characters")
    @Column(name = "chassis_number")
    private String chassisNumber;

    @NotNull(message = "Entry date is required")
    @Column(name = "entry_date")
    private LocalDate entryDate;

    @Column(name = "checkout_date")
    private LocalDate checkoutDate;

    @NotNull(message = "Operation code is required")
    @Min(value = 1, message = "Operation code must be between 1 and 4")
    @Max(value = 4, message = "Operation code must be between 1 and 4")
    @Column(name = "operation_code")
    private Integer operationCode;

    @Size(max = 15, message = "VAT number must not exceed 15 characters")
    @Column(name = "client_vat_number")
    private String clientVatNumber;

    @Size(max = 50, message = "Description must not exceed 50 characters")
    @Column(length = 50)
    private String description;

    @Size(max = 50, message = "Note must not exceed 50 characters")
    @Column(length = 50)
    private String note;

    @Column(name = "sequence_number", unique = true)
    private String sequenceNumber;

    /**
     * Custom validation to ensure either license plate or chassis number is provided
     */
    @AssertTrue(message = "Either license plate or chassis number must be provided")
    private boolean isEitherLicensePlateOrChassisNumberProvided() {
        return (licensePlate != null && !licensePlate.trim().isEmpty()) || 
               (chassisNumber != null && !chassisNumber.trim().isEmpty());
    }
}