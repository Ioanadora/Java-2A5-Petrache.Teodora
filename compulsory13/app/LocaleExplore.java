package app;

import com.DisplayLocales;
import com.Info;
import com.SetLocale;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;


public class LocaleExplore {

    public static void main(String[] args) {
        Locale currentLocale = Locale.getDefault();
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("Locale Explorer");
        System.out.println("Commands: locales | set <tag> | info [<tag>] | exit");
        System.out.println();
        while (true) {
            ResourceBundle messages = ResourceBundle.getBundle("res.Messages", currentLocale);
            System.out.print(messages.getString("prompt") + " ");
            System.out.flush();

            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+", 2);
            String command  = parts[0].toLowerCase();
            String argument = (parts.length > 1) ? parts[1].trim() : null;

            switch (command) {
                case "locales":
                    DisplayLocales.execute(currentLocale);
                    break;

                case "set":
                    if (argument == null || argument.isEmpty()) {
                        System.out.println(messages.getString("invalid"));
                    } else {
                        Locale newLocale = SetLocale.execute(argument, currentLocale);
                        if (newLocale != null) {
                            currentLocale = newLocale;
                        }
                    }
                    break;

                case "info":
                    if (argument == null || argument.isEmpty()) {
                        Info.execute(currentLocale, currentLocale);
                    } else {
                        Locale targetLocale = Locale.forLanguageTag(argument);
                        Info.execute(targetLocale, currentLocale);
                    }
                    break;

                case "exit":
                case "quit":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println(messages.getString("invalid"));
                    break;
            }

            System.out.println();
        }

        scanner.close();
    }
}
