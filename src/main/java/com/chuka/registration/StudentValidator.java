package com.chuka.registration;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Checks the form values. Pure Java: no screen and no database. */
public final class StudentValidator {

    /** Registration number such as EB3/80595/24. */
    public static final Pattern REG_NO = Pattern.compile("^[A-Z]{2}\\d/\\d{4,6}/\\d{2}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z'\\-]*(\\s+[A-Za-z][A-Za-z'\\-]*)+$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^(\\+254|0)[17]\\d{8}$");
    private static final int MINIMUM_AGE = 15;

    private StudentValidator() {
    }

    /**
     * Validates every field of the form.
     *
     * @param regNo     registration number (any case)
     * @param fullName  full name
     * @param email     email address
     * @param phone     phone number (spaces allowed)
     * @param dob       date of birth, or null if not chosen
     * @param gender    MALE or FEMALE, or null if not chosen
     * @param programme chosen programme, or null
     * @param year      chosen year of study, or null
     * @param terms     whether the confirmation box is ticked
     * @param today     today's date (a parameter so it can be tested)
     * @return a map of field key to message; empty when everything is valid.
     *         Keys: regNo, fullName, email, phone, dob, gender, programme, year, terms
     */
    public static Map<String, String> validate(String regNo, String fullName, String email, String phone,
                                               LocalDate dob, String gender, String programme,
                                               Integer year, boolean terms, LocalDate today) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (!matches(REG_NO, regNo == null ? null : regNo.trim().toUpperCase())) {
            errors.put("regNo", "Registration number must look like EB3/80595/24.");
        }
        if (!matches(NAME, fullName == null ? null : fullName.trim())) {
            errors.put("fullName", "Enter at least two names, using letters only.");
        }
        if (!matches(EMAIL, email == null ? null : email.trim())) {
            errors.put("email", "Enter a valid email address, e.g. name@example.com.");
        }
        if (!matches(PHONE, phone == null ? null : phone.replace(" ", ""))) {
            errors.put("phone", "Phone must look like 0712345678 or +254712345678.");
        }
        if (dob == null) {
            errors.put("dob", "Choose your date of birth.");
        } else if (dob.isAfter(today)) {
            errors.put("dob", "Date of birth cannot be in the future.");
        } else if (dob.isAfter(today.minusYears(MINIMUM_AGE))) {
            errors.put("dob", "You must be at least " + MINIMUM_AGE + " years old.");
        }
        if (gender == null || gender.isBlank()) {
            errors.put("gender", "Choose a gender.");
        }
        if (programme == null || programme.isBlank()) {
            errors.put("programme", "Choose a programme.");
        }
        if (year == null) {
            errors.put("year", "Choose your year of study.");
        }
        if (!terms) {
            errors.put("terms", "Tick the box to confirm the details are correct.");
        }
        return errors;
    }

    private static boolean matches(Pattern pattern, String text) {
        return text != null && pattern.matcher(text).matches();
    }
}
