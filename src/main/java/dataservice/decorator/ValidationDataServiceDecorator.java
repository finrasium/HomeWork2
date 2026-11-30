package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public class ValidationDataServiceDecorator extends DataServiceDecorator {
    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }
    @Override
    public Optional<String> findDataByKey(String key) {
        keyValidation(key);
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        keyValidation(key);
        dataValidation(data);
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        keyValidation(key);
        return delegate.deleteData(key);
    }

    private void keyValidation(String key) {
        Objects.requireNonNull(key, "Ключ не может быть null");
        if (key.isBlank()) {
            throw new IllegalArgumentException("Ключ не может быть пустым или только из пробелов!!");
        }
    }
    private void dataValidation(String data) {
        Objects.requireNonNull(data, "Значение не может быть null");
        if (data.isBlank()) {
            throw new IllegalArgumentException("Значение не может быть пустым или только из пробелов!!");
        }
        if (data.length()>1000) {
            throw new IllegalArgumentException("Длина не может быть больше 1000 символов");
        }
    }
}
