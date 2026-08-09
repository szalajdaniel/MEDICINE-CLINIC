package service;

import model.Doctor;
import model.Patient;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class DiscountService {

    private final Map<String, Function<Double, Double>> discountStrategies = new HashMap<>();

    public DiscountService() {
        discountStrategies.put("SENIOR", price -> price * 0.8);
        discountStrategies.put("CARDIO_WEDNESDAY", price -> Math.max(0, price - 50.0));
    }

    public double calculateFinalPrice(Doctor doctor, Patient patient, LocalDateTime dateTime) {
        double basePrice = doctor.getVisitPrice();
        double finalPrice = basePrice;

        if (isSenior(patient.getPesel())) {
            finalPrice = discountStrategies.get("SENIOR").apply(finalPrice);
        }

        if (doctor.getSpecialty().equalsIgnoreCase("Kardiolog") && dateTime.getDayOfWeek() == DayOfWeek.WEDNESDAY) {
            finalPrice = discountStrategies.get("CARDIO_WEDNESDAY").apply(finalPrice);
        }

        return finalPrice;
    }

    private boolean isSenior(String pesel) {
        if (pesel == null || pesel.length() < 11) return false;

        int monthDigit = Character.getNumericValue(pesel.charAt(2));
        if (monthDigit == 0 || monthDigit == 1) {
            int year = Integer.parseInt("19" + pesel.substring(0, 2));
            return year < 1960;
        }
        return false;
    }
}
