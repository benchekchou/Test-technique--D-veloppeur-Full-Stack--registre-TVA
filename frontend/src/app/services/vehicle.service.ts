 import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

// Define interfaces for the data structures
export interface Vehicle {
  id: number;
  entryNumber: string;
  entryDate: Date;
  licensePlate: string;
  chassisNumber: string;
  clientVatNumber: string;
  operationCode: number;
  exitDate?: Date;
  invoiceNumber?: string;
  exitReason?: string;
  description?: string;
  note?: string;
  sequenceNumber?: string;
  // Added for compatibility with component interfaces
  plateOrChassis: string;
  processingCode: string;
}

export interface VehicleRegisterDTO {
  licensePlate: string;
  chassisNumber: string;
  clientVatNumber: string;
  operationCode: number;
  description?: string;
  note?: string;
}

export interface VehicleCheckoutDTO {
  checkoutDate: Date;
  checkoutNote: string;
}

@Injectable({
  providedIn: 'root'
})
export class VehicleService {
  private apiUrl = `${environment.apiUrl}/vehicles`;

  constructor(private http: HttpClient) { }

  // Get all vehicles
  getAllVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(this.apiUrl);
  }

  // Get all vehicles with pagination
  getAllVehiclesPaged(page: number = 0, size: number = 10, sort: string = 'entryDate,desc'): Observable<any> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    return this.http.get<any>(`${this.apiUrl}/paged`, { params });
  }

  // Get vehicle by ID
  getVehicleById(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.apiUrl}/${id}`);
  }

  // Register a new vehicle
  registerVehicle(vehicle: VehicleRegisterDTO): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/register`, vehicle);
  }

  // Checkout a vehicle
  checkoutVehicle(id: number, checkoutData: VehicleCheckoutDTO): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/${id}/checkout`, checkoutData);
  }

  // Delete a vehicle
  deleteVehicle(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Get vehicle by license plate
  getVehicleByLicensePlate(licensePlate: string): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.apiUrl}/license-plate/${licensePlate}`);
  }

  // Get vehicle by chassis number
  getVehicleByChassisNumber(chassisNumber: string): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.apiUrl}/chassis/${chassisNumber}`);
  }

  // Get vehicles by operation code
  getVehiclesByOperationCode(operationCode: number): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.apiUrl}/operation-code/${operationCode}`);
  }

  // Get vehicles by operation code with pagination
  getVehiclesByOperationCodePaged(operationCode: number, page: number = 0, size: number = 10, sort: string = 'entryDate,desc'): Observable<any> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    return this.http.get<any>(`${this.apiUrl}/operation-code/${operationCode}/paged`, { params });
  }

  // Get vehicles by client VAT number
  getVehiclesByClientVatNumber(clientVatNumber: string): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.apiUrl}/vat-number/${clientVatNumber}`);
  }

  // Get vehicles by client VAT number with pagination
  getVehiclesByClientVatNumberPaged(clientVatNumber: string, page: number = 0, size: number = 10, sort: string = 'entryDate,desc'): Observable<any> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    return this.http.get<any>(`${this.apiUrl}/vat-number/${clientVatNumber}/paged`, { params });
  }

  // Get vehicles entered after a specific date
  getVehiclesEnteredAfter(date: Date): Observable<Vehicle[]> {
    const formattedDate = this.formatDate(date);
    return this.http.get<Vehicle[]>(`${this.apiUrl}/entered-after?date=${formattedDate}`);
  }

  // Get vehicles entered after a specific date with pagination
  getVehiclesEnteredAfterPaged(date: Date, page: number = 0, size: number = 10, sort: string = 'entryDate,desc'): Observable<any> {
    const formattedDate = this.formatDate(date);
    const params = new HttpParams()
      .set('date', formattedDate)
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    return this.http.get<any>(`${this.apiUrl}/entered-after/paged`, { params });
  }

  // Get vehicles entered on a specific date
  getVehiclesEnteredOn(date: Date): Observable<Vehicle[]> {
    const formattedDate = this.formatDate(date);
    return this.http.get<Vehicle[]>(`${this.apiUrl}/entered-on?date=${formattedDate}`);
  }

  // Get vehicles entered on a specific date with pagination
  getVehiclesEnteredOnPaged(date: Date, page: number = 0, size: number = 10, sort: string = 'entryDate,desc'): Observable<any> {
    const formattedDate = this.formatDate(date);
    const params = new HttpParams()
      .set('date', formattedDate)
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort);

    return this.http.get<any>(`${this.apiUrl}/entered-on/paged`, { params });
  }

  // Get all available operation codes
  getOperationCodes(): Observable<{[key: number]: string}> {
    return this.http.get<{[key: number]: string}>(`${this.apiUrl}/operation-codes`);
  }

  // Helper method to format date as yyyy-MM-dd
  private formatDate(date: Date): string {
    const d = new Date(date);
    let month = '' + (d.getMonth() + 1);
    let day = '' + d.getDate();
    const year = d.getFullYear();

    if (month.length < 2) month = '0' + month;
    if (day.length < 2) day = '0' + day;

    return [year, month, day].join('-');
  }
}
