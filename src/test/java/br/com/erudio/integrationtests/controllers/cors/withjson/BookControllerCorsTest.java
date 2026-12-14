package br.com.erudio.integrationtests.controllers.cors.withjson;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class BookControllerCorsTest extends AbstractIntegrationTest {

    @Test
    void preflightForQueryFromAllowedOrigin() {
        given()
            .port(TestConfigs.SERVER_PORT)
            .basePath("/api/book/v1")
            .header(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_LOCAL)
            .header(TestConfigs.HEADER_PARAM_REQUEST_METHOD, "QUERY")
            .when()
            .options()
            .then()
            .statusCode(200)
            .header("Access-Control-Allow-Methods", containsString("QUERY"));
    }

    @Test
    void preflightForQueryFromDisallowedOrigin() {
        given()
            .port(TestConfigs.SERVER_PORT)
            .basePath("/api/book/v1")
            .header(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_SEMERU)
            .header(TestConfigs.HEADER_PARAM_REQUEST_METHOD, "QUERY")
            .when()
            .options()
            .then()
            .statusCode(403);
    }
}
