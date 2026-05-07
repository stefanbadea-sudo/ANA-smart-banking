package com.ipr.anasmartbanking.controller.admin;

import com.ipr.anasmartbanking.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @GetMapping("/users")
    public ResponseEntity<java.util.List<com.ipr.anasmartbanking.controller.admin.AdminUserResponse>> listUsers() {
        return ResponseEntity.ok(adminService.listAllUsers());
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<com.ipr.anasmartbanking.controller.admin.AdminUserResponse> updateUser(
            @PathVariable Long userId,
            @RequestBody com.ipr.anasmartbanking.controller.admin.AdminUpdateUserRequest request
    ) {
        return ResponseEntity.ok(adminService.updateUser(userId, request));
    }

    @PostMapping("/users/{userId}/toggle-status")
    public ResponseEntity<com.ipr.anasmartbanking.controller.admin.AdminUserResponse> toggleUserStatus(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(adminService.toggleUserStatus(userId));
    }
}
