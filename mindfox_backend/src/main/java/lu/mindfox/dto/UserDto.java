package lu.mindfox.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserDto {

    @Schema(description = "username", implementation = String.class)
    private String surname;
    private String firstname;
    private String username;
    private String avatarUrl;
    private String token;
    private String refreshToken;
    private List<Message> messages;
}
