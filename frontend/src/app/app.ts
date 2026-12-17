import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.isLoggedIn) {
      <header class="topbar">
        <span class="brand">🚗 Renta de Vehículos</span>
        <nav>
          <a routerLink="/rentals" routerLinkActive="active">Rentas</a>
          <a routerLink="/customers" routerLinkActive="active">Clientes</a>
          <a routerLink="/vehicles" routerLinkActive="active">Vehículos</a>
          <a routerLink="/reports" routerLinkActive="active">Reportes</a>
        </nav>
        <span class="user">{{ auth.employeeName }}
          <button class="btn small secondary" (click)="logout()">Salir</button>
        </span>
      </header>
    }
    <main class="container"><router-outlet /></main>
  `,
})
export class App {
  auth = inject(AuthService);
  private router = inject(Router);

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
