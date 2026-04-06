package lu.mindfox.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class RegisterDto {
    private String firstname;
    private String surname;
    private String username;
    private String password;
    private String repeatPassword;
    private String email;
    private String local;
    private String timezone;
}
