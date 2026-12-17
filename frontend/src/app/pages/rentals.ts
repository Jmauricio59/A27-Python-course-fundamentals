import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Customer, Rental, RentalRequest, VEHICLE_STATUS_LABEL, Vehicle, VehicleStatus, today } from '../core/models';
import { errorMessage } from '../core/error.util';

@Component({
  selector: 'app-rentals',
  imports: [FormsModule],
  template: `
    <h2>Rentas y devoluciones</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (success) { <div class="alert ok">{{ success }}</div> }

    <div class="card">
      <h3>Nueva renta</h3>
      <form (ngSubmit)="createRental()" class="grid">
        <label>Cliente
          <select name="customerId" [(ngModel)]="form.customerId" required>
            @for (c of customers; track c.id) { <option [ngValue]="c.id">{{ c.fullName }}</option> }
          </select>
        </label>
        <label>Vehículo disponible
          <select name="vehicleId" [(ngModel)]="form.vehicleId" required>
            @for (v of availableVehicles; track v.id) {
              <option [ngValue]="v.id">{{ v.plate }} - {{ v.brand }} {{ v.model }}</option>
            }
          </select>
        </label>
        <label>Fecha de inicio <input name="startDate" type="date" [(ngModel)]="form.startDate" required /></label>
        <label>Fecha final prevista
          <input name="expectedEndDate" type="date" [(ngModel)]="form.expectedEndDate" required />
        </label>
        <label class="wide">Notas <input name="notes" [(ngModel)]="form.notes" /></label>

        @if (selectedVehicle) {
          <div class="info wide">
            Estado actual del vehículo:
            <span class="badge {{ selectedVehicle.status }}">{{ label[selectedVehicle.status] }}</span>
            · {{ selectedVehicle.categoryName }} · Tarifa: \${{ selectedVehicle.dailyRate }}/día
            @if (estimatedTotal !== null) { · <b>Total estimado: \${{ estimatedTotal }}</b> }
          </div>
        }
        <div class="actions"><button class="btn" type="submit">Registrar renta</button></div>
      </form>
      @if (availableVehicles.length === 0) {
        <p class="empty">No hay vehículos disponibles por el momento.</p>
      }
    </div>

    @if (returning) {
      <div class="card highlight">
        <h3>Registrar devolución · {{ returning.vehiclePlate }} ({{ returning.vehicleDescription }})</h3>
        <p>Cliente: {{ returning.customerName }} · Inicio: {{ returning.startDate }} · Tarifa: \${{ returning.dailyRate }}/día</p>
        <form (ngSubmit)="confirmReturn()" class="grid">
          <label>Fecha de devolución <input name="returnDate" type="date" [(ngModel)]="returnForm.returnDate" /></label>
          <label>Estado del vehículo al devolver
            <select name="vehicleStatus" [(ngModel)]="returnForm.vehicleStatus">
              <option value="AVAILABLE">Disponible (sin problemas)</option>
              <option value="MAINTENANCE">Enviar a mantenimiento</option>
              <option value="FAULTY">Con fallas mecánicas</option>
            </select>
          </label>
          <label class="wide">Notas <input name="returnNotes" [(ngModel)]="returnForm.notes" /></label>
          <div class="actions">
            <button class="btn" type="submit">Confirmar devolución</button>
            <button class="btn secondary" type="button" (click)="returning = null">Cancelar</button>
          </div>
        </form>
      </div>
    }

    <div class="toolbar">
      <label><input type="checkbox" [(ngModel)]="onlyActive" /> Mostrar solo rentas activas</label>
    </div>
    <table>
      <thead>
        <tr><th>#</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Fin previsto</th><th>Devuelto</th>
            <th>Total</th><th>Estado</th><th></th></tr>
      </thead>
      <tbody>
        @for (r of visibleRentals; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.customerName }}</td><td>{{ r.vehiclePlate }} · {{ r.vehicleDescription }}</td>
            <td>{{ r.startDate }}</td><td>{{ r.expectedEndDate }}</td><td>{{ r.actualReturnDate ?? '—' }}</td>
            <td>{{ r.totalAmount !== null ? '$' + r.totalAmount : '—' }}</td>
            <td><span class="badge {{ r.status }}">{{ r.status === 'ACTIVE' ? 'Activa' : 'Finalizada' }}</span></td>
            <td>@if (r.status === 'ACTIVE') { <button class="btn small" (click)="startReturn(r)">Devolver</button> }</td>
          </tr>
        } @empty {
          <tr><td colspan="9" class="empty">Sin rentas</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class RentalsComponent implements OnInit {
  private api = inject(ApiService);

  label = VEHICLE_STATUS_LABEL;
  customers: Customer[] = [];
  availableVehicles: Vehicle[] = [];
  rentals: Rental[] = [];
  onlyActive = false;

  form: Partial<RentalRequest> = { startDate: today(), expectedEndDate: today(), notes: '' };
  returning: Rental | null = null;
  returnForm: { returnDate: string; vehicleStatus: VehicleStatus; notes: string } = {
    returnDate: today(),
    vehicleStatus: 'AVAILABLE',
    notes: '',
  };

  error = '';
  success = '';

  ngOnInit(): void {
    this.api.getCustomers().subscribe({ next: (l) => (this.customers = l), error: (e) => (this.error = errorMessage(e)) });
    this.loadAll();
  }

  get visibleRentals(): Rental[] {
    return this.onlyActive ? this.rentals.filter((r) => r.status === 'ACTIVE') : this.rentals;
  }

  /** Vehículo elegido: se muestra su estado actual antes de iniciar la renta. */
  get selectedVehicle(): Vehicle | undefined {
    return this.availableVehicles.find((v) => v.id === this.form.vehicleId);
  }

  get estimatedTotal(): number | null {
    const v = this.selectedVehicle;
    if (!v || !v.dailyRate || !this.form.startDate || !this.form.expectedEndDate) return null;
    const ms = new Date(this.form.expectedEndDate).getTime() - new Date(this.form.startDate).getTime();
    if (isNaN(ms) || ms < 0) return null;
    return Math.max(1, Math.round(ms / 86_400_000)) * v.dailyRate;
  }

  loadAll(): void {
    this.api.getRentals().subscribe({ next: (l) => (this.rentals = l), error: (e) => (this.error = errorMessage(e)) });
    this.api.getAvailableVehicles().subscribe({
      next: (l) => (this.availableVehicles = l),
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  createRental(): void {
    this.error = '';
    this.success = '';
    this.api.createRental(this.form as RentalRequest).subscribe({
      next: (r) => {
        this.success = `Renta #${r.id} registrada para ${r.customerName}`;
        this.form = { startDate: today(), expectedEndDate: today(), notes: '' };
        this.loadAll();
      },
      error: (e) => {
        this.error = errorMessage(e);
        this.loadAll();
      },
    });
  }

  startReturn(r: Rental): void {
    this.returning = r;
    this.returnForm = { returnDate: today(), vehicleStatus: 'AVAILABLE', notes: '' };
    this.error = '';
    this.success = '';
  }

  confirmReturn(): void {
    if (!this.returning) return;
    this.api
      .returnRental(this.returning.id, {
        returnDate: this.returnForm.returnDate || null,
        vehicleStatus: this.returnForm.vehicleStatus,
        notes: this.returnForm.notes,
      })
      .subscribe({
        next: (r) => {
          this.success = `Devolución registrada. Total a cobrar: $${r.totalAmount}`;
          this.returning = null;
          this.loadAll();
        },
        error: (e) => (this.error = errorMessage(e)),
      });
  }
}
