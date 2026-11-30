package dataservice.event;

import java.util.Objects;
import java.util.Optional;

public record DataEvent(
        DataOperation operation,
        String key,
        Optional<String> value
) {
    public DataEvent {
        Objects.requireNonNull(operation, "operation не может быь null");
        Objects.requireNonNull(key, "key не может быь null");
        Objects.requireNonNull(value, "value не может быь null");
    }
}