package repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.Patient;
import java.util.Optional;

public class PatientRepository extends AbstractJsonRepository<Patient> {
    public PatientRepository(String filePath, ObjectMapper mapper) {
        super(filePath, mapper, Patient.class);
    }

    @Override
    public Optional<Patient> findById(String id) {
        return cachedData.stream()
                .filter(p -> p.getPesel().equals(id))
                .findFirst();
    }
}