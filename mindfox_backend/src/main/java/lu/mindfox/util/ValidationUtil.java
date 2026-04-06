package lu.mindfox.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ValidationUtil {

    public static boolean valueIsNull(final Object input) {
        return input == null;
    }

}
