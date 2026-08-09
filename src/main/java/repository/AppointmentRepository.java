package repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.Appointment;
import java.util.Optional;

public class AppointmentRepository extends AbstractJsonRepository<Appointment> {
    public AppointmentRepository(String filePath, ObjectMapper mapper) {
        super(filePath, mapper, Appointment.class);
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return cachedData.stream()
                .filter(a -> a.getAppointmentId().equals(id))
                .findFirst();
    }
}
