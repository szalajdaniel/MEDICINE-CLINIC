package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.Patient;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class App {
    public static void main(String[] args) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        List<Patient> patients = mapper.readValue(
                new File("C:\\Users\\Daniel\\Downloads\\MEDICINE-CLINIC\\MEDICINE-CLINIC\\src\\patients.json"),
                new TypeReference<List<Patient>>() {
                }
        );
        patients.forEach(System.out::println);
    }
}
