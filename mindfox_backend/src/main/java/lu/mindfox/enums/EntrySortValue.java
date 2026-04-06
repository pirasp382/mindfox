package lu.mindfox.enums;

import java.util.Arrays;

import io.quarkus.panache.common.Sort;
import io.quarkus.panache.common.Sort.Direction;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EntrySortValue {
    ID("id"),
    TITLE("title"),
    CREATED_DATE_TIME("createdDateTime");

    private String value;

    public static EntrySortValue from(final String enumString) {
        return Arrays.stream(EntrySortValue.values())
                .filter(item -> item.name().equalsIgnoreCase(enumString))
                .findFirst()
                .orElse(ID);
    }

    public Sort toPanacheSort(final String sortDirection) {
        final var direction = SortDirection.from(sortDirection) == SortDirection.ASC ? Direction.Ascending
                : Direction.Descending;
        return Sort.by(this.value, direction);
    }

}
