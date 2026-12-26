package com.opencart.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.UUID;

import com.opencart.exceptions.TestDataException;

/**
 * Generates randomized test data (unique emails, names, passwords, numbers, and dates).
 */
public class RandomDataCreator {

    private static final String PASS_LIST = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
    private static final String NAME_LIST = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUM_LIST = "123456789";
    private static final String CHAR_LIST = "abcdefghijklmnopqrstuvwxyz";
    private static final Random RANDOM = new Random();

    private static final String[] FIRST_NAMES = {
        "Eileen", "Lawrence", "Nataly", "Amir", "Lola", "Gustavo", "Veda", "Gabriel",
        "Hallie", "Erik", "Scarlett", "Maximilian", "Everly", "Zechariah", "Mckenzie", "Bryan",
        "Tessa", "Kamdyn", "Chelsea", "Peter", "Anna", "Jadiel", "Murphy", "Royal",
        "Braelynn", "Bo", "Bexley", "Rohan", "Haylee", "Gary", "Elise", "Santino",
        "Cara", "Alonso", "Theodora", "Raphael", "Elle", "Henry", "Morgan", "Darius",
        "Madilyn", "Wesley", "Alora", "Porter", "Karter", "Kiaan", "Davina", "Willie",
        "Julie", "Wilson", "Lexie", "Yousef", "Nayeli", "Arlo", "Kamila", "Reuben"
    };

    private static final String[] LAST_NAMES = {
        "Hess", "Booker", "Patterson", "Watkins", "Mathis", "Sheppard", "Nguyen", "Wolfe",
        "Pacheco", "Lee", "Waters", "Nelson", "Lynn", "McCoy", "Jacobs", "Garrett",
        "Vu", "Allison", "Hudson", "Ortiz", "Mays", "Leal", "Chandler", "Newton",
        "Marsh", "Conrad", "Browning", "David", "Calhoun", "Duncan", "Clements", "Buckley",
        "Cobb", "Graves", "Rodriguez", "Ryan", "Summers", "Bates", "Ross", "Carey",
        "Moss", "Moses", "McCall", "Richard", "Travis", "Cameron", "Horn", "Best"
    };

    public static String getString(int length) {
        StringBuilder randStr = new StringBuilder();
        for (int i = 0; i < length; i++) {
            randStr.append(NAME_LIST.charAt(RANDOM.nextInt(NAME_LIST.length())));
        }
        return randStr.toString();
    }

    public static String getPassword(int length) {
        StringBuilder randStr = new StringBuilder();
        for (int i = 0; i < length; i++) {
            randStr.append(PASS_LIST.charAt(RANDOM.nextInt(PASS_LIST.length())));
        }
        return "A@" + randStr;
    }

    public static String getNumber(int length) {
        StringBuilder randStr = new StringBuilder();
        for (int i = 0; i < length; i++) {
            randStr.append(NUM_LIST.charAt(RANDOM.nextInt(NUM_LIST.length())));
        }
        return randStr.toString();
    }

    public static String getDate(int noOfDaysFromToday, String dateFormat) {
        if (dateFormat == null || dateFormat.isEmpty()) {
            dateFormat = "MM/dd/yyyy";
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DATE, noOfDaysFromToday);
        return new SimpleDateFormat(dateFormat).format(cal.getTime());
    }

    public static String getDate(int noOfDaysFromToday) {
        return getDate(noOfDaysFromToday, "MM/dd/yyyy");
    }

    public static String getTodaysDate() {
        return getDate(0, "MM/dd/yyyy");
    }

    public static String getDate(String baseDate, int noOfDays) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        try {
            Date date = sdf.parse(baseDate);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.DAY_OF_MONTH, noOfDays);
            return sdf.format(cal.getTime());
        } catch (ParseException e) {
            throw new TestDataException("Invalid base date format: '" + baseDate + "'", e);
        }
    }

    public static String getMailId(String domain) {
        String safeDomain = (domain == null || domain.isBlank()) ? "example.com" : domain.trim();
        StringBuilder prefix = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            prefix.append(CHAR_LIST.charAt(RANDOM.nextInt(CHAR_LIST.length())));
        }
        return prefix + "_" + System.currentTimeMillis() + "@" + safeDomain;
    }

    public static String getUniqueEmail(String prefix) {
        String safePrefix = (prefix == null || prefix.isBlank()) ? "ocuser" : prefix.trim();
        String shortUuid = UUID.randomUUID().toString().substring(0, 8);
        return safePrefix + "_" + shortUuid + "@example.com";
    }

    public static String getWebSiteURL(int length) {
        return "www." + getString(length) + ".com";
    }

    public static int getNumberBetween(int min, int max) {
        return RANDOM.nextInt((max - min) + 1) + min;
    }

    public static String getDecimalNumber(int length, int decimalDigits) {
        return getNumber(length) + "." + getNumber(decimalDigits);
    }

    public static String getDecimalNumber(int from, int to, int decimalDigits) {
        return getNumberBetween(from, to) + "." + getNumber(decimalDigits);
    }

    public static String getWords(int count) {
        StringBuilder data = new StringBuilder();
        for (int i = 0; i < count; i++) {
            data.append(getString(getNumberBetween(4, 8))).append(" ");
        }
        return data.toString().trim();
    }

    public static String getRandomFirstName() {
        return FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)];
    }

    public static String getRandomLastName() {
        return LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
    }

    public static String getRandomFirstAndLastName() {
        return getRandomFirstName() + " " + getRandomLastName();
    }
}
