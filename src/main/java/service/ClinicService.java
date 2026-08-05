package service;

import exception.DoubleBookingException;
import exception.PatientAlreadyExistsException;
import model.Appointment;
import model.Doctor;
import model.Patient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClinicService {
    private final List<Patient> patients;
    private final List<Doctor> doctors;
    private final List<Appointment> appointments;

    public ClinicService(List<Doctor> doctors, List<Patient> patients, List<Appointment> appointments) {
        this.doctors = new ArrayList<>(doctors);
        this.patients = new ArrayList<>(patients);
        this.appointments = new ArrayList<>(appointments);
    }

    public void registerPatient(Patient newPatient) {
        boolean exists = patients.stream()
                .anyMatch(p -> p.getPesel().equals(newPatient.getPesel()));
        if (exists) {
            throw new PatientAlreadyExistsException("Pacjent z numerem PESEL " + newPatient.getPesel() + " już istnieje w bazie!");
        }
        patients.add(newPatient);
    }

    public Optional<Doctor> findDoctorById(String idDoctor) {
        return doctors.stream().
                filter(d -> d.getId().equals(idDoctor))
                .findFirst();
    }

    public Optional<Patient> findPatientByPesel(String patientPesel) {
        return patients.stream().
                filter(d -> d.getPesel().equals(patientPesel))
                .findFirst();
    }

    public Appointment createApointment(String doctorId, String patientId, LocalDateTime dateTime) {
        return new Appointment(("A-" + (appointments.size() + 100)), doctorId, patientId, dateTime, false);

    }

    public Appointment makeAnAppointmentWithDoctor(String doctorId, String patientId, LocalDateTime dateTime) {
        Doctor doctor = findDoctorById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Brak lekarza o podanym ID: " + doctorId));

        Patient patient = findPatientByPesel(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Brak lekarza o podanym ID: " + doctorId));

        boolean isDoubleBooked = appointments.stream()
                .anyMatch(a -> a.getDoctorId().equals(doctor.getId())
                        && a.getDateTime().equals(dateTime)
                        && !a.isCancelled());

        if (isDoubleBooked) {
            throw new DoubleBookingException("Lekarz ma już zaplanowaną wizytę na ten termin:" + dateTime);
        }
        Appointment newApointment = createApointment(doctor.getId(), patient.getPesel(), dateTime);
        //Appointment newAppointment = new Appointment(("A-" + (appointments.size() + 100)),doctor.getId(), patient.getPesel(), dateTime,false);
        appointments.add(newApointment);
        return newApointment;
    }

    public void cancelAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getAppointmentId().equals(appointmentId))
                .findFirst()
                .ifPresentOrElse(
                        a -> a.setCancelled(true),
                        () -> {
                            throw new IllegalArgumentException("Nie znaleziono wizyty o ID: " + appointmentId);
                        }
                );
    }
}
