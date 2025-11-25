package org.example.morocco_ascendant_platform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "event_registrations")
public class EventRegistration {

    @EmbeddedId
    private EventRegistrationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("eventId")
    private Event event;

    private LocalDateTime registrationDate;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventRegistrationId implements Serializable {
        private Long userId;
        private Long eventId;
    }
}
