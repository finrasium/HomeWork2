package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ObservableDataServiceDecorator extends DataServiceDecorator {

    private final Set<DataServiceListener> listeners = new HashSet<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener не может быьь null");
        return listeners.add(listener);
    }

    public boolean removeListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener не может быть null");
        return listeners.remove(listener);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        DataEvent event = new DataEvent(DataOperation.SAVED, key, Optional.of(data));
        notifyListeners(event);
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        if (deleted){
            DataEvent event = new DataEvent(DataOperation.DELETED, key, Optional.empty());
            notifyListeners(event);
        }
        return deleted;
    }

    private void notifyListeners(DataEvent event) {
        List<DataServiceListener> snapshot = List.copyOf(listeners);
        for (DataServiceListener listener : snapshot) {
            listener.onDataChanged(event);
        }
    }
}