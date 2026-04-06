package lu.mindfox.login;

import static io.restassured.RestAssured.given;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.MediaType;
import lu.mindfox.dto.LoginInputDto;
import lu.mindfox.dto.TestcaseDto;

@QuarkusTest
class LoginTest {

    private static final String PATH = "src/test/java/lu/mindfox/login/resource";
    private static final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest(name = "Login Test mit Datei: {0}")
    @MethodSource("inputFiles")
    void testLoginFromFile(Path inputFile) {
        testen(inputFile);
    }

    static Stream<String> inputFiles() {
        return Stream.of(new File(PATH, "input").listFiles())
                .filter(File::isFile)
                .map(File::getName);
    }

    private static LoginInputDto readLoginFile(final String path) {
        try {
            return mapper.readValue(Files.readString(Path.of(PATH, "input", path)), LoginInputDto.class);
        } catch (IOException e) {
            return LoginInputDto.builder().build();
        }
    }

    private static TestcaseDto readTestcaseFile(final String path) {
        try {
            return mapper.readValue(Files.readString(Path.of(PATH, "expected", path)), TestcaseDto.class);
        } catch (IOException e) {
            return TestcaseDto.builder().build();
        }
    }

    private void testen(final Path input) {
        final var inputDTO = readLoginFile(input.toString());
        final var testcase = readTestcaseFile(input.toString());
        final var response = given()
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(inputDTO)
                .when()
                .post("/user/login")
                .then()
                .extract()
                .response();
        Assertions.assertThat(response.statusCode()).as("Statuscode für Testdatei %s", input.getFileName())
                .isEqualTo(testcase.getStatuscode());
    }
}
