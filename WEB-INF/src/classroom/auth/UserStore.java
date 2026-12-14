package classroom.auth;

import classroom.db.Database;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Reads and writes account credentials. The account table stores a random salt and
 * a derived password hash for each username.
 */
final class UserStore {
    // The work factor makes each password check cost CPU time. The key length is in bits.
    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH_BITS = 256;
    private final SecureRandom random = new SecureRandom();

    boolean register(String username, String password) throws SQLException {
        // A different random salt gives each account its own password hash.
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] passwordHash = hash(password, salt);

        // Bind the values to the SQL placeholders. Try-with-resources closes the JDBC objects.
        try (var connection = Database.open();
             var statement = connection.prepareStatement(
                     "INSERT INTO classroom_users (username, salt, password_hash) VALUES (?, ?, ?)")) {
            statement.setString(1, username);
            statement.setBytes(2, salt);
            statement.setBytes(3, passwordHash);
            statement.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException error) {
            // MySQL enforces unique usernames even when two registration requests arrive together.
            if (error.getErrorCode() == 1062) { // MySQL duplicate key
                return false;
            }
            throw error;
        }
    }

    boolean matches(String username, String password) throws SQLException {
        if (password.length() > 128) {
            return false;
        }

        // Use the stored salt to derive a hash from the submitted password.
        try (var connection = Database.open();
             var statement = connection.prepareStatement(
                     "SELECT salt, password_hash FROM classroom_users WHERE username = ?")) {
            statement.setString(1, username);
            try (var rows = statement.executeQuery()) {
                return rows.next() && MessageDigest.isEqual(
                        rows.getBytes("password_hash"), hash(password, rows.getBytes("salt")));
            }
        }
    }

    private byte[] hash(String password, byte[] salt) {
        // PBKDF2 derives a fixed-length hash. Clear the password copy in the key spec after use.
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Password hashing failed", error);
        } finally {
            spec.clearPassword();
        }
    }

}
