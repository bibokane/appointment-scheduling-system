import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AppointmentService } from '../../../services/appointment.service';

@Component({
  selector: 'app-book-appointment',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './book-appointment.component.html',
  styleUrl: './book-appointment.component.scss'
})
export class BookAppointmentComponent {
  private fb = inject(FormBuilder);
  private appointmentService = inject(AppointmentService);
  private router = inject(Router);

  bookingForm: FormGroup = this.fb.group({
    providerEmail: ['', [Validators.required, Validators.email]],
    serviceType: ['', [Validators.required]],
    startTime: ['', [Validators.required]],
    endTime: ['', [Validators.required]],
    notes: ['']
  });

  error: string = '';
  success: string = '';
  loading = false;

  serviceTypes = [
    'Medical Consultation',
    'Haircut & Styling',
    'Personal Training',
    'Coaching Session',
    'Massage Therapy',
    'Dentist Appointment'
  ];

  onSubmit() {
    if (this.bookingForm.valid) {
      this.loading = true;
      this.error = '';
      this.success = '';

      const appointmentData = {
        ...this.bookingForm.value,
        startTime: new Date(this.bookingForm.value.startTime).toISOString(),
        endTime: new Date(this.bookingForm.value.endTime).toISOString()
      };

      this.appointmentService.createAppointment(appointmentData).subscribe({
        next: () => {
          this.success = 'Appointment booked successfully!';
          this.loading = false;
          setTimeout(() => this.router.navigate(['/appointments']), 2000);
        },
        error: (err) => {
          this.error = err.error?.message || 'Failed to book appointment. Please try again.';
          this.loading = false;
        }
      });
    }
  }
}

