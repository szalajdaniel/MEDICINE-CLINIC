package repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.Doctor;
import java.util.Optional;

public class DoctorRepository extends AbstractJsonRepository<Doctor> {
    public DoctorRepository(String filePath, ObjectMapper mapper) {
        super(filePath, mapper, Doctor.class);
    }

    @Override
    public Optional<Doctor> findById(String id) {
        return cachedData.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst();
    }
}