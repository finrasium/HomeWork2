package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CachingDataServiceDecoratorTest {

    private DataService baseService;
    private CountingDataService countingService;

    private static class CountingDataService implements DataService {
        private final DataService delegate;
        int findCount = 0;

        CountingDataService(DataService delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<String> findDataByKey(String key) {
            findCount+=1;
            return delegate.findDataByKey(key);
        }

        @Override
        public void saveData(String key, String data) {
            delegate.saveData(key, data);
        }

        @Override
        public boolean deleteData(String key) {
            return delegate.deleteData(key);
        }
    }

    @BeforeEach
    void setUp() {
        baseService = new InMemoryDataService();
        countingService = new CountingDataService(baseService);
    }

    @Test
    void shouldCachePresentResults() {
        baseService.saveData("key1", "value1");
        DataService cached = new CachingDataServiceDecorator(countingService, CachePolicies.presentResultsOnly());

        Optional<String> first = cached.findDataByKey("key1");
        Optional<String> second = cached.findDataByKey("key1");

        assertEquals("value1", first.orElseThrow());
        assertEquals("value1", second.orElseThrow());
        assertEquals(1, countingService.findCount, "Делегат должен быть вызван ровно 1 раз");
    }

    @Test
    void shouldNotCacheEmptyResultsWithPresentOnly() {
        DataService cached = new CachingDataServiceDecorator(countingService, CachePolicies.presentResultsOnly());

        cached.findDataByKey("missing");
        cached.findDataByKey("missing");

        assertEquals(2, countingService.findCount, "Пустые результаты не должны кэшироваться");
    }

    @Test
    void shouldCacheEmptyResultsWithAllResults() {
        DataService cached = new CachingDataServiceDecorator(countingService, CachePolicies.allResults());

        cached.findDataByKey("missing");
        cached.findDataByKey("missing");

        assertEquals(1, countingService.findCount, "Пустые результаты должны кэшироваться");
    }

    @Test
    void shouldUpdateCacheOnSave() {
        DataService cached = new CachingDataServiceDecorator(countingService, CachePolicies.allResults());

        cached.findDataByKey("key1");
        assertEquals(1, countingService.findCount);

        cached.saveData("key1", "newValue");

        Optional<String> result = cached.findDataByKey("key1");
        assertEquals("newValue", result.orElseThrow());
        assertEquals(1, countingService.findCount, "После saveData кэш должен обновиться, делегат не вызывается");
    }

    @Test
    void shouldInvalidateCacheOnDelete() {
        baseService.saveData("key1", "value1");
        DataService cached = new CachingDataServiceDecorator(countingService, CachePolicies.allResults());

        cached.findDataByKey("key1");
        assertEquals(1, countingService.findCount);

        cached.deleteData("key1");
        Optional<String> result = cached.findDataByKey("key1");
        assertTrue(result.isEmpty());
        assertEquals(2, countingService.findCount, "После deleteData кэш ВСЁ");
    }
}