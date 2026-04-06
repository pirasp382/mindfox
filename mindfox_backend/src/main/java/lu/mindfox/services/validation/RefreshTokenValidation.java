package lu.mindfox.services.validation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lu.mindfox.dto.Message;
import lu.mindfox.entity.RefreshTokenEntity;
import lu.mindfox.enums.Severity;

public class RefreshTokenValidation {

    public static List<Message> valdiate(final Optional<RefreshTokenEntity> refreshTokenEntityOptional) {
        final ArrayList<Message> errorlist = new ArrayList<>();
        if (refreshTokenEntityOptional.isEmpty()) {
            errorlist.add(Message.builder()
                    .content("tokes does not exist")
                    .severity(Severity.ERROR)
                    .build());
            return errorlist;
        }
        final var refreshTokenEntity = refreshTokenEntityOptional.get();
        if (isExpired(refreshTokenEntity.getExpiresAt())) {
            errorlist.add(Message.builder()
                    .content("tokes is expired")
                    .severity(Severity.ERROR)
                    .build());
            return errorlist;
        }
        if (refreshTokenEntity.revoked) {
            errorlist.add(Message.builder()
                    .content("tokes is revoked")
                    .severity(Severity.ERROR)
                    .build());
            return errorlist;
        }
        return errorlist;
    }

    private static boolean isExpired(final LocalDateTime dateTime) {
        return dateTime.isBefore(LocalDateTime.now()) || dateTime.isEqual(LocalDateTime.now());
    }
}
