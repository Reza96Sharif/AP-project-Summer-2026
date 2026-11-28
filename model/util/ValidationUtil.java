package Ap.Sut.model.util;

 import Ap.Sut.model.exception.ValidationException;

 import java.util.regex.Pattern;

public class ValidationUtil {

    // ==================== USERNAME VALIDATION ====================

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9-]+$");
    private static final int USERNAME_MIN_LENGTH = 3;
    private static final int USERNAME_MAX_LENGTH = 30;

    public static void validateUsername(String username) throws ValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be empty.");
        }
        if (username.length() < USERNAME_MIN_LENGTH || username.length() > USERNAME_MAX_LENGTH) {
            throw new ValidationException("Username must be between " + USERNAME_MIN_LENGTH +
                    " and " + USERNAME_MAX_LENGTH + " characters.");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new ValidationException("Username can only contain letters, numbers, and '-'.");
        }
    }

    // ==================== PASSWORD VALIDATION ====================

    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final Pattern UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};:'\"<>,.?/|\\\\]");

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password cannot be empty.");
        }
        if (password.length() < PASSWORD_MIN_LENGTH) {
            throw new ValidationException("Password must be at least " + PASSWORD_MIN_LENGTH + " characters.");
        }
        if (!UPPERCASE.matcher(password).find()) {
            throw new ValidationException("Password must contain at least one uppercase letter.");
        }
        if (!LOWERCASE.matcher(password).find()) {
            throw new ValidationException("Password must contain at least one lowercase letter.");
        }
        if (!DIGIT.matcher(password).find()) {
            throw new ValidationException("Password must contain at least one digit.");
        }
        if (!SPECIAL.matcher(password).find()) {
            throw new ValidationException("Password must contain at least one special character.");
        }
    }

    public static void validatePasswordMatch(String password, String confirm) throws ValidationException {
        if (!password.equals(confirm)) {
            throw new ValidationException("Passwords do not match.");
        }
    }

    // ==================== NICKNAME VALIDATION ====================

    private static final int NICKNAME_MIN_LENGTH = 3;
    private static final int NICKNAME_MAX_LENGTH = 30;

    public static void validateNickname(String nickname) throws ValidationException {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new ValidationException("Nickname cannot be empty.");
        }
        if (nickname.length() < NICKNAME_MIN_LENGTH || nickname.length() > NICKNAME_MAX_LENGTH) {
            throw new ValidationException("Nickname must be between " + NICKNAME_MIN_LENGTH +
                    " and " + NICKNAME_MAX_LENGTH + " characters.");
        }
    }

    // ==================== EMAIL VALIDATION ====================

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9]+([._-][A-Za-z0-9]+)*@[A-Za-z0-9]+([.-][A-Za-z0-9]+)*\\.[A-Za-z]{2,}$"
    );

    public static void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty.");
        }

        String trimmed = email.trim();

        // Check for exactly one @
        int atIndex = trimmed.indexOf('@');
        if (atIndex == -1 || trimmed.indexOf('@', atIndex + 1) != -1) {
            throw new ValidationException("Email must contain exactly one '@' symbol.");
        }

        // Check local part (before @)
        String localPart = trimmed.substring(0, atIndex);
        if (localPart.isEmpty()) {
            throw new ValidationException("Invalid email local part (before '@').");
        }
        if (localPart.contains("..")) {
            throw new ValidationException("Email local part cannot contain consecutive dots.");
        }
        if (!localPart.matches("^[A-Za-z0-9]+([._-][A-Za-z0-9]+)*$")) {
            throw new ValidationException("Invalid email local part (before '@').");
        }

        // Check domain (after @)
        String domain = trimmed.substring(atIndex + 1);
        if (domain.isEmpty()) {
            throw new ValidationException("Invalid email domain (after '@').");
        }
        if (domain.contains("..")) {
            throw new ValidationException("Email domain cannot contain consecutive dots.");
        }
        if (domain.startsWith(".") || domain.endsWith(".")) {
            throw new ValidationException("Email domain cannot start or end with a dot.");
        }

        // Check domain parts
        String[] domainParts = domain.split("\\.");
        if (domainParts.length < 2) {
            throw new ValidationException("Invalid email domain.");
        }
        for (String part : domainParts) {
            if (!part.matches("^[A-Za-z0-9-]+$")) {
                throw new ValidationException("Invalid email domain part: " + part);
            }
        }

        // Check extension length (at least 2)
        String extension = domainParts[domainParts.length - 1];
        if (extension.length() < 2) {
            throw new ValidationException("Email domain extension must be at least 2 characters.");
        }

        // Full regex check
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Invalid email format.");
        }
    }

    // ==================== GENDER VALIDATION ====================

    public static void validateGender(String gender) throws ValidationException {
        if (gender == null || gender.trim().isEmpty()) {
            throw new ValidationException("Gender cannot be empty.");
        }
        String normalized = gender.trim().toUpperCase();
        if (!normalized.equals("MALE") && !normalized.equals("FEMALE") &&
                !normalized.equals("M") && !normalized.equals("F")) {
            throw new ValidationException("Gender must be 'MALE' or 'FEMALE' (or 'M'/'F').");
        }
    }

    // ==================== SECURITY QUESTION VALIDATION ====================

    public static void validateSecurityAnswer(String answer, String confirm) throws ValidationException {
        if (answer == null || answer.trim().isEmpty()) {
            throw new ValidationException("Security answer cannot be empty.");
        }
        if (!answer.equals(confirm)) {
            throw new ValidationException("Security answers do not match.");
        }
    }

    // ==================== RESOURCE VALIDATION ====================

    public static void validateCoins(int coins, int required) throws ValidationException {
        if (coins < required) {
            throw new ValidationException("Insufficient coins. Need " + required + ", have " + coins + ".");
        }
    }

    public static void validateDiamonds(int diamonds, int required) throws ValidationException {
        if (diamonds < required) {
            throw new ValidationException("Insufficient diamonds. Need " + required + ", have " + diamonds + ".");
        }
    }

    public static void validatePlantFoods(int plantFoods, int max) throws ValidationException {
        if (plantFoods >= max) {
            throw new ValidationException("Maximum plant foods reached (" + max + ").");
        }
    }

    // ==================== PLANT VALIDATION ====================

    public static void validatePlantExists(String plantName) throws ValidationException {
        // This will be checked with PlantFactory
        // For now, just check null
        if (plantName == null || plantName.trim().isEmpty()) {
            throw new ValidationException("Plant name cannot be empty.");
        }
    }

    public static void validatePlantUnlocked(boolean isUnlocked, String plantName) throws ValidationException {
        if (!isUnlocked) {
            throw new ValidationException("Plant '" + plantName + "' is not unlocked yet.");
        }
    }

    // ==================== TILE VALIDATION ====================

    public static void validatePosition(int x, int y, int maxX, int maxY) throws ValidationException {
        if (x < 0 || x >= maxX || y < 0 || y >= maxY) {
            throw new ValidationException("Invalid position (" + x + ", " + y + "). " +
                    "Must be within 0-" + (maxX-1) + " and 0-" + (maxY-1) + ".");
        }
    }

    public static void validateTileOccupied(boolean isOccupied) throws ValidationException {
        if (isOccupied) {
            throw new ValidationException("Tile is already occupied.");
        }
    }

    public static void validateTilePlantable(boolean isPlantable) throws ValidationException {
        if (!isPlantable) {
            throw new ValidationException("Tile is not plantable.");
        }
    }
}
