package org.example.morocco_ascendant_platform.repository;

import org.example.morocco_ascendant_platform.model.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation, Long> {
}
