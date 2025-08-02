import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

// Vehicle interface (should be in a shared models folder in a real app)
interface Vehicle {
  id: number;
  entryNumber: string;
  entryDate: Date;
  plateOrChassis: string;
  clientVatNumber: string;
  processingCode: string;
  exitDate?: Date;
  invoiceNumber?: string;
  exitReason?: string;
  sequenceNumber?: string;
  // Added for compatibility with service interface
  licensePlate?: string;
  chassisNumber?: string;
  operationCode?: number;
}

// Vehicle exit data interface
interface VehicleExitData {
  checkoutDate: Date;
  checkoutNote: string;
}

@Component({
  selector: 'app-vehicle-exit-modal',
  standalone: false,
  templateUrl: './vehicle-exit-modal.component.html',
  styleUrl: './vehicle-exit-modal.component.css'
})
export class VehicleExitModalComponent implements OnInit, OnChanges {
  @Input() vehicle: Vehicle | null = null;
  @Input() visible = false;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<VehicleExitData>();

  exitForm!: FormGroup;
  submitted = false;

  constructor(private formBuilder: FormBuilder) { }

  ngOnInit(): void {
    this.initForm();
  }

  ngOnChanges(changes: SimpleChanges): void {
    // Reset form when modal is opened with a new vehicle
    if (changes['visible'] && changes['visible'].currentValue === true) {
      this.initForm();
      this.submitted = false;
    }
  }

  // Initialize the form with vehicle data if available, otherwise use default values
  initForm(): void {
    // Display vehicle information in the form title if available
    const today = new Date().toISOString().split('T')[0];

    // Format vehicle's checkoutDate if available, otherwise use today's date
    let checkoutDateValue = today;
    if (this.vehicle?.exitDate) {
      checkoutDateValue = this.vehicle.exitDate.toISOString().split('T')[0];
    }

    this.exitForm = this.formBuilder.group({
      checkoutDate: [checkoutDateValue, Validators.required],
      checkoutNote: [this.vehicle?.exitReason || '']
    });
  }

  // Getter for easy access to form fields
  get f() { return this.exitForm.controls; }

  // Close the modal
  onClose(): void {
    this.close.emit();
  }

  // Save the form data
  onSave(): void {
    this.submitted = true;

    // Stop if form is invalid
    if (this.exitForm.invalid) {
      return;
    }

    const exitData: VehicleExitData = {
      checkoutDate: new Date(this.exitForm.value.checkoutDate),
      checkoutNote: this.exitForm.value.checkoutNote || ''
    };

    this.save.emit(exitData);
  }
}
