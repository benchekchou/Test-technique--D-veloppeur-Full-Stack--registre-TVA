import { Component, OnInit } from '@angular/core';
import { VehicleService, Vehicle, VehicleRegisterDTO, VehicleCheckoutDTO } from '../../services/vehicle.service';
import { catchError } from 'rxjs/operators';
import { of } from 'rxjs';

// Interface for new vehicle data from the form
interface NewVehicleData {
  licensePlate: string;
  chassisNumber: string;
  entryDate: Date;
  processingCode: string;
  clientVatNumber?: string;
  description?: string;
  note?: string;
}

@Component({
  selector: 'app-vehicle-list',
  standalone: false,
  templateUrl: './vehicle-list.component.html',
  styleUrl: './vehicle-list.component.css'
})
export class VehicleListComponent implements OnInit {
  vehicles: Vehicle[] = [];
  selectedVehicle: Vehicle | null = null;
  showExitModal = false;
  showAddModal = false;
  loading = false;
  error = '';

  constructor(private vehicleService: VehicleService) { }

  ngOnInit(): void {
    this.loadVehicles();
  }

  // Load all vehicles from the backend
  loadVehicles(): void {
    this.loading = true;
    this.error = '';

    this.vehicleService.getAllVehicles()
      .pipe(
        catchError(error => {
          console.error('Error loading vehicles', error);
          this.error = 'Erreur lors du chargement des véhicules. Veuillez réessayer.';
          return of([]);
        })
      )
      .subscribe(vehicles => {
        this.vehicles = vehicles;
        this.loading = false;
      });
  }

  // Method to open the add vehicle modal
  openAddVehicleModal(): void {
    console.log('Opening add vehicle modal');
    this.showAddModal = true;
  }

  // Method to close the add vehicle modal
  closeAddModal(): void {
    this.showAddModal = false;
  }

  // Method to save a new vehicle
  saveNewVehicle(vehicleData: NewVehicleData): void {
    console.log('Saving new vehicle data:', vehicleData);

    // Convert NewVehicleData to VehicleRegisterDTO
    const registerDTO: VehicleRegisterDTO = {
      licensePlate: vehicleData.licensePlate,
      chassisNumber: vehicleData.chassisNumber,
      clientVatNumber: vehicleData.clientVatNumber || '',
      operationCode: parseInt(vehicleData.processingCode) || 0,
      description: vehicleData.description,
      note: vehicleData.note
    };

    this.vehicleService.registerVehicle(registerDTO)
      .pipe(
        catchError(error => {
          console.error('Error registering vehicle', error);
          alert('Erreur lors de l\'ajout du véhicule. Veuillez réessayer.');
          return of(null);
        })
      )
      .subscribe(response => {
        if (response) {
          // Show success message
          alert('Véhicule ajouté avec succès!');

          // Reload the vehicles list
          this.loadVehicles();

          // Close the modal
          this.closeAddModal();
        }
      });
  }

  // Method to edit a vehicle
  editVehicle(vehicle: Vehicle): void {
    console.log('Editing vehicle:', vehicle);
    // This would typically open a modal dialog to edit the vehicle
    // For now, we'll just show a message that this feature is not yet implemented
    alert(`La fonctionnalité d'édition du véhicule n'est pas encore implémentée.

Pour modifier un véhicule, vous pouvez utiliser l'API directement:
- GET /api/vehicles/${vehicle.id} pour obtenir les détails
- PUT /api/vehicles/${vehicle.id} pour mettre à jour`);
  }

  // Method to open the exit modal for a vehicle
  openExitModal(vehicle: Vehicle): void {
    console.log('Opening exit modal for vehicle:', vehicle);
    this.selectedVehicle = vehicle;
    this.showExitModal = true;
  }

  // Method to close the exit modal
  closeExitModal(): void {
    this.showExitModal = false;
    this.selectedVehicle = null;
  }

  // Method to save the vehicle exit data
  saveVehicleExit(exitData: any): void {
    console.log('Saving vehicle exit data:', exitData);

    if (this.selectedVehicle) {
      // Ensure required fields are present
      if (!exitData.checkoutDate) {
        alert('La date de sortie est requise.');
        return;
      }

      // Convert exit data to VehicleCheckoutDTO
      const checkoutDTO: VehicleCheckoutDTO = {
        checkoutDate: exitData.checkoutDate,
        checkoutNote: exitData.checkoutNote || ''
      };

      this.vehicleService.checkoutVehicle(this.selectedVehicle.id, checkoutDTO)
        .pipe(
          catchError(error => {
            console.error('Error checking out vehicle', error);
            alert('Erreur lors de l\'enregistrement de la sortie du véhicule. Veuillez réessayer.');
            return of(null);
          })
        )
        .subscribe(response => {
          if (response) {
            // Show success message
            alert(`Sortie du véhicule enregistrée avec succès!`);

            // Reload the vehicles list
            this.loadVehicles();

            // Close the modal
            this.closeExitModal();
          }
        });
    } else {
      // Close the modal if no vehicle is selected
      this.closeExitModal();
    }
  }
}
