package co.edu.eci.blueprints.api;

import java.util.List;

import co.edu.eci.blueprints.api.dto.CreateBlueprintRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blueprints")
@Validated
public class BlueprintController {
    private final BlueprintService service;

    public BlueprintController(BlueprintService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_blueprints.read')")
    public List<Blueprint> list() { return service.list(); }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_blueprints.write')")
    public Blueprint create(@Valid @RequestBody CreateBlueprintRequest in) {
        return service.create(in.name());
    }
}
