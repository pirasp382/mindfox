package lu.mindfox.repositories;

import java.util.Map;
import java.util.Optional;

import lu.mindfox.entity.RefreshTokenEntity;
import lu.mindfox.entity.UserEntity;

public class RefreshTokenRepository {

    public static void invokeAllUserRefreshToken(final UserEntity user) {
        RefreshTokenEntity.update("update refresh_token r set r.revoked = true where r.user =: userParam",
                Map.of("userParam", user));
    }

    public static Optional<RefreshTokenEntity> getRefreshTokenByValue(final String token) {
        return Optional.ofNullable(
                RefreshTokenEntity.find("select r from refresh_token r where r.token =: tokenParam",
                        Map.of("tokenParam", token))
                        .firstResult());
    }

}
