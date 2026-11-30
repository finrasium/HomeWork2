package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidationDataServiceDecoratorTest {
    private DataService delegate;
    private DataService service;
    @BeforeEach
    void setUp() {
        delegate = new InMemoryDataService();
        service = new ValidationDataServiceDecorator(delegate);
    }
    @Test
    void shouldSaveValidData() {
        service.saveData("key1", "value1");
        assertEquals("value1", service.findDataByKey("key1").orElseThrow());
    }
    @ParameterizedTest
    @ValueSource(strings = {"              ", "\t", "\n"})
    void shouldRejectBlankKeyOnAllOperations(String key) {
        assertThrows(RuntimeException.class, () -> service.findDataByKey(key));
        assertThrows(RuntimeException.class, () -> service.saveData(key, "valid"));
        assertThrows(RuntimeException.class, () -> service.deleteData(key));
    }
    @ParameterizedTest
    @ValueSource(strings = {"      ", "\t", "\n"})
    void shouldRejectBlankValueOnSave(String value) {
        assertThrows(RuntimeException.class, () -> service.saveData("validKey", value));
    }
    @Test
    void shouldRejectTooLongValue() {
        String longValue = "habuba".repeat(1007);
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", longValue));
    }
    @Test
    void shouldAcceptMaxLengthValue() {
        String maxLengthValue = "a".repeat(1000);
        assertDoesNotThrow(() -> service.saveData("key", maxLengthValue));
    }
}