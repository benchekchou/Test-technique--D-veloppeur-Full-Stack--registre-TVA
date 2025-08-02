import { NgModule } from '@angular/core';
import { BrowserModule, provideClientHydration, withEventReplay } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { VehicleListComponent } from './components/vehicle-list/vehicle-list.component';
import { VehicleExitModalComponent } from './components/vehicle-exit-modal/vehicle-exit-modal.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ClientsComponent } from './components/clients/clients.component';
import { ServicesComponent } from './components/services/services.component';
import { SalesComponent } from './components/sales/sales.component';
import { VehicleAddModalComponent } from './components/vehicle-add-modal/vehicle-add-modal.component';

@NgModule({
  declarations: [
    AppComponent,
    SidebarComponent,
    VehicleListComponent,
    VehicleExitModalComponent,
    DashboardComponent,
    ClientsComponent,
    ServicesComponent,
    SalesComponent,
    VehicleAddModalComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule
  ],
  providers: [
    provideClientHydration(withEventReplay())
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
