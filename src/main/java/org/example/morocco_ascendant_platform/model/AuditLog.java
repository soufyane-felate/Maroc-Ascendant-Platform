package org.example.morocco_ascendant_platform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username; // User who performed the action
    private String action; // e.g., "CREATE_USER", "UPDATE_EVENT", "DELETE_DONATION"
    private String entityType; // e.g., "User", "Event", "Donation"
    private Long entityId; // ID of the entity affected
    private LocalDateTime timestamp = LocalDateTime.now();
    private String details; // Additional details about the action
}
