package org.example.morocco_ascendant_platform.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.example.morocco_ascendant_platform.model.Donation;
import org.example.morocco_ascendant_platform.model.User;
import org.example.morocco_ascendant_platform.repository.DonationRepository;
import org.example.morocco_ascendant_platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

@Service
public class CsvExportService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DonationRepository donationRepository;

    public void exportUsersToCsv(Writer writer) throws IOException {
        List<User> users = userRepository.findAll();
        CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("ID", "Name", "Email", "Role", "Enabled"));
        for (User user : users) {
            csvPrinter.printRecord(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled());
        }
        csvPrinter.flush();
    }

    public void exportDonationsToCsv(Writer writer) throws IOException {
        List<Donation> donations = donationRepository.findAll();
        CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("ID", "Donor Name", "Donor Email", "Amount", "Currency", "Created At", "Payment Status"));
        for (Donation donation : donations) {
            csvPrinter.printRecord(donation.getId(), donation.getDonorName(), donation.getDonorEmail(), donation.getAmount(), donation.getCurrency(), donation.getCreatedAt(), donation.getPaymentStatus());
        }
        csvPrinter.flush();
    }
}
