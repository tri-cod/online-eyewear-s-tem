package com.eyewear.module.user.controller;

import com.eyewear.common.constant.RoleName;
import com.eyewear.common.constant.UserStatus;
import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.response.PageResponse;
import com.eyewear.common.util.SecurityUtil;
import com.eyewear.module.user.dto.AddressResponse;
import com.eyewear.module.user.dto.AddressSaveRequest;
import com.eyewear.module.user.entity.Role;
import com.eyewear.module.user.entity.User;
import com.eyewear.module.user.repository.RoleRepository;
import com.eyewear.module.user.repository.UserRepository;
import com.eyewear.module.user.service.AddressService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> create(@Valid @RequestBody AddressSaveRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address created", addressService.create(userId, request)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> myAddresses() {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Addresses fetched", addressService.getMyAddresses(userId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody AddressSaveRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Address updated", addressService.update(userId, id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        addressService.delete(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AdminUserItemResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) UserStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Users fetched",
                adminUserService.getUsers(page, size, keyword, role, status)));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<Void>> updateRole(@PathVariable Long id,
                                                        @Valid @RequestBody UpdateUserRoleRequest request) {
        adminUserService.updateRole(id, request.getRoleName());
        return ResponseEntity.ok(ApiResponse.success("User role updated", null));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateUserStatusRequest request) {
        adminUserService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success("User status updated", null));
    }
}

interface AdminUserService {
    PageResponse<AdminUserItemResponse> getUsers(int page, int size, String keyword, RoleName role, UserStatus status);
    void updateRole(Long userId, RoleName roleName);
    void updateStatus(Long userId, UserStatus status);
}

@Service
@RequiredArgsConstructor
class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminUserItemResponse> getUsers(int page, int size, String keyword, RoleName role, UserStatus status) {
        String keywordFilter = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Page<User> users = userRepository.findWithFilters(
                keywordFilter,
                status,
                role,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.from(users.map(this::toItem));
    }

    @Override
    @Transactional
    public void updateRole(Long userId, RoleName roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));

        user.setRoles(new HashSet<>());
        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateStatus(Long userId, UserStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setStatus(status);
        userRepository.save(user);
    }

    private AdminUserItemResponse toItem(User user) {
        String roleName = user.getRoles().stream().findFirst().map(r -> r.getName().name()).orElse(RoleName.CUSTOMER.name());
        return AdminUserItemResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(roleName)
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

@Data
@Builder
class AdminUserItemResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String status;
    private LocalDateTime createdAt;
}

@Data
class UpdateUserRoleRequest {
    @NotNull
    private RoleName roleName;
}

@Data
class UpdateUserStatusRequest {
    @NotNull
    private UserStatus status;
}

