package com.govcon.marketintel.shared.filtering;

import com.govcon.marketintel.shared.exception.InvalidFilterException;
import com.govcon.marketintel.shared.persistence.AccountScopedEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * The single dynamic-query builder used by all eight features.
 * Final predicate = [account] AND (keyword) AND (enabled clauses combined with AND|OR).
 * Everything is built with the JPA Criteria API (bound parameters); no SQL is concatenated.
 */
public final class SearchSpecifications {

    private SearchSpecifications() {
    }

    private record Clause(FieldDef field, FilterOperator operator, Object value) {
    }

    /** Validates the request eagerly (throws InvalidFilterException) and returns the specification. */
    public static <E> Specification<E> build(String account, SearchRequest request, FieldRegistry registry,
                                             List<String> keywordFields) {
        String keyword = request.getKeyword() == null ? "" : request.getKeyword().trim();
        FilterOperator searchOperator = request.getSearchOperator() == null
                ? FilterOperator.CONTAINS : request.getSearchOperator();
        if (!keyword.isEmpty() && !searchOperator.isKeywordOperator()) {
            throw new InvalidFilterException("searchOperator must be one of CONTAINS, STARTS_WITH, ENDS_WITH, EXACT");
        }
        List<Clause> clauses = compile(request.getFilters(), registry);
        boolean useOr = request.getFilterCombination() == FilterCombination.OR;

        return (root, query, cb) -> {
            List<Predicate> all = new ArrayList<>();
            // 1. Account restriction (when an account is configured) - independent of user filters.
            if (account != null) {
                all.add(cb.equal(root.get(AccountScopedEntity.ACCOUNT_ATTRIBUTE), account));
            }

            // 2. Keyword search (OR across keyword fields).
            if (!keyword.isEmpty() && !keywordFields.isEmpty()) {
                Predicate[] ors = keywordFields.stream()
                        .map(f -> stringPredicate(cb, root.<String>get(f), searchOperator, keyword))
                        .toArray(Predicate[]::new);
                all.add(cb.or(ors));
            }

            // 3. Advanced filter clauses.
            if (!clauses.isEmpty()) {
                Predicate[] ps = clauses.stream().map(c -> predicate(root, cb, c)).toArray(Predicate[]::new);
                all.add(useOr ? cb.or(ps) : cb.and(ps));
            }
            return cb.and(all.toArray(Predicate[]::new));
        };
    }

    private static List<Clause> compile(List<FilterClause> filters, FieldRegistry registry) {
        List<Clause> out = new ArrayList<>();
        if (filters == null) {
            return out;
        }
        for (FilterClause c : filters) {
            if (c == null || !c.isEnabled()) {
                continue; // disabled clauses are ignored entirely
            }
            FieldDef field = registry.find(c.getField())
                    .orElseThrow(() -> new InvalidFilterException("Unsupported filter field: " + c.getField()));
            FilterOperator op = c.getOperator();
            if (op == null) {
                throw new InvalidFilterException("Operator is required for field '" + field.name() + "'");
            }
            if (!field.type().allows(op)) {
                throw new InvalidFilterException("Operator " + op + " is not supported for field '"
                        + field.name() + "' of type " + field.type());
            }
            Object value = null;
            if (op.takesValue()) {
                if (c.getValue() == null || c.getValue().isBlank()) {
                    throw new InvalidFilterException("Value is required for " + op + " on field '" + field.name() + "'");
                }
                value = op == FilterOperator.IN
                        ? FilterValues.parseList(field, c.getValue())
                        : FilterValues.parse(field, c.getValue());
            }
            out.add(new Clause(field, op, value));
        }
        return out;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Predicate predicate(Root<?> root, CriteriaBuilder cb, Clause c) {
        Path<Object> path = root.get(c.field().path());
        Object value = c.value();
        boolean string = c.field().type() == FieldType.STRING;
        Expression<Comparable> cmp = (Expression<Comparable>) (Expression<?>) path;
        return switch (c.operator()) {
            case IS_NULL -> cb.isNull(path);
            case IS_NOT_NULL -> cb.isNotNull(path);
            case IN -> string
                    ? cb.lower(root.<String>get(c.field().path()))
                        .in(((List<Object>) value).stream().map(v -> ((String) v).toLowerCase(Locale.ROOT)).toList())
                    : path.in((List<Object>) value);
            case CONTAINS, STARTS_WITH, ENDS_WITH, EXACT ->
                    stringPredicate(cb, root.<String>get(c.field().path()), c.operator(), (String) value);
            case EQUALS -> cb.equal(path, value);
            case NOT_EQUALS -> cb.or(cb.isNull(path), cb.notEqual(path, value));
            case GREATER_THAN -> cb.greaterThan(cmp, (Comparable) value);
            case LESS_THAN -> cb.lessThan(cmp, (Comparable) value);
            case GREATER_THAN_OR_EQUAL -> cb.greaterThanOrEqualTo(cmp, (Comparable) value);
            case LESS_THAN_OR_EQUAL -> cb.lessThanOrEqualTo(cmp, (Comparable) value);
        };
    }

    /** Case-insensitive text match with LIKE wildcards in user input escaped. */
    private static Predicate stringPredicate(CriteriaBuilder cb, Expression<String> expr, FilterOperator op, String raw) {
        String lower = raw.toLowerCase(Locale.ROOT);
        Expression<String> le = cb.lower(expr);
        return switch (op) {
            case CONTAINS -> cb.like(le, "%" + FilterValues.escapeLike(lower) + "%", '\\');
            case STARTS_WITH -> cb.like(le, FilterValues.escapeLike(lower) + "%", '\\');
            case ENDS_WITH -> cb.like(le, "%" + FilterValues.escapeLike(lower), '\\');
            case EXACT -> cb.equal(le, lower);
            default -> throw new InvalidFilterException("Unsupported text operator: " + op);
        };
    }
}
