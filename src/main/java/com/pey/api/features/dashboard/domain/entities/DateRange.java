package com.pey.api.features.dashboard.domain.entities;

import com.pey.api.features.dashboard.domain.exceptions.InvalidDashboardQueryException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public record DateRange(LocalDate from, LocalDate to) {

    public static final int DEFAULT_DAYS = 7;
    public static final int MAX_DAYS = 92;

    public static DateRange of(String from, String to, LocalDate today) {
        LocalDate end = isBlank(to) ? today : parse(to);
        LocalDate start = isBlank(from) ? end.minusDays(DEFAULT_DAYS - 1L) : parse(from);
        if (start.isAfter(end)) {
            throw new InvalidDashboardQueryException("La fecha 'from' no puede ser posterior a 'to'");
        }
        if (ChronoUnit.DAYS.between(start, end) + 1 > MAX_DAYS) {
            throw new InvalidDashboardQueryException("El rango no puede ser mayor a " + MAX_DAYS + " días");
        }
        return new DateRange(start, end);
    }

    private static LocalDate parse(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidDashboardQueryException("Las fechas deben tener formato AAAA-MM-DD");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
