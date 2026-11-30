package com.returnloop.partner;

import com.returnloop.catalog.ContainerTypeRepository;
import com.returnloop.catalog.dto.ContainerTypeSummary;
import com.returnloop.catalog.entity.ContainerType;
import com.returnloop.common.exception.DuplicateResourceException;
import com.returnloop.common.exception.ResourceNotFoundException;
import com.returnloop.partner.dto.PartnerRequest;
import com.returnloop.partner.dto.PartnerResponse;
import com.returnloop.partner.dto.PartnerUpdateRequest;
import com.returnloop.partner.entity.Partner;
import com.returnloop.security.UserPrincipal;
import com.returnloop.user.UserRepository;
import com.returnloop.user.entity.RoleName;
import com.returnloop.user.entity.User;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ReturnLoop partner restaurant service managing profiles and supported container types.
 */
@Service
@Transactional
public class PartnerService {

    private final PartnerRepository partnerRepo;
    private final UserRepository accountRepo;
    private final ContainerTypeRepository catalogRepo;
    private final Clock dhakaClock;

    public PartnerService(PartnerRepository partnerRepo,
                          UserRepository accountRepo,
                          ContainerTypeRepository catalogRepo,
                          Clock dhakaClock) {
        this.partnerRepo = partnerRepo;
        this.accountRepo = accountRepo;
        this.catalogRepo = catalogRepo;
        this.dhakaClock = dhakaClock;
    }

    public PartnerResponse create(PartnerRequest input) {
        User ownerAccount = accountRepo.findById(input.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + input.userId()));
        if (ownerAccount.getRole().getName() != RoleName.ROLE_SELLER) {
            throw new IllegalArgumentException("User " + input.userId() + " does not have SELLER role");
        }
        if (partnerRepo.existsByUserId(input.userId())) {
            throw new DuplicateResourceException("Partner profile already exists for user: " + input.userId());
        }

        Partner partner = new Partner();
        partner.setUser(ownerAccount);
        partner.setBusinessName(input.businessName().trim());
        partner.setAddress(input.address().trim());
        partner.setContactNumber(input.contactNumber());
        partner.setActive(true);
        partner.setCreatedAt(LocalDateTime.now(dhakaClock));
        partner.setSupportedTypes(loadSupportedTypes(input.supportedTypeIds()));

        return toPartnerDto(partnerRepo.save(partner));
    }

    @Transactional(readOnly = true)
    public List<PartnerResponse> findAll() {
        return partnerRepo.findAll()
                .stream()
                .map(this::toPartnerDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PartnerResponse findById(Long partnerId) {
        return toPartnerDto(fetchPartner(partnerId));
    }

    public PartnerResponse update(Long partnerId, PartnerUpdateRequest input, UserPrincipal caller) {
        Partner partner = fetchPartner(partnerId);
        if (!caller.isAdmin() && !Objects.equals(partner.getUser().getId(), caller.id())) {
            throw new AccessDeniedException("Sellers may only update their own partner profile");
        }

        partner.setBusinessName(input.businessName().trim());
        partner.setAddress(input.address().trim());
        partner.setContactNumber(input.contactNumber());
        if (input.supportedTypeIds() != null) {
            partner.setSupportedTypes(loadSupportedTypes(input.supportedTypeIds()));
        }
        if (caller.isAdmin() && input.active() != null) {
            partner.setActive(input.active());
        }

        return toPartnerDto(partnerRepo.save(partner));
    }

    public void deactivate(Long partnerId) {
        Partner partner = fetchPartner(partnerId);
        partner.setActive(false);
        partnerRepo.save(partner);
    }

    private Partner fetchPartner(Long partnerId) {
        return partnerRepo.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found: " + partnerId));
    }

    private Set<ContainerType> loadSupportedTypes(Set<Long> typeIds) {
        if (typeIds == null || typeIds.isEmpty()) {
            return new HashSet<>();
        }
        List<ContainerType> matches = catalogRepo.findAllById(typeIds);
        if (matches.size() != typeIds.size()) {
            throw new ResourceNotFoundException("One or more container types were not found");
        }
        return new HashSet<>(matches);
    }

    private PartnerResponse toPartnerDto(Partner partner) {
        List<ContainerTypeSummary> summaryList = partner.getSupportedTypes()
                .stream()
                .sorted(Comparator.comparing(ContainerType::getTypeName))
                .map(ct -> new ContainerTypeSummary(ct.getId(), ct.getTypeName()))
                .toList();

        return new PartnerResponse(
                partner.getId(),
                partner.getUser().getId(),
                partner.getUser().getEmail(),
                partner.getBusinessName(),
                partner.getAddress(),
                partner.getContactNumber(),
                partner.isActive(),
                summaryList
        );
    }
}
