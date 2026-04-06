package lu.mindfox.repositories;

import java.util.Map;
import java.util.Optional;

import lu.mindfox.entity.EntryEntity;
import lu.mindfox.entity.UserEntity;

public class EntryRepository {

    public static Optional<EntryEntity> getEntryByIdAndUser(final UserEntity user, final Long id) {
        return Optional.ofNullable(EntryEntity.find(
                "select e from entry e where e.user =: userParam and e.id =: idParam",
                Map.of("userParam", user, "idParam", id)).firstResult());
    }
}
