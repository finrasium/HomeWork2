package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoggingAndMetricsTest {

    private DataService delegate;

    @BeforeEach
    void setUp() {
        delegate = new InMemoryDataService();
    }

    @Test
    void shouldLogExactMessages() {
        List<String> logs = new ArrayList<>();
        DataService service = new LoggingDataServiceDecorator(delegate, logs::add);

        service.findDataByKey("key1");
        assertEquals("find key=key1 found=false", logs.get(0));

        service.saveData("key1", "value1");
        assertEquals("save key=key1", logs.get(1));

        service.findDataByKey("key1");
        assertEquals("find key=key1 found=true", logs.get(2));

        service.deleteData("key1");
        assertEquals("delete key=key1 deleted=true", logs.get(3));
    }

    @Test
    void shouldNotLogWhenExceptionThrown() {
        List<String> logs = new ArrayList<>();
        DataService failingService = new DataService() {
            @Override
            public java.util.Optional<String> findDataByKey(String key) {
                throw new RuntimeException("Fail");
            }
            @Override
            public void saveData(String key, String data) {
                throw new RuntimeException("Fail");
            }
            @Override
            public boolean deleteData(String key) {
                throw new RuntimeException("Fail");
            }
        };

        DataService service = new LoggingDataServiceDecorator(failingService, logs::add);

        assertThrows(RuntimeException.class, () -> service.saveData("key", "val"));
        assertTrue(logs.isEmpty(), "При исключении лог не должен писаться");
    }

    @Test
    void shouldRecordMetricsForSuccessfulCall() {
        List<String> metrics = new ArrayList<>();
        long[] time = {100};
        java.util.function.LongSupplier nanoTime = () -> time[0] += 50;
        DataService service = new MetricsDataServiceDecorator(
                delegate,
                nanoTime,
                (op, nanos) -> metrics.add(op + ":" + nanos)
        );

        service.saveData("key1", "value1");
        assertEquals(1, metrics.size());
        assertEquals("save:50", metrics.get(0));
    }

    @Test
    void shouldRecordMetricsEvenOnException() {
        List<String> metrics = new ArrayList<>();
        long[] time = {100};
        java.util.function.LongSupplier nanoTime = () -> time[0] += 50;

        DataService failingService = new DataService() {
            @Override public java.util.Optional<String> findDataByKey(String key) { throw new RuntimeException("Fail"); }
            @Override public void saveData(String key, String data) { throw new RuntimeException("Fail"); }
            @Override public boolean deleteData(String key) { throw new RuntimeException("Fail"); }
        };

        DataService service = new MetricsDataServiceDecorator(
                failingService,
                nanoTime,
                (op, nanos) -> metrics.add(op + ":" + nanos)
        );


        assertThrows(RuntimeException.class, () -> service.deleteData("key1"));

        assertEquals(1, metrics.size());
        assertEquals("delete:50", metrics.get(0));
    }
}