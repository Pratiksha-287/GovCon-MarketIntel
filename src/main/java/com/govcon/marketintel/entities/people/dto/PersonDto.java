package com.govcon.marketintel.entities.people.dto;

import com.govcon.marketintel.entities.people.model.Person;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record PersonDto(
        Long id,
        String firstName,
        String lastName,
        String jobTitle,
        String email,
        String phone,
        Long officeId,
        String officeName,
        Long agencyId,
        String agencyName,
        String city,
        String state) {

    public static PersonDto from(Person e) {
        return new PersonDto(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getJobTitle(),
                e.getEmail(),
                e.getPhone(),
                e.getOfficeId(),
                e.getOfficeName(),
                e.getAgencyId(),
                e.getAgencyName(),
                e.getCity(),
                e.getState());
    }
}
