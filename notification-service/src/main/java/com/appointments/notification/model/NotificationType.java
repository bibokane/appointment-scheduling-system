package com.appointments.notification.model;

public enum NotificationType {
    EMAIL,
    IN_APP,
    SMS;

    @Override
    public String toString() {
        return name();
    }
}

