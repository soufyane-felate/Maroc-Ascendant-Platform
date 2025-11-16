package org.example.morocco_ascendant_platform.service;

import org.example.morocco_ascendant_platform.dto.DonationDto;
import org.example.morocco_ascendant_platform.mapper.DonationMapper;
import org.example.morocco_ascendant_platform.model.Donation;
import org.example.morocco_ascendant_platform.repository.DonationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final DonationMapper donationMapper;

    public DonationService(DonationRepository donationRepository, DonationMapper donationMapper) {
        this.donationRepository = donationRepository;
        this.donationMapper = donationMapper;
    }

    public DonationDto saveDonation(DonationDto donationDto) {
        Donation donation = donationMapper.toDonationEntity(donationDto);
        Donation savedDonation = donationRepository.save(donation);
        return donationMapper.toDonationDto(savedDonation);
    }

    public List<DonationDto> findAllDonations() {
        return donationRepository.findAll().stream()
                .map(donationMapper::toDonationDto)
                .toList();
    }

    public DonationDto getDonationById(Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found with id: " + id));
        return donationMapper.toDonationDto(donation);
    }

    public DonationDto updateDonation(Long id, DonationDto donationDto) {
        Donation existingDonation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found with id: " + id));

        existingDonation.setDonorName(donationDto.getDonorName());
        existingDonation.setDonorEmail(donationDto.getDonorEmail());
        existingDonation.setAmount(donationDto.getAmount());
        existingDonation.setCurrency(donationDto.getCurrency());
        existingDonation.setPaymentStatus(donationDto.getPaymentStatus());

        Donation updatedDonation = donationRepository.save(existingDonation);
        return donationMapper.toDonationDto(updatedDonation);
    }

    public void deleteDonation(Long id) {
        donationRepository.deleteById(id);
    }
}
