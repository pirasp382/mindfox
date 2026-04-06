package lu.mindfox.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoginInputDto {

    @Schema(description = "The username of the user", implementation = String.class, examples = {
            "max.mustermann" }, required = true)
    private String username;

    @Schema(description = "The password of the user", implementation = String.class, examples = {
            "max.mustermann" }, required = true)
    private String password;
}
