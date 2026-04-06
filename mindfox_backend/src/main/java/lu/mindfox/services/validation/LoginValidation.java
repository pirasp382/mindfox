package lu.mindfox.services.validation;

import java.util.ArrayList;
import java.util.List;

import lombok.experimental.UtilityClass;
import lu.mindfox.dto.LoginInputDto;
import lu.mindfox.dto.Message;
import lu.mindfox.enums.Severity;
import lu.mindfox.repositories.UserRepository;
import lu.mindfox.util.Hasher;
import lu.mindfox.util.ValidationUtil;

@UtilityClass
public class LoginValidation {

    public static List<Message> validate(final LoginInputDto inputDto) {
        final ArrayList<Message> errorlist = new ArrayList<>();
        if (ValidationUtil.valueIsNull(inputDto)) {
            errorlist.add(Message.builder().content("InputDto is null").severity(Severity.ERROR).build());
            return errorlist;
        }
        if (ValidationUtil.valueIsNull(inputDto.getUsername())) {
            errorlist.add(Message.builder().content("Username is null").severity(Severity.ERROR).build());
        }
        if (ValidationUtil.valueIsNull(inputDto.getPassword())) {
            errorlist.add(Message.builder().content("Password is null").severity(Severity.ERROR).build());
        }
        if (inputDto.getUsername() != null && !UserRepository.usernameExists(inputDto.getUsername())) {
            errorlist.add(
                    Message.builder().content("username or password does not exists").severity(Severity.ERROR).build());
        }
        if (errorlist.isEmpty() && wrongCredentials(inputDto.getUsername(), inputDto.getPassword())) {
            errorlist.add(Message.builder().content("wrong credentials").severity(Severity.ERROR).build());
        }
        return errorlist;
    }

    private static Boolean wrongCredentials(final String username, final String password) {
        final String hashedPassword = UserRepository.getPasswordOfUsername(username);
        return !Hasher.validatePassword(password, hashedPassword);
    }

}
