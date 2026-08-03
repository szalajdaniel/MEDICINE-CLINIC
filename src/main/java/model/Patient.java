package model;

import java.util.Objects;

public class Patient {
    private String pesel;
    private String fullName;
    private String phoneNumber;

    public Patient() {
    }

    public Patient(String pesel, String fullName, String phoneNumber) {
        this.pesel = pesel;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }


    public String getPesel() {
        return pesel;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patient patient = (Patient) o;
        return Objects.equals(pesel, patient.pesel);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(pesel);
    }

    @Override
    public String toString() {
        return "Patient{" +
                "pesel='" + pesel + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
