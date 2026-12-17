import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { LoginComponent } from './pages/login';
import { CustomersComponent } from './pages/customers';
import { VehiclesComponent } from './pages/vehicles';
import { RentalsComponent } from './pages/rentals';
import { ReportsComponent } from './pages/reports';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'rentals', component: RentalsComponent, canActivate: [authGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [authGuard] },
  { path: 'vehicles', component: VehiclesComponent, canActivate: [authGuard] },
  { path: 'reports', component: ReportsComponent, canActivate: [authGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'rentals' },
  { path: '**', redirectTo: 'rentals' },
];
