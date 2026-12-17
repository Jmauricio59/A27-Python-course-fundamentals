import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import {
  AvailabilityReport,
  Category,
  Customer,
  Rental,
  RentalRequest,
  ReturnRequest,
  Vehicle,
  VehicleStatus,
} from './models';

/** Punto único de acceso a los servicios REST del backend. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // Clientes
  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${API_URL}/customers`);
  }
  createCustomer(c: Customer): Observable<Customer> {
    return this.http.post<Customer>(`${API_URL}/customers`, c);
  }
  updateCustomer(id: number, c: Customer): Observable<Customer> {
    return this.http.put<Customer>(`${API_URL}/customers/${id}`, c);
  }
  deleteCustomer(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/customers/${id}`);
  }

  // Vehículos y categorías
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${API_URL}/categories`);
  }
  getVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${API_URL}/vehicles`);
  }
  getAvailableVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${API_URL}/vehicles/available`);
  }
  createVehicle(v: Vehicle): Observable<Vehicle> {
    return this.http.post<Vehicle>(`${API_URL}/vehicles`, v);
  }
  updateVehicle(id: number, v: Vehicle): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${API_URL}/vehicles/${id}`, v);
  }
  changeVehicleStatus(id: number, status: VehicleStatus): Observable<Vehicle> {
    return this.http.patch<Vehicle>(`${API_URL}/vehicles/${id}/status`, { status });
  }
  deleteVehicle(id: number): Observable<void> {
    return this.http.delete<void>(`${API_URL}/vehicles/${id}`);
  }

  // Rentas
  getRentals(): Observable<Rental[]> {
    return this.http.get<Rental[]>(`${API_URL}/rentals`);
  }
  createRental(r: RentalRequest): Observable<Rental> {
    return this.http.post<Rental>(`${API_URL}/rentals`, r);
  }
  returnRental(id: number, r: ReturnRequest): Observable<Rental> {
    return this.http.put<Rental>(`${API_URL}/rentals/${id}/return`, r);
  }

  // Reportes
  reportRentals(from?: string, to?: string): Observable<Rental[]> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<Rental[]>(`${API_URL}/reports/rentals`, { params });
  }
  reportActiveRentals(): Observable<Rental[]> {
    return this.http.get<Rental[]>(`${API_URL}/reports/active-rentals`);
  }
  reportAvailability(): Observable<AvailabilityReport> {
    return this.http.get<AvailabilityReport>(`${API_URL}/reports/vehicle-availability`);
  }
}
