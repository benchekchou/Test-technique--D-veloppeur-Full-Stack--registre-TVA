package hamza.patient.net.registre_tva_hamza_benchekchou.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Data Transfer Object for checking out a vehicle
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleCheckoutDTO {

    /**
     * Optional checkout date, defaults to current date if not provided
     */
    private LocalDate checkoutDate;
    
    /**
     * Optional note to add during checkout
     */
    @Size(max = 50, message = "Checkout note must not exceed 50 characters")
    private String checkoutNote;
}