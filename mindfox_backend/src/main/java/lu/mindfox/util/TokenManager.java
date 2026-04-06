package lu.mindfox.util;

import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;
import lu.mindfox.dto.Message;
import lu.mindfox.entity.UserEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@ApplicationScoped
public class TokenManager {

    @Inject
    JWTParser parser;

    private static final Logger LOGGER = Logger.getLogger(TokenManager.class.getName());

    private static final String KEY = "-----BEGIN PRIVATE KEY-----\n"
            + "MIIEvAIBADANBgkqhkiG9w0BAQEFAASC..."
            + "-----END PRIVATE KEY-----";

    public static String createToken(final UserEntity user) {
        return Jwt.subject(Long.toString(user.getId()))
                .groups("user")
                .claim("username", user.getUsername())
                .expiresAt(System.currentTimeMillis() + (900 * 1000))
                .signWithSecret(KEY);
    }

    public static String createRefreshToken() {
        return UUID.randomUUID().toString() + UUID.randomUUID();
    }

    public List<Message> validateToken(String token) {
        final List<Message> errorList = new ArrayList<>();
        if (token == null || !token.startsWith("Bearer:")) {
            errorList.add(Message.builder().content("Invalid token format").build());
            return errorList;
        } else {
            token = token.replace("Bearer: ", "");
        }
        try {
            final JsonWebToken jsonWebToken = parser.verify(token, KEY);
            if (jsonWebToken.getExpirationTime() <= System.currentTimeMillis()) {
                errorList.add(Message.builder().content("Token already expired").build());
            }
        } catch (final ParseException parseException) {
            LOGGER.warning("Token validation failed: " + parseException.getMessage());
            errorList.add(Message.builder().content("Token validation failed").build());
        }
        return errorList;
    }

    public JsonWebToken extractToken(final String token) {
        final String tempToken = token.replace("Bearer: ", "");
        try {
            return parser.parseOnly(tempToken);
        } catch (final Exception parseException) {
            LOGGER.warning("Token validation failed: " + parseException.getMessage());
            return null;
        }
    }

    public Long getUserId(final String token) {
        final String tempToken = token.replace("Bearer: ", "");
        try {
            final JsonWebToken jsonWebToken = parser.parseOnly(tempToken);
            return Long.parseLong(jsonWebToken.getSubject());
        } catch (final ParseException parseException) {
            LOGGER.warning("Token validation failed: " + parseException.getMessage());
            return -1L;
        }
    }

    public String getUsername(final String token) {
        final String tempToken = token.replace("Bearer: ", "");
        try {
            final JsonWebToken jsonWebToken = parser.parseOnly(tempToken);
            return jsonWebToken.getClaim("username");
        } catch (final ParseException parseException) {
            LOGGER.warning("Token validation failed: " + parseException.getMessage());
            return null;
        }
    }
}