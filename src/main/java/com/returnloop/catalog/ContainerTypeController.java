package com.returnloop.catalog;

import com.returnloop.catalog.dto.ContainerTypeRequest;
import com.returnloop.catalog.dto.ContainerTypeResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for ReturnLoop container type specifications (/api/v1/container-types).
 */
@RestController
@RequestMapping("/api/v1/container-types")
@Tag(name = "Container Types")
public class ContainerTypeController {

    private final ContainerTypeService catalogService;

    public ContainerTypeController(ContainerTypeService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<List<ContainerTypeResponse>> listReturnLoopCatalog() {
        return ResponseEntity.ok(catalogService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContainerTypeResponse> getReturnLoopCatalogSpec(@PathVariable("id") Long specId) {
        return ResponseEntity.ok(catalogService.findById(specId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContainerTypeResponse> registerReturnLoopCatalogSpec(
            @Valid @RequestBody ContainerTypeRequest payload) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.create(payload));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContainerTypeResponse> modifyReturnLoopCatalogSpec(
            @PathVariable("id") Long specId,
            @Valid @RequestBody ContainerTypeRequest payload) {
        return ResponseEntity.ok(catalogService.update(specId, payload));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeReturnLoopCatalogSpec(@PathVariable("id") Long specId) {
        catalogService.delete(specId);
        return ResponseEntity.noContent().build();
    }
}
