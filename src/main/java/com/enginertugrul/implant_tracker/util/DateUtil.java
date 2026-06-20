package com.enginertugrul.implant_tracker.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 *<p>Date formatting and holiday lookup helpers for UI presentation and scheduling logic.
 * Centralizes {@link DateTimeFormatter} patterns and a fixed set of national holidays so
 * controllers can format {@code LocalDate}, {@code LocalDateTime}, and {@code YearMonth}
 * consistently and apply the same holiday rules.
 *
 * @implNote Holiday data is an immutable {@code Map} keyed by {@code MonthDay} and the
 * logic treats Sundays as holidays in addition to the configured national dates.
 */
public class DateUtil {


    private final static Map<MonthDay,String> nationalHolidays = Map.of(
            MonthDay.of(1,1),"Yılbaşı",
            MonthDay.of(4,23),"Ulusal Egemenlik ve Çocuk Bayramı",
            MonthDay.of(5,1),"İşçi Bayramı",
            MonthDay.of(5,19), "Atatürk'ü Anma, Gençlik ve Spor Bayramı",
            MonthDay.of(7,15), "Milli Birlik ve Demokrasi Günü",
            MonthDay.of(8,30),"Zafer Bayramı",
            MonthDay.of(10,29),"Cumhuriyet Bayramı");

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

    public static boolean isHoliday(LocalDate date) {
        return nationalHolidays.containsKey(MonthDay.from(date)) || date.getDayOfWeek() == DayOfWeek.SUNDAY ;
    }

    public static String getHoliday(LocalDate date) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "Pazar Günü";
        } else {
          return nationalHolidays.get(MonthDay.from(date));
        }
    }

}
