package model;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment implements Comparable<Appointment> {
    private String appointmentId;
    private String doctorId;
    private String patientPesel;
    private LocalDateTime dateTime;
    @JsonProperty("isCancelled")
    private boolean isCancelled;

    public Appointment() {}

    public Appointment(String appointmentId, String doctorId, String patientPesel, LocalDateTime dateTime, boolean isCancelled) {
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.patientPesel = patientPesel;
        this.dateTime = dateTime;
        this.isCancelled = isCancelled;
    }
    @Override
    public int compareTo(Appointment other) {
        return this.dateTime.compareTo(other.dateTime);
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getPatientPesel() {
        return patientPesel;
    }

    public void setPatientPesel(String patientPesel) {
        this.patientPesel = patientPesel;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public void setCancelled(boolean cancelled) {
        isCancelled = cancelled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(appointmentId, that.appointmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(appointmentId);
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "appointmentId='" + appointmentId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", patientPesel='" + patientPesel + '\'' +
                ", dateTime=" + dateTime +
                ", isCancelled=" + isCancelled +
                '}';
    }
}