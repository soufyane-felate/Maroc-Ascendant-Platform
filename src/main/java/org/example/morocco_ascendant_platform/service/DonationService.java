package org.example.morocco_ascendant_platform.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.param.ChargeCreateParams;
import jakarta.annotation.PostConstruct;
import org.example.morocco_ascendant_platform.config.StripeProperties;
import org.example.morocco_ascendant_platform.dto.DonationDto;
import org.example.morocco_ascendant_platform.dto.StripePaymentRequest;
import org.example.morocco_ascendant_platform.mapper.DonationMapper;
import org.example.morocco_ascendant_platform.model.Donation;
import org.example.morocco_ascendant_platform.repository.DonationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DonationService {

    @Autowired
    private StripeProperties stripeProperties;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private DonationMapper donationMapper;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeProperties.getSecretKey();
    }

    @Transactional
    public DonationDto processStripePayment(StripePaymentRequest request) throws StripeException {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("donorName", request.getDonorName());
        metadata.put("donorEmail", request.getDonorEmail());

        ChargeCreateParams params = ChargeCreateParams.builder()
                .setAmount((long) (request.getAmount() * 100)) // amount in cents
                .setCurrency(request.getCurrency())
                .setDescription("Donation from " + request.getDonorName())
                .setSource(request.getToken()) // Token from client-side
                .putAllMetadata(metadata)
                .build();

        Charge charge = Charge.create(params);

        Donation donation = new Donation();
        donation.setDonorName(request.getDonorName());
        donation.setDonorEmail(request.getDonorEmail());
        donation.setAmount(request.getAmount());
        donation.setCurrency(request.getCurrency());
        donation.setCreatedAt(LocalDateTime.now());
        donation.setPaymentStatus(charge.getStatus()); // "succeeded", "pending", or "failed"

        Donation savedDonation = donationRepository.save(donation);
        return donationMapper.toDonationDto(savedDonation);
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
