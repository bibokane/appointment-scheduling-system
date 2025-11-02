import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { BookAppointmentComponent } from './components/appointments/book-appointment/book-appointment.component';
import { MyAppointmentsComponent } from './components/appointments/my-appointments/my-appointments.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { 
    path: 'dashboard', 
    component: DashboardComponent,
    canActivate: [authGuard]
  },
  { 
    path: 'book', 
    component: BookAppointmentComponent,
    canActivate: [authGuard]
  },
  { 
    path: 'appointments', 
    component: MyAppointmentsComponent,
    canActivate: [authGuard]
  },
  { path: '**', redirectTo: '' }
];

