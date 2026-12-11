package com.chuka.registration;

import java.time.LocalDate;

/**
 * One registered student (one row of the students table).
 *
 * @param id          student_id (0 before it is saved)
 * @param regNo       registration number, e.g. EB3/80595/24
 * @param fullName    full name
 * @param email       email address
 * @param phone       phone number
 * @param dateOfBirth date of birth
 * @param gender      MALE or FEMALE
 * @param programme   degree programme
 * @param yearOfStudy year of study (1 to 6)
 * @param residence   where the student lives (may be empty)
 */
public record Student(int id, String regNo, String fullName, String email, String phone,
                      LocalDate dateOfBirth, String gender, String programme,
                      int yearOfStudy, String residence) {
}
