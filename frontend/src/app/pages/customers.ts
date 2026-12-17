import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Customer } from '../core/models';
import { errorMessage } from '../core/error.util';

@Component({
  selector: 'app-customers',
  imports: [FormsModule],
  template: `
    <h2>Clientes</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (success) { <div class="alert ok">{{ success }}</div> }

    <div class="card">
      <h3>{{ editingId ? 'Editar cliente' : 'Nuevo cliente' }}</h3>
      <form (ngSubmit)="save()" class="grid">
        <label>Nombre completo <input name="fullName" [(ngModel)]="form.fullName" required /></label>
        <label>Dirección <input name="address" [(ngModel)]="form.address" required /></label>
        <label>Fecha de nacimiento <input name="birthDate" type="date" [(ngModel)]="form.birthDate" required /></label>
        <label>Teléfono <input name="phone" [(ngModel)]="form.phone" required /></label>
        <div class="actions">
          <button class="btn" type="submit">{{ editingId ? 'Actualizar' : 'Guardar' }}</button>
          @if (editingId) { <button class="btn secondary" type="button" (click)="reset()">Cancelar</button> }
        </div>
      </form>
    </div>

    <table>
      <thead><tr><th>Nombre</th><th>Dirección</th><th>Nacimiento</th><th>Teléfono</th><th></th></tr></thead>
      <tbody>
        @for (c of customers; track c.id) {
          <tr>
            <td>{{ c.fullName }}</td><td>{{ c.address }}</td><td>{{ c.birthDate }}</td><td>{{ c.phone }}</td>
            <td class="actions">
              <button class="btn small secondary" (click)="edit(c)">Editar</button>
              <button class="btn small danger" (click)="remove(c)">Eliminar</button>
            </td>
          </tr>
        } @empty {
          <tr><td colspan="5" class="empty">Sin clientes registrados</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class CustomersComponent implements OnInit {
  private api = inject(ApiService);

  customers: Customer[] = [];
  form: Customer = this.blank();
  editingId: number | null = null;
  error = '';
  success = '';

  ngOnInit(): void {
    this.load();
  }

  private blank(): Customer {
    return { fullName: '', address: '', birthDate: '', phone: '' };
  }

  load(): void {
    this.api.getCustomers().subscribe({
      next: (list) => (this.customers = list),
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  save(): void {
    this.error = '';
    this.success = '';
    const request = this.editingId
      ? this.api.updateCustomer(this.editingId, this.form)
      : this.api.createCustomer(this.form);
    request.subscribe({
      next: () => {
        this.success = this.editingId ? 'Cliente actualizado' : 'Cliente registrado';
        this.reset();
        this.load();
      },
      error: (e) => (this.error = errorMessage(e)),
    });
  }

  edit(c: Customer): void {
    this.editingId = c.id ?? null;
    this.form = { ...c };
    this.success = '';
  }

  reset(): void {
    this.editingId = null;
    this.form = this.blank();
  }

  remove(c: Customer): void {
    if (!c.id || !confirm(`¿Eliminar a ${c.fullName}?`)) return;
    this.error = '';
    this.success = '';
    this.api.deleteCustomer(c.id).subscribe({
      next: () => {
        this.success = 'Cliente eliminado';
        this.load();
      },
      error: (e) => (this.error = errorMessage(e)),
    });
  }
}
