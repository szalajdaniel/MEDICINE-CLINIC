package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import exception.DoubleBookingException;
import exception.PatientAlreadyExistsException;
import model.Appointment;
import model.Doctor;
import model.Patient;
import service.ClinicService;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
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

        List<Doctor> doctors = new ArrayList<>();
        List<Patient> patients = new ArrayList<>();
        List<Appointment> appointments = new ArrayList<>();

        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;


        try {
            File docFile = new File(DOCTORS_FILE);
            if (docFile.exists()) {
                doctors = mapper.readValue(docFile, new TypeReference<>() {
                });
                System.out.println("Załadowano " + doctors.size() + " lekarzy.");
            } else {
                System.err.println("Nie znaleziono pliku " + DOCTORS_FILE + " w folderze głównym!");
            }
        } catch (IOException e) {
            System.err.println("Problem z plikiem lekarzy: " + e.getMessage());
        }

        try {
            File patFile = new File(PATIENTS_FILE);
            if (patFile.exists()) {
                patients = mapper.readValue(patFile, new TypeReference<>() {
                });
                System.out.println("Załadowano " + patients.size() + " pacjentów.");
            } else {
                System.err.println("Nie znaleziono pliku " + PATIENTS_FILE + " w folderze głównym!");
            }
        } catch (IOException e) {
            System.err.println("Problem z plikiem pacjentów: " + e.getMessage());
        }

        try {
            File appFile = new File(APPOINTMENTS_FILE);
            if (appFile.exists()) {
                appointments = mapper.readValue(appFile, new TypeReference<>() {
                });
                System.out.println("Załadowano " + appointments.size() + " wizyt.");
            } else {
                System.err.println("Nie znaleziono pliku " + APPOINTMENTS_FILE + " w folderze głównym!");
            }
        } catch (IOException e) {
            System.err.println("Problem z plikiem wizyt: " + e.getMessage());
        }

        ClinicService clinicService = new ClinicService(doctors, patients, appointments);

        while (isRunning) {
            System.out.println("\n=== SYSTEM ZARZĄDZANIA KLINIKĄ ===");
            System.out.println("1. Zarejestruj pacjenta");
            System.out.println("2. Znajdź lekarza po ID");
            System.out.println("3. Umów wizytę");
            System.out.println("4. Odwołaj wizytę");
            System.out.println("5. Historia wizyt pacjenta");
            System.out.println("6. 3 najdroższych lekarzy");
            System.out.println("7. Katalog lekarzy (grupowanie po specjalizacji)");
            System.out.println("8. Oblicz przychody lekarza");
            System.out.println("0. Wyjście (Zapisz dane)");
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
                    System.out.print("Podaj PESEL pacjenta: ");
                    String historyPesel = scanner.nextLine();
                    List<Appointment> history = clinicService.getNoCancelPatientAppointments(historyPesel);
                    if (history.isEmpty()) {
                        System.out.println("Brak wizyt dla tego pacjenta.");
                    } else {
                        history.forEach(System.out::println);
                    }
                    break;

                case "6":
                    System.out.println("Najdrożsi lekarze: " + clinicService.getTop3MostExpensiveDoctors());
                    break;

                case "7":
                    Map<String, List<Doctor>> catalog = clinicService.groupDoctorsBySpecialty();
                    catalog.forEach((specialty, docs) -> {
                        System.out.println("--- " + specialty.toUpperCase() + " ---");
                        docs.forEach(d -> System.out.println(" * " + d.getFullName() + " (Cena: " + d.getVisitPrice() + ")"));
                    });
                    break;

                case "8":
                    System.out.print("Podaj ID lekarza: ");
                    String earnDocId = scanner.nextLine();
                    try {
                        double earnings = clinicService.calculateDoctorEarnings(earnDocId);
                        System.out.println("Potencjalny przychód lekarza: " + earnings + " PLN");
                    } catch (IllegalArgumentException e) {
                        System.err.println(e.getMessage());
                    }
                    break;

                case "0":
                    System.out.println("Zapisywanie danych do plików...");
                    try {
                        mapper.writeValue(new File(DOCTORS_FILE), clinicService.getDoctors());
                        mapper.writeValue(new File(PATIENTS_FILE), clinicService.getPatients());
                        mapper.writeValue(new File(APPOINTMENTS_FILE), clinicService.getAppointments());
                        System.out.println("Dane zapisane. Do widzenia!");
                    } catch (IOException e) {
                        System.err.println("Błąd podczas zapisu: " + e.getMessage());
                    }
                    isRunning = false;
                    break;

                default:
                    System.out.println("Niepoprawna opcja!");
            }
        }
        scanner.close();
    }
}