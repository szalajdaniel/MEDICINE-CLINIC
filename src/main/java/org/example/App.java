package org.example;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import exception.DoubleBookingException;
import exception.PatientAlreadyExistsException;
import model.Appointment;
import model.Doctor;
import model.Patient;
import repository.AppointmentRepository;
import repository.DoctorRepository;
import repository.PatientRepository;
import service.ClinicService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class App {

    private static final String DOCTORS_FILE = "C:\\Users\\Daniel\\Downloads\\MEDICINE-CLINIC\\MEDICINE-CLINIC\\src\\doctors.json";
    private static final String PATIENTS_FILE = "C:\\Users\\Daniel\\Downloads\\MEDICINE-CLINIC\\MEDICINE-CLINIC\\src\\patients.json";
    private static final String APPOINTMENTS_FILE = "C:\\Users\\Daniel\\Downloads\\MEDICINE-CLINIC\\MEDICINE-CLINIC\\src\\appointments.json";

    public static void main(String[] args) {

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        DoctorRepository doctorRepository = new DoctorRepository(DOCTORS_FILE, mapper);
        PatientRepository patientRepository = new PatientRepository(PATIENTS_FILE, mapper);
        AppointmentRepository appointmentRepository = new AppointmentRepository(APPOINTMENTS_FILE, mapper);

        ClinicService clinicService = new ClinicService(doctorRepository, patientRepository, appointmentRepository);

        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        System.out.println("[OK] Aplikacja wystartowała. Dane załadowane przez Repozytoria.");

        while (isRunning) {
            System.out.println("\n=== SYSTEM ZARZĄDZANIA KLINIKĄ ===");
            System.out.println("1. Zarejestruj pacjenta");
            System.out.println("2. Znajdź lekarza po ID");
            System.out.println("3. Umów wizytę");
            System.out.println("4. Odwołaj wizytę");
            System.out.println("5. Harmonogram Lekarzy");
            System.out.println("0. Wyjście");
            System.out.print("Wybór: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Podaj PESEL: ");
                    String pesel = scanner.nextLine();
                    System.out.print("Podaj imię i nazwisko: ");
                    String fullName = scanner.nextLine();
                    System.out.print("Podaj telefon: ");
                    String phone = scanner.nextLine();
                    try {
                        clinicService.registerPatient(new Patient(pesel, fullName, phone));
                        System.out.println("Pacjent zarejestrowany.");
                    } catch (PatientAlreadyExistsException e) {
                        System.err.println("Błąd: " + e.getMessage());
                    }
                    break;

                case "2":
                    System.out.print("Podaj ID lekarza (np. DOC-01): ");
                    String docId = scanner.nextLine();
                    Optional<Doctor> foundDoctor = clinicService.findDoctorById(docId);
                    foundDoctor.ifPresentOrElse(
                            d -> System.out.println("Znaleziono: " + d.getFullName() + " - " + d.getSpecialty()),
                            () -> System.out.println("Nie znaleziono lekarza o takim ID.")
                    );
                    break;

                case "3":
                    System.out.print("Podaj ID lekarza: ");
                    String appointmentDocId = scanner.nextLine();
                    System.out.print("Podaj PESEL pacjenta: ");
                    String appointmentPesel = scanner.nextLine();
                    System.out.print("Podaj datę i czas (format RRRR-MM-DDTHH:MM, np. 2026-08-10T14:30): ");
                    String dateTimeStr = scanner.nextLine();
                    try {
                        LocalDateTime dt = LocalDateTime.parse(dateTimeStr);
                        Appointment newApp = clinicService.makeAnAppointmentWithDoctor(appointmentDocId, appointmentPesel, dt);
                        System.out.println("Wizyta umówiona! ID Wizyty: " + newApp.getAppointmentId());
                    } catch (DateTimeParseException e) {
                        System.err.println("Błędny format daty! Pamiętaj o 'T' w środku.");
                    } catch (IllegalArgumentException | DoubleBookingException e) {
                        System.err.println("Błąd umawiania: " + e.getMessage());
                    }
                    break;

                case "4":
                    System.out.print("Podaj ID wizyty do odwołania: ");
                    String appId = scanner.nextLine();
                    try {
                        clinicService.cancelAppointment(appId);
                        System.out.println("Wizyta została pomyślnie odwołana.");
                    } catch (IllegalArgumentException e) {
                        System.err.println(e.getMessage());
                    }
                    break;

                case "5":
                    System.out.println("\n--- HARMONOGRAM WIZYT ---");
                    clinicService.getDoctorAppointmentsSchedule().forEach((dId, appointments) -> {
                        System.out.println("Lekarz " + dId + ":");
                        appointments.forEach(a -> System.out.println(" - " + a.getDateTime().format(formatter) + " (Pacjent: " + a.getPatientPesel() + ")"));
                    });
                    break;

                case "0":
                    System.out.println("Zamykanie aplikacji. Pliki są zapisywane automatycznie w tle.");
                    isRunning = false;
                    break;

                default:
                    System.out.println("Niepoprawna opcja!");
            }
        }
        scanner.close();
    }
}