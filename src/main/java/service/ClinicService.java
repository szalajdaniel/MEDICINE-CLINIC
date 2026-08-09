package service;

import exception.DoubleBookingException;
import exception.PatientAlreadyExistsException;
import model.Appointment;
import model.Doctor;
import model.Patient;
import repository.AppointmentRepository;
import repository.DoctorRepository;
import repository.PatientRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ClinicService {
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DiscountService discountService;

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }
    public List<Patient> getPatients() {
        return patientRepository.findAll();
    }
    public List<Appointment> getAppointments()
    { return appointmentRepository.findAll();
    }

    public ClinicService(DoctorRepository doctorRepository,
                         PatientRepository patientRepository,
                         AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.discountService = new DiscountService();
    }

    public void registerPatient(Patient newPatient) {
        boolean exists = patientRepository.findAll().stream()
                .anyMatch(p -> p.getPesel().equals(newPatient.getPesel()));
        if (exists) {
            throw new PatientAlreadyExistsException("Pacjent z numerem PESEL " + newPatient.getPesel() + " już istnieje w bazie!");
        }
        patientRepository.add(newPatient);
    }

    public Optional<Doctor> findDoctorById(String idDoctor) {
        return doctorRepository.findById(idDoctor);
    }
    public Optional<Patient> findPatientByPesel(String patientPesel) {
        return patientRepository.findById(patientPesel);
    }

    public Appointment createApointment(String doctorId, String patientId, LocalDateTime dateTime) {
        return new Appointment(("A-" + (appointmentRepository.findAll().size() + 100)), doctorId, patientId, dateTime, false);

    }

    public Appointment makeAnAppointmentWithDoctor(String doctorId, String patientPesel, LocalDateTime dateTime) {
        Doctor doctor = findDoctorById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Brak lekarza o podanym ID: " + doctorId));

        Patient patient = patientRepository.findById(patientPesel)
                .orElseThrow(() -> new IllegalArgumentException("Brak pacjenta o podanym PESEL: " + patientPesel));

        boolean isDoubleBooked = appointmentRepository.findAll().stream()
                .anyMatch(a -> a.getDoctorId().equals(doctor.getId())
                        && a.getDateTime().equals(dateTime)
                        && !a.isCancelled());

        if (isDoubleBooked) {
            throw new DoubleBookingException("Lekarz ma już zaplanowaną wizytę na ten termin: " + dateTime);
        }

        // --- ZASTOSOWANIE SYSTEMU ZNIŻEK ---
        double finalPrice = discountService.calculateFinalPrice(doctor, patient, dateTime);
        System.out.println("\n[INFO] Standardowa cena wizyty: " + doctor.getVisitPrice() + " PLN");
        System.out.println("[INFO] Cena po nałożeniu ewentualnych zniżek: " + finalPrice + " PLN\n");

        // Tworzenie i zapis do bazy (repozytorium)
        String newId = "A-" + (appointmentRepository.findAll().size() + 100);
        Appointment newAppointment = new Appointment(newId, doctor.getId(), patient.getPesel(), dateTime, false);

        appointmentRepository.add(newAppointment); // Automatyczny zapis JSON
        AuditService.logAction("Umówiono nową wizytę: " + newId + " dla lekarza " + doctorId);

        return newAppointment;
    }

    public void cancelAppointment(String appointmentId) {
        List<Appointment> allAppointments = appointmentRepository.findAll();

        Appointment appointmentToCancel = allAppointments.stream()
                .filter(a -> a.getAppointmentId().equals(appointmentId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wizyty o ID: " + appointmentId));

        appointmentToCancel.setCancelled(true);

        // Zapisujemy nadpisaną listę z powrotem do pliku
        appointmentRepository.saveAll(allAppointments);
        AuditService.logAction("Odwołano wizytę: " + appointmentId);
    }

    public List<Appointment> getNoCancelPatientAppointments(String patientId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> a.getPatientPesel().equals(patientId))
                .filter(a -> !a.isCancelled())
                .sorted(Comparator.comparing(Appointment::getDateTime).reversed())
                .collect(Collectors.toList());
    }
    public String getTop3MostExpensiveDoctors() {
        return doctorRepository.findAll().stream()
                .sorted(Comparator.comparingDouble(Doctor::getVisitPrice).reversed())
                .limit(3)
                .map(Doctor::getFullName)
                .collect(Collectors.joining(", "));
    }

    public Map<String, List<Doctor>> groupDoctorsBySpecialty() {
        return doctorRepository.findAll().stream()
                .collect(Collectors.groupingBy(Doctor::getSpecialty));
    }
    public double calculateDoctorEarnings(String doctorId) {
        Doctor doctor = findDoctorById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono lekarza o ID: " + doctorId));

        return appointmentRepository.findAll().stream()
                .filter(a -> a.getDoctorId().equals(doctorId))
                .filter(a -> !a.isCancelled())
                .mapToDouble(a -> doctor.getVisitPrice())
                .sum();
    }
    public Map<String, TreeSet<Appointment>> getDoctorAppointmentsSchedule() {
        return appointmentRepository.findAll().stream()
                .filter(a -> !a.isCancelled())
                .collect(Collectors.groupingBy(
                        Appointment::getDoctorId,
                        Collectors.toCollection(TreeSet::new)
                ));
    }
}
