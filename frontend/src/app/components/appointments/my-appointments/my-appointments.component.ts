import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AppointmentService } from '../../../services/appointment.service';
import { AuthService } from '../../../services/auth.service';
import { Appointment, AppointmentStatus } from '../../../models/appointment.model';

@Component({
  selector: 'app-my-appointments',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './my-appointments.component.html',
  styleUrl: './my-appointments.component.scss'
})
export class MyAppointmentsComponent implements OnInit {
  private appointmentService = inject(AppointmentService);
  private authService = inject(AuthService);

  appointments: Appointment[] = [];
  loading = true;
  error: string = '';
  user = this.authService.currentUserSubject.value;

  ngOnInit() {
    if (this.user) {
      this.loadAppointments();
    }
  }

  loadAppointments() {
    this.appointmentService.getCustomerAppointments(this.user!.email).subscribe({
      next: (appointments) => {
        this.appointments = appointments.sort((a, b) => 
          new Date(b.startTime).getTime() - new Date(a.startTime).getTime()
        );
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load appointments';
        this.loading = false;
      }
    });
  }

  getStatusClass(status: AppointmentStatus): string {
    return `badge badge-${status.toLowerCase()}`;
  }
}

