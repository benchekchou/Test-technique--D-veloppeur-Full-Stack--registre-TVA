import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

// Import components
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ClientsComponent } from './components/clients/clients.component';
import { VehicleListComponent } from './components/vehicle-list/vehicle-list.component';
import { ServicesComponent } from './components/services/services.component';
import { SalesComponent } from './components/sales/sales.component';

const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'clients', component: ClientsComponent },
  { path: 'vehicles', component: VehicleListComponent },
  { path: 'services', component: ServicesComponent },
  { path: 'sales', component: SalesComponent },
  { path: '**', redirectTo: '/dashboard' } // Redirect to dashboard for any unknown routes
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
