package com;

import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

public class Info {


    public static void execute(Locale targetLocale, Locale currentLocale) {
        ResourceBundle messages = ResourceBundle.getBundle("res.Messages", currentLocale);

        String displayHeader = targetLocale.getDisplayName(Locale.ENGLISH);
        String headerArg = displayHeader.isEmpty() ? targetLocale.toLanguageTag() : displayHeader;
        String header = MessageFormat.format(messages.getString("info"), headerArg);
        System.out.println(header);
        String country = targetLocale.getDisplayCountry(Locale.ENGLISH);
        String countryNative = targetLocale.getDisplayCountry(targetLocale);
        if (!country.isEmpty()) {
            if (!countryNative.isEmpty() && !countryNative.equals(country)) {
                System.out.println("Country: " + country + " (" + countryNative + ")");
            } else {
                System.out.println("Country: " + country);
            }
        }

        String language = targetLocale.getDisplayLanguage(Locale.ENGLISH);
        String languageNative = targetLocale.getDisplayLanguage(targetLocale);
        if (!language.isEmpty()) {
            if (!languageNative.isEmpty() && !languageNative.equals(language)) {
                System.out.println("Language: " + language + " (" + languageNative + ")");
            } else {
                System.out.println("Language: " + language);
            }
        }

        if (!targetLocale.getCountry().isEmpty()) {
            try {
                Currency currency = Currency.getInstance(targetLocale);
                String currencyCode = currency.getCurrencyCode();
                String currencyName = currency.getDisplayName(Locale.ENGLISH);
                System.out.println("Currency: " + currencyCode + " (" + currencyName + ")");
            } catch (IllegalArgumentException e) {
            }
        }

        DateFormatSymbols dfs = new DateFormatSymbols(targetLocale);
        String[] weekdays = dfs.getWeekdays(); // index 0 unused, 1=Sun ... 7=Sat
        String[] orderedWeekdays = {weekdays[2], weekdays[3], weekdays[4], weekdays[5], weekdays[6], weekdays[7], weekdays[1]};
        System.out.println("Week Days: " + String.join(", ", orderedWeekdays));
        String[] months = dfs.getMonths();
        String[] twelveMonths = Arrays.copyOfRange(months, 0, 12);
        System.out.println("Months: " + String.join(", ", twelveMonths));
        Date today = new Date();
        DateFormat dfEnglish = DateFormat.getDateInstance(DateFormat.LONG, Locale.ENGLISH);
        DateFormat dfTarget  = DateFormat.getDateInstance(DateFormat.LONG, targetLocale);
        String todayEnglish = dfEnglish.format(today);
        String todayTarget  = dfTarget.format(today);
        if (todayTarget.equals(todayEnglish)) {
            System.out.println("Today: " + todayEnglish);
        } else {
            System.out.println("Today: " + todayEnglish + " (" + todayTarget + ")");
        }
    }
}
