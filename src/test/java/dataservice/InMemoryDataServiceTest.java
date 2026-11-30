package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDataServiceTest {
    private DataService service;
    @BeforeEach
    void setUp() {
        service = new InMemoryDataService();
    }
    @Test
    void shouldSaveAndFindData() {
        service.saveData("key1", "value1");
        Optional<String> result = service.findDataByKey("key1");
        assertTrue(result.isPresent());
        assertEquals("value1", result.get());
    }
    @Test
    void shouldReturnEmptyForMissingKey() {
        assertTrue(service.findDataByKey("missing").isEmpty());
    }
    @Test
    void shouldOverwriteExistingData() {
        service.saveData("key1", "value1");
        service.saveData("key1", "value2");
        assertEquals("value2", service.findDataByKey("key1").orElseThrow());
    }
    @Test
    void shouldDeleteData() {
        service.saveData("key1", "value1");
        assertTrue(service.deleteData("key1"));
        assertFalse(service.findDataByKey("key1").isPresent());
    }
    @Test
    void shouldReturnFalseWhenDeletingMissingKey() {
        assertFalse(service.deleteData("missing"));
    }

    @Test
    void shouldThrowNpeForNullKeyOrValue() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "value"));
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }
}