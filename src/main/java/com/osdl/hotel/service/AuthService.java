package com.osdl.hotel.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.osdl.hotel.model.UserAccount;
import com.osdl.hotel.model.UserRole;

public class AuthService {

    private static final Path USERS_FILE = Path.of("data", "users.txt");
    private static final String DELIMITER = "\t";

    private final Map<String, UserAccount> users;

    public AuthService() {
        this.users = new HashMap<>();
        loadUsers();
        if (users.isEmpty()) {
            seedDefaultUsers();
            saveUsers();
        }
    }

    public Optional<UserAccount> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        UserAccount user = users.get(normalizeUsername(username));
        if (user == null || !user.password().equals(password)) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    public synchronized Optional<UserAccount> loginAsAdmin() {
        UserAccount admin = users.get("admin");
        if (admin == null || admin.role() != UserRole.ADMIN) {
            return Optional.empty();
        }
        return Optional.of(admin);
    }

    public synchronized Optional<UserAccount> loginAsEmployee() {
        return users.values().stream()
            .filter(user -> user.role() == UserRole.RECEPTIONIST)
            .sorted((left, right) -> left.username().compareToIgnoreCase(right.username()))
            .findFirst();
    }

    public synchronized List<UserAccount> getReceptionists() {
        return users.values().stream()
            .filter(user -> user.role() == UserRole.RECEPTIONIST)
            .sorted((left, right) -> left.username().compareToIgnoreCase(right.username()))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    public synchronized void addReceptionist(String username, String password) {
        String normalizedUsername = normalizeUsername(username);
        String safePassword = password == null ? "" : password.trim();

        if (normalizedUsername.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (safePassword.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (users.containsKey(normalizedUsername)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        users.put(
            normalizedUsername,
            new UserAccount(normalizedUsername, safePassword, UserRole.RECEPTIONIST)
        );
        saveUsers();
    }

    public synchronized void removeReceptionist(String username) {
        String normalizedUsername = normalizeUsername(username);
        UserAccount existing = users.get(normalizedUsername);

        if (existing == null) {
            throw new IllegalArgumentException("Employee not found.");
        }

        if (existing.role() != UserRole.RECEPTIONIST) {
            throw new IllegalArgumentException("Only employee accounts can be removed.");
        }

        users.remove(normalizedUsername);
        saveUsers();
    }

    private String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private void loadUsers() {
        initializeStorage();

        try {
            for (String line : Files.readAllLines(USERS_FILE)) {
                if (line.isBlank()) {
                    continue;
                }

                UserAccount user = fromLine(line);
                users.put(normalizeUsername(user.username()), user);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read user data from file.", exception);
        }
    }

    private void saveUsers() {
        initializeStorage();

        List<String> lines = users.values().stream()
            .sorted((left, right) -> left.username().compareToIgnoreCase(right.username()))
            .map(this::toLine)
            .toList();

        try {
            Files.write(
                USERS_FILE,
                lines,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write user data to file.", exception);
        }
    }

    private void seedDefaultUsers() {
        users.put("admin", new UserAccount("admin", "admin123", UserRole.ADMIN));
        users.put("employee", new UserAccount("employee", "employee123", UserRole.RECEPTIONIST));
        users.put("receptionist", new UserAccount("receptionist", "reception123", UserRole.RECEPTIONIST));
    }

    private void initializeStorage() {
        try {
            Path parent = USERS_FILE.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(USERS_FILE)) {
                Files.createFile(USERS_FILE);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to initialize user storage file.", exception);
        }
    }

    private UserAccount fromLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 3) {
            throw new IllegalStateException("Corrupt user record found in file.");
        }

        String username = unescape(parts[0]);
        String password = unescape(parts[1]);
        UserRole role = UserRole.valueOf(unescape(parts[2]));
        return new UserAccount(username, password, role);
    }

    private String toLine(UserAccount userAccount) {
        return escape(userAccount.username()) + DELIMITER
            + escape(userAccount.password()) + DELIMITER
            + escape(userAccount.role().name());
    }

    private String escape(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\t", "\\t")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
    }

    private String unescape(String value) {
        StringBuilder builder = new StringBuilder();
        boolean escaped = false;

        for (char character : value.toCharArray()) {
            if (escaped) {
                switch (character) {
                    case 't' -> builder.append('\t');
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case '\\' -> builder.append('\\');
                    default -> {
                        builder.append('\\');
                        builder.append(character);
                    }
                }
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else {
                builder.append(character);
            }
        }

        if (escaped) {
            builder.append('\\');
        }

        return builder.toString();
    }
}
