import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error.util';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="card login">
      <h2>Iniciar sesión</h2>
      <form (ngSubmit)="submit()">
        <label>Usuario
          <input name="username" [(ngModel)]="username" required autofocus />
        </label>
        <label>Contraseña
          <input name="password" type="password" [(ngModel)]="password" required />
        </label>
        @if (error) { <div class="alert error">{{ error }}</div> }
        <button class="btn" type="submit" [disabled]="loading">{{ loading ? 'Entrando...' : 'Entrar' }}</button>
      </form>
    </div>
  `,
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  username = '';
  password = '';
  error = '';
  loading = false;

  submit(): void {
    this.error = '';
    this.loading = true;
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/rentals']),
      error: (err) => {
        this.error = errorMessage(err);
        this.loading = false;
      },
    });
  }
}
