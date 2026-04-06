package lu.mindfox.enums;

import java.util.Arrays;

public enum SortDirection {
    ASC,
    DESC;

    public static SortDirection from(final String enumString) {
        return Arrays.stream(SortDirection.values())
                .filter(item -> item.name().equalsIgnoreCase(enumString))
                .findFirst()
                .orElse(ASC);
    }
}
