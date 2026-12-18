package dev.sednith.minequestcommandshide;

import java.util.Locale;

public final class CommandName {
    private CommandName() {
    }

    /**
     * Приводит команду к виду, в котором её сравниваем с конфигом:
     * убирает слэш, namespace (plugin:command), аргументы и приводит к нижнему регистру.
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String value = input.trim().toLowerCase(Locale.ROOT);
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        int space = value.indexOf(' ');
        if (space >= 0) {
            value = value.substring(0, space);
        }
        int colon = value.indexOf(':');
        if (colon >= 0) {
            value = value.substring(colon + 1);
        }
        return value.trim();
    }

    public static String firstToken(String command) {
        if (command == null) {
            return "";
        }
        String value = command.trim();
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        int space = value.indexOf(' ');
        return space >= 0 ? value.substring(0, space) : value;
    }

    public static String normalizeGroup(String group) {
        return group == null ? "" : group.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Извлекает имя команды из права LuckPerms вида
     * {@code minecraft.command.msg}, {@code velocity.command.server},
     * {@code plugin.command.kick} или {@code command.msg}.
     */
    public static String commandFromPermission(String permission) {
        if (permission == null) {
            return "";
        }
        String value = permission.trim().toLowerCase(Locale.ROOT);
        while (value.startsWith("!")) {
            value = value.substring(1);
        }
        if (value.isEmpty()) {
            return "";
        }
        String[] parts = value.split("\\.");
        for (int i = 0; i < parts.length - 1; i++) {
            if ("command".equals(parts[i]) || "commands".equals(parts[i])) {
                String command = normalize(parts[i + 1]);
                return "*".equals(command) ? "" : command;
            }
        }
        return "";
    }
}
