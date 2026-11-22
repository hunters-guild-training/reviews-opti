package com.hunters.guild.hunterGuild.service;

final class ValidationUtils {

    private ValidationUtils() {
    }

    /**
     * Règle commune : un nom non vide, un niveau d'au moins 1, une valeur non négative.
     */
    static void validateNamedLevelled(String label, String name, int level, int value) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(label + " : le nom est obligatoire");
        }
        if (level < 1) {
            throw new IllegalArgumentException(label + " : le niveau doit être supérieur ou égal à 1");
        }
        if (value < 0) {
            throw new IllegalArgumentException(label + " : la valeur ne peut pas être négative");
        }
    }
}
