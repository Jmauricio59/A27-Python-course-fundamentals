export type VehicleStatus = 'AVAILABLE' | 'RENTED' | 'MAINTENANCE' | 'FAULTY';
export type RentalStatus = 'ACTIVE' | 'FINISHED';

export const VEHICLE_STATUS_LABEL: Record<VehicleStatus, string> = {
  AVAILABLE: 'Disponible',
  RENTED: 'Rentado',
  MAINTENANCE: 'En mantenimiento',
  FAULTY: 'Con fallas mecánicas',
};

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  employeeName: string;
}

export interface Customer {
  id?: number;
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
}

export interface Category {
  id: number;
  name: string;
  description: string;
  dailyRate: number;
}

export interface Vehicle {
  id?: number;
  plate: string;
  brand: string;
  model: string;
  year: number;
  color?: string;
  categoryId: number;
  categoryName?: string;
  dailyRate?: number;
  status: VehicleStatus;
}

export interface Rental {
  id: number;
  customerId: number;
  customerName: string;
  vehicleId: number;
  vehiclePlate: string;
  vehicleDescription: string;
  employeeName: string;
  startDate: string;
  expectedEndDate: string;
  actualReturnDate: string | null;
  dailyRate: number;
  totalAmount: number | null;
  status: RentalStatus;
  vehicleStatusAtStart: VehicleStatus;
  vehicleStatusAtReturn: VehicleStatus | null;
  notes: string | null;
}

export interface RentalRequest {
  customerId: number;
  vehicleId: number;
  startDate: string;
  expectedEndDate: string;
  notes?: string;
}

export interface ReturnRequest {
  returnDate: string | null;
  vehicleStatus: VehicleStatus;
  notes?: string;
}

export interface AvailabilityReport {
  available: number;
  rented: number;
  maintenance: number;
  faulty: number;
  vehicles: Vehicle[];
}

/** Hoy en formato yyyy-MM-dd (hora local). */
export function today(): string {
  return new Date().toLocaleDateString('en-CA');
}
