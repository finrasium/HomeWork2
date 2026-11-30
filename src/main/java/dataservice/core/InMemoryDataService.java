package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryDataService implements DataService {

    private final Map<String, String> storage = new HashMap<>();

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key, "key не должен быть null");
        return Optional.ofNullable(storage.get(key));
    }
    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key, "key  не должен быть null");
        Objects.requireNonNull(data, "data  не должен быть null");
        storage.put(key, data);
    }
    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key, "key  не должен быть null");
        return storage.remove(key) != null;
    }
}
