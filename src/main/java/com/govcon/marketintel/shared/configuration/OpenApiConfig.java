package com.govcon.marketintel.shared.configuration;

import com.govcon.marketintel.shared.filtering.FilterOperator;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.BooleanSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.QueryParameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI cannot send "indexed" parameters from an array-of-objects field (it sends one JSON string,
 * which the API rejects). So for list endpoints we replace that field by plain, testable inputs
 * filters[0].field / .operator / .value / .enabled and the same for filters[1].
 * Real clients can add filters[2], filters[3] ... in the URL.
 */
@Configuration
public class OpenApiConfig {

    private static final int CLAUSES_SHOWN_IN_SWAGGER = 2;

    /** Adds the Authorize button: paste the Bearer token (without the word Bearer). */
    @Bean
    OpenAPI marketIntelOpenApi() {
        return new OpenAPI()
                .info(new Info().title("GovCon360 Market Intel API").version("v1"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    OperationCustomizer indexedFilterParameters() {
        return (operation, handlerMethod) -> {
            List<Parameter> current = operation.getParameters();
            if (current == null || current.stream().noneMatch(p -> "keyword".equals(p.getName()))) {
                return operation; // not a list endpoint
            }
            List<Parameter> params = new ArrayList<>(current);
            params.removeIf(p -> "filters".equals(p.getName()));
            List<String> operators = Arrays.stream(FilterOperator.values()).map(Enum::name).toList();
            for (int i = 0; i < CLAUSES_SHOWN_IN_SWAGGER; i++) {
                String n = "filters[" + i + "].";
                params.add(new QueryParameter().name(n + "field").required(false).schema(new StringSchema())
                        .description("Filter " + (i + 1) + ": field name (see the field list in this endpoint's description)"));
                StringSchema op = new StringSchema();
                op.setEnum(operators);
                params.add(new QueryParameter().name(n + "operator").required(false).schema(op)
                        .description("Filter " + (i + 1) + ": operator (must suit the field type)"));
                params.add(new QueryParameter().name(n + "value").required(false).schema(new StringSchema())
                        .description("Filter " + (i + 1) + ": value (IN = comma separated, dates = yyyy-MM-dd)"));
                BooleanSchema enabled = new BooleanSchema();
                enabled.setDefault(true);
                params.add(new QueryParameter().name(n + "enabled").required(false).schema(enabled)
                        .description("Filter " + (i + 1) + ": the 'Use' checkbox. false = clause ignored"));
            }
            operation.setParameters(params);
            return operation;
        };
    }
}
