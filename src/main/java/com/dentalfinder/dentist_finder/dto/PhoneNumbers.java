package com.dentalfinder.dentist_finder.dto;

// People type phone numbers as (617) 555-0100 or 617-555-0100; only the digits are stored
final class PhoneNumbers {

    static final String PATTERN = "^\\+?[0-9]{7,15}$";
    static final String MESSAGE = "Enter a valid phone number, for example 617-555-0100";

    private PhoneNumbers() {
    }

    static String normalize(String phone) {
        return phone == null ? null : phone.replaceAll("[\\s().-]", "");
    }
}
