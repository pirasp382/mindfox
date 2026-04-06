package lu.mindfox.getAllEntries;

import static io.restassured.RestAssured.given;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.MediaType;
import lu.mindfox.repositories.UserRepository;
import lu.mindfox.util.TokenManager;

@QuarkusTest
class GetAllEntriesTest {

    @Test
    void testWithoutToken() {
        final var respone = given()
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .when()
                .get("/entry")
                .then()
                .extract()
                .response();
        Assertions.assertThat(respone.statusCode()).isEqualTo(400);
    }

    @Test
    void testInvalidToken() {
        final String token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZ3JvdXBzIjpbInVzZXIiXSwidXNlcm5hbWUiOiJ"
                + "hZG1pbiIsImV4cCI6MTc2NzE3Mzc4NDQzNCwiaWF0IjoxNzY3MDg3Mzg0LCJqdGkiOiI4YTYyMTgyZi0xYzExLTRhYWYtOWI2OS05NzY3NTZmNTMzMW"
                + "IiLCJpc3MiOiJodHRwczovL3F1YXJrdXMuaW8vaXNzdWVyIn0.NnvN60wu77z8x30SWHnx0J4ZubzOMYrqGVwSHjooQ-g";
        final var respone = given()
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer: " + token)
                .when()
                .get("/entry")
                .then()
                .extract()
                .response();
        Assertions.assertThat(respone.statusCode()).isEqualTo(400);
    }

    @Test
    void testOK() {
        final var user = UserRepository.getUserByUsername("admin");
        final String token = TokenManager.createToken(user);
        final var respone = given()
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer: " + token)
                .when()
                .get("/entry?pageSize=5&pageIndex=1&sortValue=ID&sortDirection=DESC")
                .then()
                .extract()
                .response();
        Assertions.assertThat(respone.statusCode()).isEqualTo(200);
    }

}
