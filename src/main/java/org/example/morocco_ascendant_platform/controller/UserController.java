package org.example.morocco_ascendant_platform.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.example.morocco_ascendant_platform.dto.UserDto;
import org.example.morocco_ascendant_platform.service.AuditService;
import org.example.morocco_ascendant_platform.service.CsvExportService;
import org.example.morocco_ascendant_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CsvExportService csvExportService;

    @Autowired
    private AuditService auditService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.findAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        UserDto createdUser = userService.saveUser(userDto);
        auditService.logAction("CREATE_USER", "User", createdUser.getId(), "User created with email: " + createdUser.getEmail());
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        UserDto updatedUser = userService.updateUser(id, userDto);
        auditService.logAction("UPDATE_USER", "User", updatedUser.getId(), "User updated with email: " + updatedUser.getEmail());
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        auditService.logAction("DELETE_USER", "User", id, "User with ID " + id + " deleted.");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export-csv")
    @PreAuthorize("hasAuthority('ADMIN')")
    public void exportUsersToCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"users.csv\"");
        csvExportService.exportUsersToCsv(response.getWriter());
        auditService.logAction("EXPORT_USERS_CSV", "User", null, "All users exported to CSV.");
    }
}
