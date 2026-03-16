package br.com.sjc.eventos.ui;

import br.com.sjc.eventos.model.EventCategory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class InputUtils {
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private InputUtils() {
    }

    public static String readRequiredString(Scanner scanner, String label) {
        while (true) {
            System.out.print(label);
            String value = scanner.nextLine();
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
            System.out.println("Campo obrigatorio. Tente novamente.");
        }
    }

    public static String readStringWithDefault(Scanner scanner, String label, String defaultValue) {
        System.out.print(label + " (" + defaultValue + "): ");
        String value = scanner.nextLine();
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public static int readInt(Scanner scanner, String label, int min, int max) {
        while (true) {
            System.out.print(label);
            String value = scanner.nextLine();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Digite um numero inteiro entre " + min + " e " + max + ".");
        }
    }

    public static LocalDateTime readDateTime(Scanner scanner, String label) {
        while (true) {
            System.out.print(label);
            String value = scanner.nextLine();
            try {
                return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException ignored) {
                System.out.println("Formato invalido. Use dd/MM/yyyy HH:mm.");
            }
        }
    }

    public static EventCategory readCategory(Scanner scanner) {
        System.out.println("Categorias disponiveis:");
        EventCategory[] categories = EventCategory.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + " - " + categories[i]);
        }
        int option = readInt(scanner, "Escolha a categoria: ", 1, categories.length);
        return categories[option - 1];
    }
}