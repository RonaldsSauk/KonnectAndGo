package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class TransportTypeStrategyRegistry {

    private final Map<TransportType, TransportTypeStrategy> strategies;

    public TransportTypeStrategyRegistry(List<TransportTypeStrategy> all) {
        this.strategies = all.stream()
                .collect(Collectors.toMap(TransportTypeStrategy::supportedType, Function.identity()));
        for (TransportType type : TransportType.values()) {
            if (!strategies.containsKey(type)) {
                throw new IllegalStateException("Missing TransportTypeStrategy for " + type);
            }
        }
    }

    public TransportTypeStrategy forType(TransportType type) {
        TransportTypeStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown transport type: " + type);
        }
        return strategy;
    }
}
