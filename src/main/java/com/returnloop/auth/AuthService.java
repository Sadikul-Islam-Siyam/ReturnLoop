package com.returnloop.auth;

import com.returnloop.auth.dto.AuthResponse;
import com.returnloop.auth.dto.LoginRequest;
import com.returnloop.auth.dto.RegisterRequest;
import com.returnloop.auth.dto.UserResponse;
import com.returnloop.common.exception.DuplicateResourceException;
import com.returnloop.common.exception.ResourceNotFoundException;
import com.returnloop.notification.NotificationChannel;
import com.returnloop.partner.PartnerRepository;
import com.returnloop.partner.entity.Partner;
import com.returnloop.security.JwtTokenProvider;
import com.returnloop.user.RoleRepository;
import com.returnloop.user.UserRepository;
import com.returnloop.user.entity.Role;
import com.returnloop.user.entity.RoleName;
import com.returnloop.user.entity.User;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PartnerRepository partnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final Clock clock;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PartnerRepository partnerRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       Clock clock) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.partnerRepository = partnerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.clock = clock;
    }

    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        boolean isSeller = "SELLER".equals(request.role());
        if (isSeller && (isBlank(request.businessName()) || isBlank(request.address()))) {
            throw new IllegalArgumentException("businessName and address are required for SELLER");
        }

        RoleName roleName = isSeller ? RoleName.ROLE_SELLER : RoleName.ROLE_BUYER;
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        LocalDateTime now = LocalDateTime.now(clock);

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setNotificationChannel(
                request.notificationChannel() != null ? request.notificationChannel() : NotificationChannel.EMAIL);
        user.setEnabled(true);
        user.setCreatedAt(now);
        user.setRole(role);

        User savedUser = userRepository.save(user);

        Long partnerId = null;
        if (isSeller) {
            Partner partner = new Partner();
            partner.setUser(savedUser);
            partner.setBusinessName(request.businessName().trim());
            partner.setAddress(request.address().trim());
            partner.setContactNumber(request.phone());
            partner.setActive(true);
            partner.setCreatedAt(now);
            Partner savedPartner = partnerRepository.save(partner);
            partnerId = savedPartner.getId();
        }

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                savedUser.getRole().getName().name().substring(5),
                savedUser.getNotificationChannel(),
                partnerId,
                savedUser.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        String token = jwtTokenProvider.generateToken(user);
        return new AuthResponse(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationSeconds(),
                toResponse(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse toResponse(User user) {
        Long partnerId = partnerRepository.findByUserId(user.getId())
                .map(Partner::getId)
                .orElse(null);
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().getName().name().substring(5),
                user.getNotificationChannel(),
                partnerId,
                user.getCreatedAt()
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
