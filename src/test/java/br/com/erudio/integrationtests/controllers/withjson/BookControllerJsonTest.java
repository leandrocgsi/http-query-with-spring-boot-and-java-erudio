package br.com.erudio.integrationtests.controllers.withjson;

import br.com.erudio.config.TestConfigs;
import br.com.erudio.integrationtests.dto.BookFilterDTO;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class BookControllerJsonTest extends AbstractIntegrationTest {

    private static final BookFilterDTO FILTER =
        new BookFilterDTO("martin", null, 80.0, 100.0);

    private static final String[] EXPECTED_TITLES =
        {"Clean Architecture", "Patterns of Enterprise Application Architecture"};

    @Test
    void searchWithGetTest() {
        books()
            .queryParam("author", FILTER.author())
            .queryParam("minPrice", FILTER.minPrice())
            .queryParam("maxPrice", FILTER.maxPrice())
            .when()
            .get()
            .then()
            .statusCode(200)
            .body("title", contains(EXPECTED_TITLES));
    }

    @Test
    void searchWithPostTest() {
        books()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(FILTER)
            .when()
            .post("search")
            .then()
            .statusCode(200)
            .body("title", contains(EXPECTED_TITLES));
    }

    @Test
    void searchWithQueryTest() {
        books()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(FILTER)
            .when()
            .request("QUERY")
            .then()
            .statusCode(200)
            .body("title", contains(EXPECTED_TITLES));
    }

    @Test
    void queryWithoutContentTypeIsNotAccepted() {
        books()
            .noContentType()
            .body("{}".getBytes())
            .when()
            .request("QUERY")
            .then()
            .statusCode(415)
            .header("Accept-Query", equalTo(MediaType.APPLICATION_JSON_VALUE));
    }

    @Test
    void queryWithNegativePriceReturnsBadRequest() {
        books()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(new BookFilterDTO(null, null, -1.0, null))
            .when()
            .request("QUERY")
            .then()
            .statusCode(400)
            .body("errors", hasKey("minPrice"));
    }

    @Test
    void queryWithInvalidPriceRangeReturnsBadRequest() {
        books()
            .contentType(MediaType.APPLICATION_JSON_VALUE)
            .body(new BookFilterDTO(null, null, 100.0, 50.0))
            .when()
            .request("QUERY")
            .then()
            .statusCode(400)
            .body("message", containsString("minimum price"));
    }

    @Test
    void optionsAdvertisesQuery() {
        books()
            .when()
            .options()
            .then()
            .statusCode(200)
            .header("Allow", containsString("QUERY"))
            .header("Accept-Query", equalTo(MediaType.APPLICATION_JSON_VALUE));
    }

    @Test
    void findByUnknownIdReturnsNotFound() {
        books()
            .when()
            .get("999")
            .then()
            .statusCode(404);
    }

    private static RequestSpecification books() {
        return given()
            .port(TestConfigs.SERVER_PORT)
            .basePath("/api/book/v1");
    }
}
