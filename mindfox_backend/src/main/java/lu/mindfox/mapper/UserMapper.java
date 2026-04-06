package lu.mindfox.mapper;

import lombok.experimental.UtilityClass;
import lu.mindfox.dto.RegisterDto;
import lu.mindfox.dto.UserDto;
import lu.mindfox.entity.UserEntity;
import lu.mindfox.util.Hasher;

@UtilityClass
public class UserMapper {

    public static UserEntity mapToUser(final RegisterDto input) {
        final String hashedPassword = Hasher.hashpassword(input.getPassword());
        return UserEntity.builder()
                .username(input.getUsername())
                .email(input.getEmail())
                .password(input.getPassword())
                .passwordHash(hashedPassword)
                .firstname(input.getFirstname())
                .surname(input.getSurname())
                .locale(input.getLocal())
                .timezone(input.getTimezone())
                .build();
    }

    public static UserDto mapToUserDto(final UserEntity input, final String token, final String refreshToken) {
        return UserDto.builder()
                .username(input.getUsername())
                .surname(input.getSurname())
                .firstname(input.getFirstname())
                .token(token)
                .refreshToken(refreshToken)
                .build();
    }

}