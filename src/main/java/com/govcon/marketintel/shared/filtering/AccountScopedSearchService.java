package com.govcon.marketintel.shared.filtering;

import com.govcon.marketintel.shared.exception.InvalidSortException;
import com.govcon.marketintel.shared.exception.RecordNotFoundException;
import com.govcon.marketintel.shared.persistence.AccountScopedEntity;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared list/detail logic. Each feature service only supplies its repository, field allow-list,
 * keyword fields, default sort and entity-to-DTO mapper. Account isolation lives here, once.
 */
public abstract class AccountScopedSearchService<E extends AccountScopedEntity, D> {

    private final JpaSpecificationExecutor<E> repository;
    private final CurrentAccount currentAccount;
    private final FieldRegistry registry;
    private final List<String> keywordFields;
    private final Sort defaultSort;
    private final String label;
    private final Function<E, D> mapper;

    protected AccountScopedSearchService(JpaSpecificationExecutor<E> repository, CurrentAccount currentAccount,
                                         FieldRegistry registry, List<String> keywordFields, Sort defaultSort,
                                         String label, Function<E, D> mapper) {
        for (String f : keywordFields) {
            if (registry.find(f).filter(d -> d.type() == FieldType.STRING).isEmpty()) {
                throw new IllegalStateException("Keyword field must be a registered STRING field: " + f);
            }
        }
        this.repository = repository;
        this.currentAccount = currentAccount;
        this.registry = registry;
        this.keywordFields = keywordFields;
        this.defaultSort = defaultSort;
        this.label = label;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<D> search(SearchRequest request) {
        String account = currentAccount.get().orElse(null);
        Specification<E> spec = SearchSpecifications.build(account, request, registry, keywordFields);
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), resolveSort(request));
        return repository.findAll(spec, pageable).map(mapper);
    }

    @Transactional(readOnly = true)
    public D get(Long id) {
        String account = currentAccount.get().orElse(null);
        Specification<E> spec = (root, query, cb) -> account == null
                ? cb.equal(root.get("id"), id)
                : cb.and(cb.equal(root.get("id"), id),
                        cb.equal(root.get(AccountScopedEntity.ACCOUNT_ATTRIBUTE), account));
        // With an account configured, another account's record looks like a missing one (404).
        return repository.findOne(spec).map(mapper).orElseThrow(() -> new RecordNotFoundException(label, id));
    }

    private Sort resolveSort(SearchRequest request) {
        Sort sort = defaultSort;
        String sortBy = request.getSortBy();
        if (sortBy != null && !sortBy.isBlank()) {
            FieldDef field = registry.find(sortBy)
                    .orElseThrow(() -> new InvalidSortException("Unsupported sort field: " + sortBy));
            Sort.Direction dir = request.getSortDirection() == null ? Sort.Direction.ASC : request.getSortDirection();
            sort = Sort.by(dir, field.path());
        }
        return sort.and(Sort.by("id")); // deterministic paging
    }
}
