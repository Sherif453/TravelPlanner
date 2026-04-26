package com.example.travelplanner.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class Validation {

    // Email: simple + reliable (allows .com, .net, .edu, subdomains, etc.)
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    // Password: min 8 chars, at least 1 letter and 1 number
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$");
    private static final DateTimeFormatter TRIP_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidTripDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return false;
        }

        try {
            LocalDate.parse(date.trim(), TRIP_DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }

    public static boolean isEndDateOnOrAfterStartDate(String start, String end) {
        if (!isValidTripDate(start) || !isValidTripDate(end)) {
            return false;
        }

        LocalDate startDate = LocalDate.parse(start.trim(), TRIP_DATE_FORMATTER);
        LocalDate endDate = LocalDate.parse(end.trim(), TRIP_DATE_FORMATTER);
        return !endDate.isBefore(startDate);
    }
}
