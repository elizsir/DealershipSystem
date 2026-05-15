package ru.elizsir.converters;

import java.util.UUID;

public class UUIDConverter {
    public static UUID fromString(String uuidString){
        if (uuidString == null) {
            return UUID.randomUUID();
        }

        if (uuidString.contains("-")) {
            return UUID.fromString(uuidString);
        }

        String formatted = uuidString.replaceFirst(
                "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                "$1-$2-$3-$4-$5"
        );
        return UUID.fromString(formatted);
    }
}