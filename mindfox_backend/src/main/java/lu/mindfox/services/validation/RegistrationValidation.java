package lu.mindfox.services.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.experimental.UtilityClass;
import lu.mindfox.dto.Message;
import lu.mindfox.dto.RegisterDto;
import lu.mindfox.enums.Severity;
import lu.mindfox.repositories.UserRepository;
import lu.mindfox.util.ValidationUtil;

@UtilityClass
public class RegistrationValidation {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9_-]+)*@" +
                    "[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?" +
                    "(?:\\.[A-Za-z]{2,})+$");

    public List<Message> validate(final RegisterDto input) {
        ArrayList<Message> errorlist = new ArrayList<>();
        if (ValidationUtil.valueIsNull(input)) {
            errorlist.add(
                    Message.builder()
                            .content("RegistrationDto is null")
                            .severity(Severity.ERROR)
                            .build());
            return errorlist;
        }
        if (ValidationUtil.valueIsNull(input.getUsername())) {
            errorlist.add(
                    Message.builder()
                            .content("Username is null")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (ValidationUtil.valueIsNull(input.getPassword())) {
            errorlist.add(
                    Message.builder()
                            .content("Password is null")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (ValidationUtil.valueIsNull(input.getRepeatPassword())) {
            errorlist.add(
                    Message.builder()
                            .content("RepeatPassword is null")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getUsername()) && UserRepository.usernameExists(input.getUsername())) {
            errorlist.add(
                    Message.builder()
                            .content("Username already exists")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getUsername()) && usernameIsTooShort(input.getUsername())) {
            errorlist.add(
                    Message.builder()
                            .content("username is too short")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getPassword()) && passwordHasWrongFormat(input.getPassword())) {
            errorlist.add(
                    Message.builder()
                            .content("Password is in wrong format")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getRepeatPassword())
                && passwordHasWrongFormat(input.getRepeatPassword())) {
            errorlist.add(
                    Message.builder()
                            .content("RepeatPassword is in wrong format")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getPassword()) && !ValidationUtil.valueIsNull(input.getRepeatPassword())
                && !passwordHasWrongFormat(input.getPassword()) && !passwordHasWrongFormat(input.getRepeatPassword())
                && passwordDontMatch(input.getPassword(), input.getRepeatPassword())) {
            errorlist.add(
                    Message.builder()
                            .content("Password does not match")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (ValidationUtil.valueIsNull(input.getEmail())) {
            errorlist.add(
                    Message.builder()
                            .content("email is null")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getEmail()) && UserRepository.emailExists(input.getEmail())) {
            errorlist.add(
                    Message.builder()
                            .content("Email already exists")
                            .severity(Severity.ERROR)
                            .build());
        }
        if (!ValidationUtil.valueIsNull(input.getEmail()) && validateEMailAddressFormat(input.getEmail())) {
            errorlist.add(
                    Message.builder()
                            .content("Emailformat is incorrect")
                            .severity(Severity.ERROR)
                            .build());
        }
        return errorlist;
    }

    private static Boolean usernameIsTooShort(final String username) {
        return username.length() < 3;
    }

    private static boolean validateEMailAddressFormat(final String email) {
        return !EMAIL_PATTERN.matcher(email).matches();
    }

    private static boolean passwordHasWrongFormat(final String password) {
        final Pattern uppercase = Pattern.compile("[A-Z]+");
        final Pattern lowercase = Pattern.compile("[a-z]+");
        final Pattern digit = Pattern.compile("\\d+");
        final Pattern specialCharacter = Pattern.compile("[^\\w\\s]+");
        final Matcher lowercaseMatcher = lowercase.matcher(password);
        final Matcher uppercaseMatcher = uppercase.matcher(password);
        final Matcher digitMatcher = digit.matcher(password);
        final Matcher spechialMatcher = specialCharacter.matcher(password);
        return !(lowercaseMatcher.find()
                && uppercaseMatcher.find()
                && digitMatcher.find()
                && spechialMatcher.find()
                && password.length() >= 6);
    }

    private static boolean passwordDontMatch(final String password, final String confirmedPassword) {
        return !password.equals(confirmedPassword);
    }

}
