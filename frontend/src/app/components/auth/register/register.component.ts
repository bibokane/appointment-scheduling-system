import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss'
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  registerForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    firstName: ['', [Validators.required]],
    lastName: ['', [Validators.required]]
  });

  error: string = '';
  loading = false;

  onSubmit() {
    if (this.registerForm.valid) {
      this.loading = true;
      this.error = '';
      
      this.authService.register(this.registerForm.value).subscribe({
        next: () => {
          this.router.navigate(['/dashboard']);
          this.loading = false;
        },
        error: (err) => {
          console.error('Registration error:', err);
          // Handle validation errors
          if (err.error && typeof err.error === 'object') {
            const errors = err.error;
            if (errors.message) {
              this.error = errors.message;
            } else if (errors.email || errors.password || errors.firstName || errors.lastName) {
              // Validation errors from backend
              const errorMessages = [];
              if (errors.email) errorMessages.push(`Email: ${errors.email}`);
              if (errors.password) errorMessages.push(`Password: ${errors.password}`);
              if (errors.firstName) errorMessages.push(`First Name: ${errors.firstName}`);
              if (errors.lastName) errorMessages.push(`Last Name: ${errors.lastName}`);
              this.error = errorMessages.join(', ');
            } else {
              this.error = 'Registration failed. Please check your input.';
            }
          } else {
            this.error = err.error?.message || 'Registration failed. Please try again.';
          }
          this.loading = false;
        }
      });
    }
  }
}

