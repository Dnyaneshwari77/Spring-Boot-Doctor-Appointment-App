package com.doctor.appointment.app.DTO;

import com.doctor.appointment.app.model.AppointmentStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class AppointmentStatusRequest {
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }
}
