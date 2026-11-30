package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ObservableDataServiceDecoratorTest {

    private ObservableDataServiceDecorator service;

    @BeforeEach
    void setUp() {
        service = new ObservableDataServiceDecorator(new InMemoryDataService());
    }

    @Test
    void shouldAddAndRemoveListenersCorrectly() {
        DataServiceListener listener = event -> {};

        assertTrue(service.addListener(listener), "Первое добавление должно вернуть true");
        assertFalse(service.addListener(listener), "Повторное добавление — false");
        assertTrue(service.removeListener(listener), "Удаление существующего — true");
        assertFalse(service.removeListener(listener), "Удаление несуществующего — false");

        assertThrows(NullPointerException.class, () -> service.addListener(null));
        assertThrows(NullPointerException.class, () -> service.removeListener(null));
    }

    @Test
    void shouldPublishSavedEvent() {
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        service.saveData("key1", "value1");

        assertEquals(1, events.size());
        DataEvent event = events.get(0);
        assertEquals(DataOperation.SAVED, event.operation());
        assertEquals("key1", event.key());
        assertEquals("value1", event.value().orElseThrow());
    }

    @Test
    void shouldNotPublishOnFindOrFailedDelete() {
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        service.findDataByKey("key1");
        assertTrue(events.isEmpty());

        service.deleteData("key1");
        assertTrue(events.isEmpty());
    }

    @Test
    void shouldPublishDeletedEventOnlyOnSuccess() {
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        service.saveData("key1", "value1");
        events.clear();

        service.deleteData("key1");

        assertEquals(1, events.size());
        DataEvent event = events.get(0);
        assertEquals(DataOperation.DELETED, event.operation());
        assertEquals("key1", event.key());
        assertTrue(event.value().isEmpty());
    }

    @Test
    void shouldNotPublishIfDelegateThrows() {
        DataService failingService = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) { throw new RuntimeException("Fail"); }
            @Override public boolean deleteData(String key) { return false; }
        };
        ObservableDataServiceDecorator failingObservable = new ObservableDataServiceDecorator(failingService);

        List<DataEvent> events = new ArrayList<>();
        failingObservable.addListener(events::add);

        assertThrows(RuntimeException.class, () -> failingObservable.saveData("key", "val"));
        assertTrue(events.isEmpty());
    }

    @Test
    void shouldNotifyBySnapshotOrderAndAllowUnsubscribeInCallback() {
        List<String> notifications = new ArrayList<>();

        DataServiceListener listener1 = event -> {
            notifications.add("L1");

            service.removeListener(event1 -> {});
        };
        DataServiceListener listener2 = event -> notifications.add("L2");

        service.addListener(listener1);
        service.addListener(listener2);


        assertDoesNotThrow(() -> service.saveData("key", "value"));

        assertEquals(List.of("L1", "L2"), notifications);
    }
}