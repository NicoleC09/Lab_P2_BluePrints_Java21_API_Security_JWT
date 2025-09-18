package co.edu.eci.blueprints.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blueprints")
public class BlueprintController {

    private final Map<String, Blueprint> store = new ConcurrentHashMap<>();

    public BlueprintController() {
        store.put("b1", new Blueprint("b1", "Casa de campo"));
        store.put("b2", new Blueprint("b2", "Edificio urbano"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_blueprints.read')")
    public List<Blueprint> list() {
        return new ArrayList<>(store.values());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_blueprints.write')")
    public Blueprint create(@RequestBody Map<String, String> in) {
        String id = UUID.randomUUID().toString();
        String name = in.getOrDefault("name", "nuevo");
        Blueprint bp = new Blueprint(id, name);
        store.put(id, bp);
        return bp;
    }
}
