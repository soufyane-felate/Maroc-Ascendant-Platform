package org.example.morocco_ascendant_platform;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.morocco_ascendant_platform.controller.DonationController;
import org.example.morocco_ascendant_platform.dto.DonationDto;
import org.example.morocco_ascendant_platform.service.DonationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = DonationController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
public class DonationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DonationService donationService;

    @Autowired
    private ObjectMapper objectMapper;

    private DonationDto donationDto;

    @BeforeEach
    void setUp() {
        donationDto = new DonationDto(1L, "Test Donor", "test@donor.com", 100.0, "USD", LocalDateTime.now(), "Completed");
    }

    @Test
    void createDonation_shouldReturnCreated() throws Exception {
        when(donationService.saveDonation(any(DonationDto.class))).thenReturn(donationDto);

        mockMvc.perform(post("/api/donations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donationDto)))
                .andExpect(status().isCreated());
    }

    @Test
    void getAllDonations_shouldReturnOk() throws Exception {
        when(donationService.findAllDonations()).thenReturn(Collections.singletonList(donationDto));

        mockMvc.perform(get("/api/donations"))
                .andExpect(status().isOk());
    }

    @Test
    void getDonationById_shouldReturnOk() throws Exception {
        when(donationService.getDonationById(1L)).thenReturn(donationDto);

        mockMvc.perform(get("/api/donations/1"))
                .andExpect(status().isOk());
    }

    @Test
    void updateDonation_shouldReturnOk() throws Exception {
        when(donationService.updateDonation(eq(1L), any(DonationDto.class))).thenReturn(donationDto);

        mockMvc.perform(put("/api/donations/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donationDto)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteDonation_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/donations/1"))
                .andExpect(status().isNoContent());
    }
}
