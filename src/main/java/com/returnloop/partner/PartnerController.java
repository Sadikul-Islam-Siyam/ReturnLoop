package com.returnloop.partner;

import com.returnloop.partner.dto.PartnerRequest;
import com.returnloop.partner.dto.PartnerResponse;
import com.returnloop.partner.dto.PartnerUpdateRequest;
import com.returnloop.security.UserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for ReturnLoop partner restaurants (/api/v1/partners).
 */
@RestController
@RequestMapping("/api/v1/partners")
@Tag(name = "Partners")
public class PartnerController {

    private final PartnerService partnerService;

    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PartnerResponse>> listReturnLoopPartners() {
        return ResponseEntity.ok(partnerService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PartnerResponse> getReturnLoopPartner(@PathVariable("id") Long partnerId) {
        return ResponseEntity.ok(partnerService.findById(partnerId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PartnerResponse> registerReturnLoopPartner(
            @Valid @RequestBody PartnerRequest payload) {
        return ResponseEntity.status(HttpStatus.CREATED).body(partnerService.create(payload));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<PartnerResponse> updateReturnLoopPartner(
            @PathVariable("id") Long partnerId,
            @Valid @RequestBody PartnerUpdateRequest payload,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(partnerService.update(partnerId, payload, caller));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateReturnLoopPartner(@PathVariable("id") Long partnerId) {
        partnerService.deactivate(partnerId);
        return ResponseEntity.noContent().build();
    }
}
