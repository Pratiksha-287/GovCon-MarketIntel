package com.govcon.marketintel.entities.people.service;

import com.govcon.marketintel.entities.people.dto.PersonDto;
import com.govcon.marketintel.entities.people.model.Person;
import com.govcon.marketintel.entities.people.repository.PersonRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class PersonService extends AccountScopedSearchService<Person, PersonDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("firstName")
            .string("lastName")
            .string("jobTitle")
            .string("email")
            .string("phone")
            .longValue("officeId")
            .string("officeName")
            .longValue("agencyId")
            .string("agencyName")
            .string("city")
            .string("state")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("firstName", "lastName", "email", "jobTitle", "officeName", "agencyName");

    public PersonService(PersonRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.asc("lastName"), Sort.Order.asc("firstName")), "Person", PersonDto::from);
    }
}
