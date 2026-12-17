import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Category, VEHICLE_STATUS_LABEL, Vehicle, VehicleStatus } from '../core/models';
import { errorMessage } from '../core/error.util';

@Component({
  selector: 'app-vehicles',
  imports: [FormsModule],
  template: `
    <h2>Vehículos</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (success) { <div class="alert ok">{{ success }}</div> }

    <div class="card">
      <h3>{{ editingId ? 'Editar vehículo' : 'Nuevo vehículo' }}</h3>
      <form (ngSubmit)="save()" class="grid">
        <label>Placa <input name="plate" [(ngModel)]="form.plate" required /></label>
        <label>Marca <input name="brand" [(ngModel)]="form.brand" required /></label>
        <label>Modelo <input name="model" [(ngModel)]="form.model" required /></label>
        <label>Año <input name="year" type="number" [(ngModel)]="form.year" required /></label>
        <label>Color <input name="color" [(ngModel)]="form.color" /></label>
        <label>Categoría
          <select name="categoryId" [(ngModel)]="form.categoryId" required>
            @for (c of categories; track c.id) {
              <option [ngValue]="c.id">{{ c.name }} (\${{ c.dailyRate }}/día)</option>
            }
          </select>
        </label>
        <div class="actions">
          <button class="btn" type="submit">{{ editingId ? 'Actualizar' : 'Guardar' }}</button>
          @if (editingId) { <button class="btn secondary" type="button" (click)="reset()">Cancelar</button> }
        </div>
      </form>
    </div>

    <table>
      <thead>
        <tr><th>Placa</th><th>Vehículo</th><th>Año</th><th>Categoría</th><th>Tarifa/día</th><th>Estado</th><th></th></tr>
      </thead>
      <tbody>
        @for (v of vehicles; track v.id) {
          <tr>
            <td>{{ v.plate }}</td>
            <td>{{ v.brand }} {{ v.model }}</td>
            <td>{{ v.year }}</td>
            <td>{{ v.categoryName }}</td>
            <td>\${{ v.dailyRate }}</td>
            <td><span class="badge {{ v.status }}">{{ label[v.status] }}</span></td>
            <td class="actions">
              @if (v.status !== 'RENTED') {
                <select class="inline" [ngModel]="v.status" (ngModelChange)="changeStatus(v, $event)">
                  <option value="AVAILABLE">Disponible</option>
                  <option value="MAINTENANCE">En mantenimiento</option>
                  <option value="FAULTY">Con fallas mecánicas</option>
                </select>
              }
              <button class="btn small secondary" (click)="edit(v)">Editar</button>
              <button class="btn small danger" (click)="remove(v)">Eliminar</button>
            </td>
          </tr>
        } @empty {
          <tr><td colspan="7" class="empty">Sin vehículos registrados</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class VehiclesComponent implements OnInit {
  private api = inject(ApiService);

  label = VEHICLE_STATUS_LABEL;
  vehicles: Vehicle[] = [];
  categories: Category[] = [];
  form: Vehicle = this.blank();
  editingId: number | null = null;
  error = '';
  success = '';

  ngOnInit(): void {
    this.api.getCategories().subscribe({
      next: (list) => {
        this.categories = list;
        if (!this.form.categoryId && list.length) this.form.categoryId = list[0].id;
      },
      error: (e) => (this.error = errorMessage(e)),
    });
    this.load();
  }

  private blank(): Vehicle {
    return {
      plate: '',
      brand: '',
      model: '',
      year: new Date().getFullYear(),
      color: '',
      categoryId: this.categories[0]?.id ?? 0,
      status: 'AVAILABLE',
    };
  }

  load(): void {
    this.api.getVehicles().subscribe({
      next: (list) => (this.vehicles = list),
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  save(): void {
    this.error = '';
    this.success = '';
    const request = this.editingId
      ? this.api.updateVehicle(this.editingId, this.form)
      : this.api.createVehicle(this.form);
    request.subscribe({
      next: () => {
        this.success = this.editingId ? 'Vehículo actualizado' : 'Vehículo registrado';
        this.reset();
        this.load();
      },
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  edit(v: Vehicle): void {
    this.editingId = v.id ?? null;
    this.form = { ...v };
    this.success = '';
  }

  reset(): void {
    this.editingId = null;
    this.form = this.blank();
  }

  changeStatus(v: Vehicle, status: VehicleStatus): void {
    if (!v.id || status === v.status) return;
    this.error = '';
    this.success = '';
    this.api.changeVehicleStatus(v.id, status).subscribe({
      next: () => {
        this.success = `Estado de ${v.plate} actualizado`;
        this.load();
      },
      error: (e) => {
        this.error = errorMessage(e);
        this.load();
      },
    });
  }

  remove(v: Vehicle): void {
    if (!v.id || !confirm(`¿Eliminar el vehículo ${v.plate}?`)) return;
    this.error = '';
    this.success = '';
    this.api.deleteVehicle(v.id).subscribe({
      next: () => {
        this.success = 'Vehículo eliminado';
        this.load();
      },
      error: (e) => (this.error = errorMessage(e)),
    });
  }
}
