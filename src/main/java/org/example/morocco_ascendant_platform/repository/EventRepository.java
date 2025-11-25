package org.example.morocco_ascendant_platform.repository;

import org.example.morocco_ascendant_platform.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
