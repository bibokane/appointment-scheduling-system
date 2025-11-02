import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  features = [
    {
      icon: '🔐',
      title: 'Secure Authentication',
      description: 'Safe and secure user authentication with role-based access control'
    },
    {
      icon: '📅',
      title: 'Easy Booking',
      description: 'Schedule appointments effortlessly with real-time availability'
    },
    {
      icon: '🔔',
      title: 'Smart Notifications',
      description: 'Get instant email and in-app notifications about your appointments'
    },
    {
      icon: '⚡',
      title: 'Fast & Reliable',
      description: 'Built with modern microservices architecture for optimal performance'
    }
  ];
}

