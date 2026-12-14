package classroom.db;

import java.sql.*;

/** Opens MySQL connections using the deployed app's private settings file. */
public final class Database {
    private Database() {
    }

    /** Returns a JDBC connection that the caller closes after its database operation. */
    public static Connection open() throws SQLException {
        String filename = ".jsp-classroom.properties";
        var settings = new java.util.Properties();
        try {
            // Resolve the file from WEB-INF/classes so the path works from any Tomcat working directory.
            var classes = java.nio.file.Path.of(
                    Database.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            try (var reader = java.nio.file.Files.newBufferedReader(classes.resolveSibling(filename))) {
                settings.load(reader);
            }
        } catch (java.io.IOException | java.net.URISyntaxException error) {
            throw new SQLException("Read the database settings in WEB-INF/" + filename, error);
        }

        // Reject unfilled template values before the first JDBC connection attempt.
        String user = settings.getProperty("user", "");
        String password = settings.getProperty("password");
        if (user.isBlank() || user.equals("your_mysql_user")
                || password == null || password.equals("your_mysql_password")) {
            throw new SQLException("Fill in the MySQL user and password in WEB-INF/" + filename);
        }

        String url = settings.getProperty("url", "jdbc:mysql://127.0.0.1:3306/jsp_classroom");
        // Load Connector/J from WEB-INF/lib so it registers with DriverManager.
        new com.mysql.cj.jdbc.Driver();
        // The Properties object supplies user and password to JDBC.
        return DriverManager.getConnection(url, settings);
    }
}
