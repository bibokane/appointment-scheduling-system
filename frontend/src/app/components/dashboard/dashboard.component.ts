import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AppointmentService } from '../../services/appointment.service';
import { Appointment } from '../../models/appointment.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private authService = inject(AuthService);
  private appointmentService = inject(AppointmentService);

  user = this.authService.currentUserSubject.value;
  upcomingAppointments: Appointment[] = [];
  recentAppointments: Appointment[] = [];
  loading = true;

  ngOnInit() {
    if (this.user) {
      this.loadAppointments();
    }
  }

  loadAppointments() {
    this.appointmentService.getCustomerAppointments(this.user!.email).subscribe({
      next: (appointments) => {
        const now = new Date();
        this.upcomingAppointments = appointments
          .filter(apt => new Date(apt.startTime) > now)
          .slice(0, 5);
        this.recentAppointments = appointments
          .filter(apt => new Date(apt.startTime) <= now)
          .slice(0, 5);
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }
}

