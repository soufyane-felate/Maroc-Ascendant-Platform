package org.example.morocco_ascendant_platform.mapper;

import org.example.morocco_ascendant_platform.dto.DonationDto;
import org.example.morocco_ascendant_platform.model.Donation;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface DonationMapper {
    DonationDto toDonationDto(Donation donation);
    Donation toDonationEntity(DonationDto donationDto);
}
