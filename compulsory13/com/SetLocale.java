package com;

import java.util.Locale;
import java.util.ResourceBundle;
import java.text.MessageFormat;

public class SetLocale {


    public static Locale execute(String languageTag, Locale currentLocale) {
        ResourceBundle messages = ResourceBundle.getBundle("res.Messages", currentLocale);

        Locale newLocale = null;
        for (Locale available : Locale.getAvailableLocales()) {
            if (available.toLanguageTag().equalsIgnoreCase(languageTag)) {
                newLocale = available;
                break;
            }
        }

        if (newLocale == null) {
            System.out.println(messages.getString("invalid"));
            return null;
        }

        ResourceBundle.clearCache();

        String msg = MessageFormat.format(messages.getString("locale.set"), newLocale.toLanguageTag());
        System.out.println(msg);
        return newLocale;
    }
}
