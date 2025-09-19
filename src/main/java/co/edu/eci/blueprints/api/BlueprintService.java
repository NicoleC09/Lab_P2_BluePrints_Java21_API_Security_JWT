package co.edu.eci.blueprints.api;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BlueprintService {
    private final Map<String, Blueprint> store = new ConcurrentHashMap<>();

    public BlueprintService() {
        store.put("b1", new Blueprint("b1", "Casa de campo"));
        store.put("b2", new Blueprint("b2", "Edificio urbano"));
    }

    public List<Blueprint> list() {
        return new ArrayList<>(store.values());
    }

    public Blueprint create(String name) {
        String id = UUID.randomUUID().toString();
        Blueprint bp = new Blueprint(id, name);
        store.put(id, bp);
        return bp;
    }
}
