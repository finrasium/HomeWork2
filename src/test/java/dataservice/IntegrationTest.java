package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    private List<String> logs;
    private List<String> metrics;
    private List<DataEvent> events;
    private DataService service;
    private ObservableDataServiceDecorator observable;

    @BeforeEach
    void setUp() {
        logs = new ArrayList<>();
        metrics = new ArrayList<>();
        events = new ArrayList<>();

        DataService storage = new InMemoryDataService();
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());

        observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                System::nanoTime,
                                (op, nanos) -> metrics.add(op)
                        ),
                        logs::add
                )
        );
    }

    @Test
    void validSaveGoesThroughWholeChain() {
        service.saveData("key1", "value1");


        assertEquals(1, logs.size(), "Должен быть один лог");
        assertEquals(1, metrics.size(), "Должна быть одна метрика");
        assertEquals(1, events.size(), "Должно быть одно событие");

        assertEquals("save key=key1", logs.get(0));
        assertEquals("save", metrics.get(0));
        assertEquals("value1", events.get(0).value().orElseThrow());
    }

    @Test
    void invalidCallIsRejectedBeforeAnyLogOrEvent() {

        assertThrows(IllegalArgumentException.class, () -> service.saveData("", "value1"));

        assertTrue(logs.isEmpty(), "Логов не должно быть");
        assertTrue(metrics.isEmpty(), "Метрик не должно быть");
        assertTrue(events.isEmpty(), "Событий не должно быть");
    }

    @Test
    void successfulDeleteInvalidatesCacheAndPublishesEvent() {
        service.saveData("key1", "value1");
        events.clear(); // очищаем события от сохранения

        boolean deleted = service.deleteData("key1");
        assertTrue(deleted);

        Optional<String> result = service.findDataByKey("key1");
        assertTrue(result.isEmpty());

        assertEquals(1, events.size());
        assertEquals(DataOperation.DELETED, events.get(0).operation());
    }
}