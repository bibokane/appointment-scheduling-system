export enum AppointmentStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  CANCELLED = 'CANCELLED',
  COMPLETED = 'COMPLETED'
}

export interface Appointment {
  id: number;
  customerEmail: string;
  providerEmail: string;
  serviceType: string;
  startTime: string;
  endTime: string;
  notes: string;
  status: AppointmentStatus;
  createdAt: string;
  updatedAt: string;
}

export interface AppointmentRequest {
  providerEmail: string;
  serviceType: string;
  startTime: string;
  endTime: string;
  notes?: string;
}

