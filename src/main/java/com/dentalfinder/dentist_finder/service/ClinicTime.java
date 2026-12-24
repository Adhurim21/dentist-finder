package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Dentist;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Slot times are the clinic's wall-clock time, so "now" has to be read in the clinic's own time zone.
// States split over two zones use the one most of their people live in.
public final class ClinicTime {

    // The furthest ahead of all the zones below
    private static final ZoneId EASTERN = ZoneId.of("America/New_York");

    private static final Map<String, ZoneId> ZONES = new HashMap<>();

    static {
        add("America/New_York", "CT", "Connecticut");
        add("America/New_York", "DE", "Delaware");
        add("America/New_York", "DC", "District of Columbia");
        add("America/New_York", "FL", "Florida");
        add("America/New_York", "GA", "Georgia");
        add("America/New_York", "IN", "Indiana");
        add("America/New_York", "KY", "Kentucky");
        add("America/New_York", "ME", "Maine");
        add("America/New_York", "MD", "Maryland");
        add("America/New_York", "MA", "Massachusetts");
        add("America/New_York", "MI", "Michigan");
        add("America/New_York", "NH", "New Hampshire");
        add("America/New_York", "NJ", "New Jersey");
        add("America/New_York", "NY", "New York");
        add("America/New_York", "NC", "North Carolina");
        add("America/New_York", "OH", "Ohio");
        add("America/New_York", "PA", "Pennsylvania");
        add("America/New_York", "RI", "Rhode Island");
        add("America/New_York", "SC", "South Carolina");
        add("America/New_York", "VT", "Vermont");
        add("America/New_York", "VA", "Virginia");
        add("America/New_York", "WV", "West Virginia");
        add("America/Chicago", "AL", "Alabama");
        add("America/Chicago", "AR", "Arkansas");
        add("America/Chicago", "IL", "Illinois");
        add("America/Chicago", "IA", "Iowa");
        add("America/Chicago", "KS", "Kansas");
        add("America/Chicago", "LA", "Louisiana");
        add("America/Chicago", "MN", "Minnesota");
        add("America/Chicago", "MS", "Mississippi");
        add("America/Chicago", "MO", "Missouri");
        add("America/Chicago", "NE", "Nebraska");
        add("America/Chicago", "ND", "North Dakota");
        add("America/Chicago", "OK", "Oklahoma");
        add("America/Chicago", "SD", "South Dakota");
        add("America/Chicago", "TN", "Tennessee");
        add("America/Chicago", "TX", "Texas");
        add("America/Chicago", "WI", "Wisconsin");
        add("America/Denver", "CO", "Colorado");
        add("America/Denver", "ID", "Idaho");
        add("America/Denver", "MT", "Montana");
        add("America/Denver", "NM", "New Mexico");
        add("America/Denver", "UT", "Utah");
        add("America/Denver", "WY", "Wyoming");
        add("America/Phoenix", "AZ", "Arizona");
        add("America/Los_Angeles", "CA", "California");
        add("America/Los_Angeles", "NV", "Nevada");
        add("America/Los_Angeles", "OR", "Oregon");
        add("America/Los_Angeles", "WA", "Washington");
        add("America/Anchorage", "AK", "Alaska");
        add("Pacific/Honolulu", "HI", "Hawaii");
    }

    private ClinicTime() {
    }

    private static void add(String zone, String code, String name) {
        ZONES.put(code, ZoneId.of(zone));
        ZONES.put(name.toUpperCase(Locale.ROOT), ZoneId.of(zone));
    }

    private static String key(String state) {
        return state == null ? "" : state.strip().toUpperCase(Locale.ROOT);
    }

    public static boolean isKnownState(String state) {
        return ZONES.containsKey(key(state));
    }

    // Accepts "NY" or "New York"; an unknown state falls back to the server's zone
    public static ZoneId zoneOf(Dentist dentist) {
        return ZONES.getOrDefault(key(dentist.getState()), ZoneId.systemDefault());
    }

    public static LocalDateTime now(Dentist dentist) {
        return LocalDateTime.now(zoneOf(dentist));
    }

    // No clinic's clock is later than this
    public static LocalDateTime latestNow() {
        return LocalDateTime.now(EASTERN);
    }
}
