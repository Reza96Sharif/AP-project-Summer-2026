package Ap.Sut.model.user;

public enum Gender {
    MALE,
    FEMALE;

    public static Gender fromString(String input) {
        if (input == null) return null;
        String normalized = input.trim().toLowerCase();
        if (normalized.equals("male") || normalized.equals("m")) {
            return MALE;
        } else if (normalized.equals("female") || normalized.equals("f")) {
            return FEMALE;
        }
        return null;
    }
}
