package be.kdg.konnectandgo.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TimeFormatter {

    private static final DateTimeFormatter TIME     = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("EEE HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("d MMM HH:mm", Locale.ENGLISH);

    private TimeFormatter() {}

    public static String format(LocalDateTime dateTime) {
        LocalDate today = LocalDate.now();
        LocalDate date  = dateTime.toLocalDate();

        if (date.equals(today)) {
            return dateTime.format(TIME);
        } else if (date.equals(today.minusDays(1))) {
            return "Yesterday " + dateTime.format(TIME);
        } else if (date.isAfter(today.minusDays(7))) {
            return dateTime.format(DAY_TIME);
        } else {
            return dateTime.format(DATE_TIME);
        }
    }
}
