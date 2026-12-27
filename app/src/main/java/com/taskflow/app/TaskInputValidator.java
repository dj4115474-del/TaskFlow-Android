package com.taskflow.app;

public final class TaskInputValidator {
    private TaskInputValidator() {}

    public static String normalize(String input) {
        return input == null ? "" : input.trim();
    }

    public static boolean isValid(String input) {
        return !normalize(input).isEmpty() && normalize(input).length() <= 160;
    }
}
