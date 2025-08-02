import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { VehicleService } from '../../services/vehicle.service';
import { catchError } from 'rxjs/operators';
import { of } from 'rxjs';

// Vehicle interface (should be in a shared models folder in a real app)
interface Vehicle {
  id: number;
  entryNumber: string;
  entryDate: Date;
  plateOrChassis: string;
  clientVatNumber: string;
  processingCode: string;
  description?: string;
  note?: string;
  sequenceNumber?: string;
  // Added for compatibility with service interface
  licensePlate?: string;
  chassisNumber?: string;
  operationCode?: number;
}

// New vehicle data interface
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
  selector: 'app-vehicle-add-modal',
  standalone: false,
  templateUrl: './vehicle-add-modal.component.html',
  styleUrl: './vehicle-add-modal.component.css'
})
export class VehicleAddModalComponent implements OnInit, OnChanges {
  @Input() visible = false;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<NewVehicleData>();

  addForm!: FormGroup;
  submitted = false;

  // List of available processing codes
  processingCodes: string[] = [];
  loading = false;
  error = '';

  constructor(
    private formBuilder: FormBuilder,
    private vehicleService: VehicleService
  ) { }

  ngOnInit(): void {
    this.initForm();
    this.loadProcessingCodes();
  }

  // Load processing codes from the backend
  loadProcessingCodes(): void {
    this.loading = true;
    this.error = '';

    this.vehicleService.getOperationCodes()
      .pipe(
        catchError(error => {
          console.error('Error loading processing codes', error);
          this.error = 'Erreur lors du chargement des codes opération. Utilisation des valeurs par défaut.';
          // Fallback to default values if API call fails
          return of({1: 'A1', 2: 'B2', 3: 'C3', 4: 'D4'});
        })
      )
      .subscribe(codes => {
        // Convert the map to an array of string values
        this.processingCodes = Object.values(codes);
        this.loading = false;

        // Update the form with the first processing code if available
        if (this.processingCodes.length > 0) {
          this.addForm.get('processingCode')?.setValue(this.processingCodes[0]);
        }
      });
  }

  ngOnChanges(changes: SimpleChanges): void {
    // Reset form when modal is opened
    if (changes['visible'] && changes['visible'].currentValue === true) {
      this.initForm();
      this.submitted = false;
    }
  }

  // Initialize the form with default values and validators
  initForm(): void {
    // Pre-fill the entry date with the current date
    const today = new Date().toISOString().split('T')[0];

    this.addForm = this.formBuilder.group({
      licensePlate: [''],
      chassisNumber: [''],
      entryDate: [today, Validators.required],
      processingCode: [this.processingCodes[0], Validators.required], // Set default to first code (A1)
      clientVatNumber: [''],
      description: [''],
      note: ['']
    });
  }

  // Check if at least one of plate or chassis is filled
  hasPlateOrChassis(): boolean {
    const licensePlate = this.addForm.get('licensePlate')?.value;
    const chassisNumber = this.addForm.get('chassisNumber')?.value;
    return !!licensePlate || !!chassisNumber;
  }

  // Getter for easy access to form fields
  get f() { return this.addForm.controls; }

  // Close the modal
  onClose(): void {
    this.close.emit();
  }

  // Save the form data
  onSave(): void {
    this.submitted = true;

    // Check if at least one of plate or chassis is filled
    if (!this.hasPlateOrChassis()) {
      return;
    }

    // Stop if form is invalid
    if (this.addForm.invalid) {
      return;
    }

    const vehicleData: NewVehicleData = {
      licensePlate: this.addForm.value.licensePlate,
      chassisNumber: this.addForm.value.chassisNumber,
      entryDate: new Date(this.addForm.value.entryDate),
      processingCode: this.addForm.value.processingCode,
      clientVatNumber: this.addForm.value.clientVatNumber,
      description: this.addForm.value.description,
      note: this.addForm.value.note
    };

    this.save.emit(vehicleData);
  }
}
