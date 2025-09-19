package com.avalansheee.patient_reminder_logger.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateUtil {

    public static LocalDate addDays(LocalDate date, int days) {
        return date.plusDays(days);
    }

    public static String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    public static String formatDateTime(LocalDateTime date) {
        return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy   HH:mm:ss"));
    }

    public static String formatDateWithText(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("d MMMM yyyy EEEE"));
    }

    public static String formatMonthYearForTurkish(YearMonth yearMonth) {
        return yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("tr")));
    }


}
