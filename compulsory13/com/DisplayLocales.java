package com;

import java.util.Arrays;
import java.util.Locale;
import java.util.ResourceBundle;

public class DisplayLocales {

    public static void execute(Locale currentLocale) {
        ResourceBundle messages = ResourceBundle.getBundle("res.Messages", currentLocale);
        System.out.println(messages.getString("locales"));

        Locale[] locales = Locale.getAvailableLocales();
        Arrays.sort(locales, (locale, locale1) -> locale.toLanguageTag().compareTo(locale1.toLanguageTag()));

        for (Locale locale : locales) {
            String tag = locale.toLanguageTag();
            if (tag.equals("und") || tag.isEmpty()) {
                continue;
            }
            String displayName = locale.getDisplayName(currentLocale);
            System.out.println("  " + tag + " - " + displayName);
        }
    }
}
