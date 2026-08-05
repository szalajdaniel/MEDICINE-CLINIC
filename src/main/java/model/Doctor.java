package model;

import java.util.Objects;

public class Doctor {
    private String id;
    private String fullName;
    private String specialty;
    private double visitPrice;

    public Doctor() {
    }

    public Doctor(String id, String fullName, String specialty, double visitPrice) {
        this.id = id;
        this.fullName = fullName;
        this.specialty = specialty;
        this.visitPrice = visitPrice;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public double getVisitPrice() {
        return visitPrice;
    }

    public void setVisitPrice(double visitPrice) {
        this.visitPrice = visitPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Doctor doctor = (Doctor) o;
        return Objects.equals(id, doctor.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id='" + id + '\'' +
                ", fullName='" + fullName + '\'' +
                ", specialty='" + specialty + '\'' +
                ", visitPrice=" + visitPrice +
                '}';
    }
}