package com.medivanta.backend.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientIdOrderByScheduledAtDesc(UUID patientId);

    List<Appointment> findByDoctorIdOrderByScheduledAtAsc(UUID doctorId);

    @Query("""
            select count(a) from Appointment a
            where a.doctor.id = :doctorId
              and a.status in :statuses
              and a.scheduledAt > :windowStart
              and a.scheduledAt < :windowEnd
            """)
    long countOverlapping(@Param("doctorId") UUID doctorId,
                          @Param("statuses") Collection<AppointmentStatus> statuses,
                          @Param("windowStart") Instant windowStart,
                          @Param("windowEnd") Instant windowEnd);
}