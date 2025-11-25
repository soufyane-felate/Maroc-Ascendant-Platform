package org.example.morocco_ascendant_platform.controller;

import com.stripe.exception.StripeException;
import jakarta.servlet.http.HttpServletResponse;
import org.example.morocco_ascendant_platform.dto.DonationDto;
import org.example.morocco_ascendant_platform.dto.StripePaymentRequest;
import org.example.morocco_ascendant_platform.service.AuditService;
import org.example.morocco_ascendant_platform.service.CsvExportService;
import org.example.morocco_ascendant_platform.service.DonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("api/donations")
public class DonationController {

    private final DonationService donationService;

    @Autowired
    private CsvExportService csvExportService;

    @Autowired
    private AuditService auditService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<DonationDto> createDonation(@RequestBody DonationDto donationDto) {
        DonationDto savedDonation = donationService.saveDonation(donationDto);
        auditService.logAction("CREATE_DONATION", "Donation", savedDonation.getId(), "Donation created with amount: " + savedDonation.getAmount());
        return new ResponseEntity<>(savedDonation, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<List<DonationDto>> getAllDonations() {
        List<DonationDto> donations = donationService.findAllDonations();
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<DonationDto> getDonationById(@PathVariable Long id) {
        DonationDto donationDto = donationService.getDonationById(id);
        return new ResponseEntity<>(donationDto, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<DonationDto> updateDonation(@PathVariable Long id, @RequestBody DonationDto donationDto) {
        DonationDto updatedDonation = donationService.updateDonation(id, donationDto);
        auditService.logAction("UPDATE_DONATION", "Donation", updatedDonation.getId(), "Donation updated with amount: " + updatedDonation.getAmount());
        return new ResponseEntity<>(updatedDonation, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteDonation(@PathVariable Long id) {
        donationService.deleteDonation(id);
        auditService.logAction("DELETE_DONATION", "Donation", id, "Donation with ID " + id + " deleted.");
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/stripe-pay")
    public ResponseEntity<?> processStripePayment(@RequestBody StripePaymentRequest request) {
        try {
            DonationDto donationDto = donationService.processStripePayment(request);
            auditService.logAction("PROCESS_STRIPE_PAYMENT", "Donation", donationDto.getId(), "Stripe payment processed for amount: " + donationDto.getAmount());
            return new ResponseEntity<>(donationDto, HttpStatus.OK);
        } catch (StripeException e) {
            auditService.logAction("PROCESS_STRIPE_PAYMENT_FAILED", "Donation", null, "Stripe payment failed: " + e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            auditService.logAction("PROCESS_STRIPE_PAYMENT_FAILED", "Donation", null, "Stripe payment failed due to unexpected error: " + e.getMessage());
            return new ResponseEntity<>("An unexpected error occurred: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/export-csv")
    @PreAuthorize("hasAuthority('ADMIN')")
    public void exportDonationsToCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"donations.csv\"");
        csvExportService.exportDonationsToCsv(response.getWriter());
        auditService.logAction("EXPORT_DONATIONS_CSV", "Donation", null, "All donations exported to CSV.");
    }
}
