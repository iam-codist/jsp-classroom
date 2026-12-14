package classroom.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private Database() {
    }

    public static Connection open() throws SQLException {
        Path config = Path.of(System.getProperty("user.home"), ".jsp-classroom.properties");
        Properties settings = new Properties();
        try (var reader = Files.newBufferedReader(config)) {
            settings.load(reader);
        } catch (IOException error) {
            throw new SQLException("Read the database settings in " + config, error);
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException error) {
            throw new SQLException("MySQL Connector/J is missing from WEB-INF/lib", error);
        }

        return DriverManager.getConnection(
                settings.getProperty("url", "jdbc:mysql://127.0.0.1:3306/jsp_classroom"),
                settings.getProperty("user"),
                settings.getProperty("password", ""));
    }
}
