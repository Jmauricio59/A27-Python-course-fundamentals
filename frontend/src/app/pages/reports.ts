import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AvailabilityReport, Rental, VEHICLE_STATUS_LABEL } from '../core/models';
import { errorMessage } from '../core/error.util';

@Component({
  selector: 'app-reports',
  imports: [FormsModule],
  template: `
    <h2>Reportes</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <h3>Disponibilidad de vehículos</h3>
    @if (availability) {
      <div class="cards">
        <div class="stat AVAILABLE"><b>{{ availability.available }}</b><span>Disponibles</span></div>
        <div class="stat RENTED"><b>{{ availability.rented }}</b><span>Rentados</span></div>
        <div class="stat MAINTENANCE"><b>{{ availability.maintenance }}</b><span>En mantenimiento</span></div>
        <div class="stat FAULTY"><b>{{ availability.faulty }}</b><span>Con fallas</span></div>
      </div>
      <table>
        <thead><tr><th>Placa</th><th>Vehículo</th><th>Categoría</th><th>Estado</th></tr></thead>
        <tbody>
          @for (v of availability.vehicles; track v.id) {
            <tr>
              <td>{{ v.plate }}</td><td>{{ v.brand }} {{ v.model }}</td><td>{{ v.categoryName }}</td>
              <td><span class="badge {{ v.status }}">{{ label[v.status] }}</span></td>
            </tr>
          }
        </tbody>
      </table>
    }

    <h3>Rentas activas</h3>
    <table>
      <thead><tr><th>#</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Fin previsto</th><th>Empleado</th></tr></thead>
      <tbody>
        @for (r of active; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.customerName }}</td><td>{{ r.vehiclePlate }} · {{ r.vehicleDescription }}</td>
            <td>{{ r.startDate }}</td><td>{{ r.expectedEndDate }}</td><td>{{ r.employeeName }}</td>
          </tr>
        } @empty {
          <tr><td colspan="6" class="empty">No hay rentas activas</td></tr>
        }
      </tbody>
    </table>

    <h3>Rentas realizadas</h3>
    <form class="toolbar" (ngSubmit)="loadRentals()">
      <label>Desde <input name="from" type="date" [(ngModel)]="from" /></label>
      <label>Hasta <input name="to" type="date" [(ngModel)]="to" /></label>
      <button class="btn small" type="submit">Filtrar</button>
      <button class="btn small secondary" type="button" (click)="clearFilter()">Limpiar</button>
    </form>
    <table>
      <thead>
        <tr><th>#</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Devuelto</th><th>Total</th><th>Estado</th></tr>
      </thead>
      <tbody>
        @for (r of rentals; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.customerName }}</td><td>{{ r.vehiclePlate }} · {{ r.vehicleDescription }}</td>
            <td>{{ r.startDate }}</td><td>{{ r.actualReturnDate ?? '—' }}</td>
            <td>{{ r.totalAmount !== null ? '$' + r.totalAmount : '—' }}</td>
            <td><span class="badge {{ r.status }}">{{ r.status === 'ACTIVE' ? 'Activa' : 'Finalizada' }}</span></td>
          </tr>
        } @empty {
          <tr><td colspan="7" class="empty">Sin rentas en el periodo</td></tr>
        }
      </tbody>
    </table>
    <p class="total">Rentas: {{ rentals.length }} · Ingresos de rentas finalizadas: \${{ income }}</p>
  `,
})
export class ReportsComponent implements OnInit {
  private api = inject(ApiService);

  label = VEHICLE_STATUS_LABEL;
  availability: AvailabilityReport | null = null;
  active: Rental[] = [];
  rentals: Rental[] = [];
  from = '';
  to = '';
  error = '';

  ngOnInit(): void {
    this.api.reportAvailability().subscribe({ next: (r) => (this.availability = r), error: (e) => (this.error = errorMessage(e)) });
    this.api.reportActiveRentals().subscribe({ next: (r) => (this.active = r), error: (e) => (this.error = errorMessage(e)) });
    this.loadRentals();
  }

  get income(): number {
    return this.rentals.reduce((sum, r) => sum + (r.totalAmount ?? 0), 0);
  }

  loadRentals(): void {
    this.error = '';
    this.api.reportRentals(this.from || undefined, this.to || undefined).subscribe({
      next: (r) => (this.rentals = r),
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  clearFilter(): void {
    this.from = '';
    this.to = '';
    this.loadRentals();
  }
}
