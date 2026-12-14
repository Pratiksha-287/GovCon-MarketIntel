# GovCon360 Market Intel - Backend (base version)

Java 21 + Spring Boot 4 + PostgreSQL. One app, two modules, 8 features, 16 endpoints.

| Module | Feature | List | Detail |
|---|---|---|---|
| Spend Insights | Awards | `GET /api/spend-insights/awards` | `/{id}` |
| | Solicitations | `GET /api/spend-insights/solicitations` | `/{id}` |
| | Contracts | `GET /api/spend-insights/contracts` | `/{id}` |
| | Vehicles | `GET /api/spend-insights/vehicles` | `/{id}` |
| Entities | Vendors | `GET /api/entities/vendors` | `/{id}` |
| | Agencies | `GET /api/entities/agencies` | `/{id}` |
| | Offices | `GET /api/entities/offices` | `/{id}` |
| | People | `GET /api/entities/people` | `/{id}` |

## Run

1. Install **JDK 21** (no Maven needed - the project has a Maven wrapper that downloads it).
2. Create an empty PostgreSQL database named `marketintel` (or change `spring.datasource.url`).
3. Edit `src/main/resources/application.properties` (url / username / password) or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
4. Start:
   * Linux/macOS: `./mvnw spring-boot:run`
   * Windows: `mvnw.cmd spring-boot:run`

On startup Hibernate **creates the 8 tables and all columns** from the entity classes (`ddl-auto=update`; existing tables are only extended, never dropped). Swagger UI: `http://localhost:8080/swagger-ui.html`.

The tables start empty - insert your sample rows (e.g. the ~20 rows from the real database) with SQL. Every table has `account_external_reference_code`.

## Account setting (placeholder for later)

`marketintel.account` (env `ACCOUNT_CODE`) in `application.properties`:
* empty (default) - all rows are returned;
* e.g. `ABCDEFGHI` - every list/detail/search only returns rows with that `account_external_reference_code`.

All account logic is in one class, `shared/account/CurrentAccount.java`. When the gateway/identity is ready, change only that class. There is no security/gateway code in this version.

## List parameters (same for all 8 lists)

| Parameter | Default | Notes |
|---|---|---|
| `keyword` | | searched (case-insensitive) in the feature's keyword fields |
| `searchOperator` | `CONTAINS` | `CONTAINS`, `STARTS_WITH`, `ENDS_WITH`, `EXACT` (the UI's Contains / Starting / Ending / Exact match) |
| `filters[i].field` | | filter category - must be a field listed below |
| `filters[i].operator` | | see below |
| `filters[i].value` | | `IN`: comma-separated; dates `yyyy-MM-dd`; omit for `IS_NULL` / `IS_NOT_NULL` |
| `filters[i].enabled` | `true` | the "Use" checkbox; disabled clauses are ignored |
| `filterCombination` | `AND` | `AND` / `OR` across enabled clauses |
| `page` / `size` | `0` / `20` | zero-based; size 1-100 |
| `sortBy` / `sortDirection` | feature default / `ASC` | `sortBy` must be a field listed below |

Operators: text - CONTAINS, STARTS_WITH, ENDS_WITH, EXACT, EQUALS, NOT_EQUALS, IN, IS_NULL, IS_NOT_NULL. Numbers/dates - EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, GREATER_THAN_OR_EQUAL, LESS_THAN_OR_EQUAL, IN, IS_NULL, IS_NOT_NULL.

Example:
```
GET /api/entities/vendors?keyword=llc&searchOperator=CONTAINS
    &filters[0].field=city&filters[0].operator=EQUALS&filters[0].value=Boise&filters[0].enabled=true
    &filters[1].field=totalAwardsValue&filters[1].operator=GREATER_THAN&filters[1].value=1000&filters[1].enabled=true
    &filterCombination=AND&page=0&size=20&sortBy=recipientName&sortDirection=ASC
```

Responses:
```json
{ "data": [ ... ], "pagination": { "page": 0, "size": 20, "totalElements": 0, "totalPages": 0 }, "message": "Records fetched successfully" }
{ "data": { ... }, "message": "Record fetched successfully" }
{ "timestamp": "...", "status": 400, "errorCode": "INVALID_FILTER", "message": "Unsupported filter field: x", "path": "/api/entities/vendors" }
```
Error codes: `INVALID_FILTER`, `INVALID_SORT`, `INVALID_REQUEST` (400), `NOT_FOUND` (404), `DATABASE_ERROR` / `INTERNAL_ERROR` (500).

## Code layout

```
spendinsights/{awards,solicitations,contracts,vehicles}/{api,service,repository,model,dto}
entities/{vendors,agencies,offices,people}/{api,service,repository,model,dto}
shared/{account,exception,filtering,persistence,response}
```
`shared/filtering` holds the one reusable engine (keyword + filters + AND/OR + sort + paging with the JPA Criteria API, no string-built SQL). Each feature's `service` only lists its allowed fields, keyword fields and default sort.

## Notes

* Table/column names and fields come from the Liferay screenshots (People is a made-up design). When the real schema is known, rename via `@Table` / `@Column(name=...)` in the `model` classes; API names stay the same.
* Not included yet: security/gateway, tests, export, saved filters, performance tuning (indexes for ~83M rows).
* **Not compiled here** (no Maven Central access in the build environment) - run `./mvnw spring-boot:run` and tell me any error.

## Fields per feature (filter / sort / response names)

### Awards - `GET /api/spend-insights/awards`, `GET /api/spend-insights/awards/{id}`

Default sort: totalObligation DESC. Keyword fields: `vehicleKey`, `contractNumber`, `awardId`, `awardingOfficeName`, `fundingOfficeName`, `recipientName`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `awardId` | STRING | `award_id` |
| `contractNumber` | STRING | `contract_number` |
| `contractId` | LONG | `contract_id` |
| `vehicleKey` | STRING | `vehicle_key` |
| `vehicleId` | LONG | `vehicle_id` |
| `totalObligation` | DECIMAL | `total_obligation` |
| `parentRecipientId` | LONG | `parent_recipient_id` |
| `parentRecipientName` | STRING | `parent_recipient_name` |
| `recipientId` | LONG | `recipient_id` |
| `recipientName` | STRING | `recipient_name` |
| `awardingAgencyId` | LONG | `awarding_agency_id` |
| `awardingAgencyName` | STRING | `awarding_agency_name` |
| `fundingAgencyId` | LONG | `funding_agency_id` |
| `fundingAgencyName` | STRING | `funding_agency_name` |
| `awardingOfficeName` | STRING | `awarding_office_name` |
| `fundingOfficeName` | STRING | `funding_office_name` |
| `naics` | STRING | `naics` |
| `psc` | STRING | `psc` |
| `subawardCount` | INTEGER | `subaward_count` |
| `dateSigned` | DATE | `date_signed` |
| `startDate` | DATE | `start_date` |
| `endDate` | DATE | `end_date` |
| `contractTitle` | STRING | `contract_title` |

### Solicitations - `GET /api/spend-insights/solicitations`, `GET /api/spend-insights/solicitations/{id}`

Default sort: responseDueDate DESC. Keyword fields: `title`, `solicitationNumber`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `solicitationNumber` | STRING | `solicitation_number` |
| `title` | STRING | `title` |
| `topOfficeId` | LONG | `top_office_id` |
| `topOfficeName` | STRING | `top_office_name` |
| `postedDate` | DATE | `posted_date` |
| `setAside` | STRING | `set_aside` |
| `solicitationType` | STRING | `solicitation_type` |
| `responseDueDate` | DATETIME | `response_due_date` |
| `naics` | STRING | `naics` |
| `psc` | STRING | `psc` |
| `department` | STRING | `department` |

### Contracts - `GET /api/spend-insights/contracts`, `GET /api/spend-insights/contracts/{id}`

Default sort: totalObligation DESC. Keyword fields: `vehicleKey`, `contractNumber`, `recipientName`, `parentRecipientName`, `awardingAgencyName`, `fundingAgencyName`, `contractTitle`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `contractNumber` | STRING | `contract_number` |
| `contractTitle` | STRING | `contract_title` |
| `vehicleKey` | STRING | `vehicle_key` |
| `vehicleId` | LONG | `vehicle_id` |
| `totalObligation` | DECIMAL | `total_obligation` |
| `recipientId` | LONG | `recipient_id` |
| `recipientName` | STRING | `recipient_name` |
| `parentRecipientId` | LONG | `parent_recipient_id` |
| `parentRecipientName` | STRING | `parent_recipient_name` |
| `awardingAgencyId` | LONG | `awarding_agency_id` |
| `awardingAgencyName` | STRING | `awarding_agency_name` |
| `fundingAgencyId` | LONG | `funding_agency_id` |
| `fundingAgencyName` | STRING | `funding_agency_name` |
| `naics` | STRING | `naics` |
| `psc` | STRING | `psc` |
| `dateSigned` | DATE | `date_signed` |
| `startDate` | DATE | `start_date` |
| `endDate` | DATE | `end_date` |
| `solicitationNumber` | STRING | `solicitation_number` |
| `solicitationId` | LONG | `solicitation_id` |

### Vehicles - `GET /api/spend-insights/vehicles`, `GET /api/spend-insights/vehicles/{id}`

Default sort: contractKey ASC. Keyword fields: `contractTitle`, `fundingAgencyName`, `awardingAgencyName`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `contractKey` | STRING | `contract_key` |
| `contractTitle` | STRING | `contract_title` |
| `totalObligation` | DECIMAL | `total_obligation` |
| `awardingAgencyId` | LONG | `awarding_agency_id` |
| `awardingAgencyName` | STRING | `awarding_agency_name` |
| `fundingAgencyId` | LONG | `funding_agency_id` |
| `fundingAgencyName` | STRING | `funding_agency_name` |
| `ceilingAmount` | DECIMAL | `ceiling_amount` |
| `totalContracts` | INTEGER | `total_contracts` |
| `totalAwards` | INTEGER | `total_awards` |
| `startDate` | DATE | `start_date` |
| `endDate` | DATE | `end_date` |

### Vendors - `GET /api/entities/vendors`, `GET /api/entities/vendors/{id}`

Default sort: recipientName ASC. Keyword fields: `recipientName`, `businessTypeCodes`, `parentRecipientName`, `city`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `recipientName` | STRING | `recipient_name` |
| `parentRecipientId` | LONG | `parent_recipient_id` |
| `parentRecipientName` | STRING | `parent_recipient_name` |
| `businessType` (list in response) | STRING | `business_type` |
| `businessTypeCodes` | STRING | `business_type_codes` |
| `topFivePrimeCustomers` (list in response) | STRING | `top_five_prime_customers` |
| `topFiveCmMarkets` (list in response) | STRING | `top_five_cm_markets` |
| `topFiveNaics` (list in response) | STRING | `top_five_naics` |
| `topFiveContractVehicles` (list in response) | STRING | `top_five_contract_vehicles` |
| `totalAwardsValue` | DECIMAL | `total_awards_value` |
| `lastFyAwardsObligation` | DECIMAL | `last_fy_awards_obligation` |
| `totalSubawardsValue` | DECIMAL | `total_subawards_value` |
| `lastFySubawardsObligation` | DECIMAL | `last_fy_subawards_obligation` |
| `primaryNaics` | STRING | `primary_naics` |
| `city` | STRING | `city` |

### Agencies - `GET /api/entities/agencies`, `GET /api/entities/agencies/{id}`

Default sort: agencyLevel ASC, agencyName ASC. Keyword fields: `agencyName`, `topLevelAgencyName`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `agencyName` | STRING | `agency_name` |
| `acronym` | STRING | `acronym` |
| `agencyLevel` | INTEGER | `agency_level` |
| `parentAgencyId` | LONG | `parent_agency_id` |
| `parentAgencyName` | STRING | `parent_agency_name` |
| `topLevelAgencyName` | STRING | `top_level_agency_name` |
| `cgac` | STRING | `cgac` |
| `description` | STRING | `description` |
| `location` | STRING | `location` |

### Offices - `GET /api/entities/offices`, `GET /api/entities/offices/{id}`

Default sort: agencyLevel ASC, officeName ASC. Keyword fields: `officeName`, `topLevelAgencyName`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `officeName` | STRING | `office_name` |
| `acronym` | STRING | `acronym` |
| `agencyLevel` | INTEGER | `agency_level` |
| `parentAgencyId` | LONG | `parent_agency_id` |
| `parentAgencyName` | STRING | `parent_agency_name` |
| `topLevelAgencyName` | STRING | `top_level_agency_name` |
| `cgac` | STRING | `cgac` |

### People - `GET /api/entities/people`, `GET /api/entities/people/{id}`

Default sort: lastName ASC, firstName ASC. Keyword fields: `firstName`, `lastName`, `email`, `jobTitle`, `officeName`, `agencyName`

| Field (filter / sort / response) | Type | Column |
|---|---|---|
| `firstName` | STRING | `first_name` |
| `lastName` | STRING | `last_name` |
| `jobTitle` | STRING | `job_title` |
| `email` | STRING | `email` |
| `phone` | STRING | `phone` |
| `officeId` | LONG | `office_id` |
| `officeName` | STRING | `office_name` |
| `agencyId` | LONG | `agency_id` |
| `agencyName` | STRING | `agency_name` |
| `city` | STRING | `city` |
| `state` | STRING | `state` |
- Security / token validation: see SECURITY.md (run locally with profile 'local').
