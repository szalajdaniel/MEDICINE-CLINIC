package repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractJsonRepository<T> implements CrudRepository<T, String> {
    protected final File file;
    protected final ObjectMapper mapper;
    protected final Class<T> typeParameterClass;
    protected List<T> cachedData;

    public AbstractJsonRepository(String filePath, ObjectMapper mapper, Class<T> typeParameterClass) {
        this.file = new File(filePath);
        this.mapper = mapper;
        this.typeParameterClass = typeParameterClass;
        this.cachedData = loadFromFile();
    }

    private List<T> loadFromFile() {
        if (!file.exists()) return new ArrayList<>();
        try {
            CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, typeParameterClass);
            return mapper.readValue(file, listType);
        } catch (IOException e) {
            System.err.println("Błąd odczytu pliku: " + file.getName());
            return new ArrayList<>();
        }
    }

    @Override
    public List<T> findAll() {
        return cachedData;
    }

    @Override
    public void saveAll(List<T> entities) {
        try {
            mapper.writeValue(file, entities);
            this.cachedData = entities;
        } catch (IOException e) {
            System.err.println("Błąd zapisu pliku: " + file.getName());
        }
    }

    @Override
    public void add(T entity) {
        cachedData.add(entity);
        saveAll(cachedData);
    }

    @Override
    public abstract Optional<T> findById(String id);
}
