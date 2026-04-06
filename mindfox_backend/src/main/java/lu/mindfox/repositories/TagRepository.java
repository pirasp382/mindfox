package lu.mindfox.repositories;

import java.util.Map;
import java.util.Optional;

import lu.mindfox.entity.TagEntity;

public class TagRepository {

    public static Boolean tagExistst(final String tagTitle) {
        return TagEntity.find("select t from tag t where t.title =: tagParam",
                Map.of("tagParam", tagTitle))
                .firstResultOptional()
                .isPresent();
    }

    public static Optional<TagEntity> getTagByTitle(final String title) {
        return TagEntity.find("select t from tag t where t.title =: tagParam", Map.of("tagParam", title))
                .firstResultOptional();
    }
}
