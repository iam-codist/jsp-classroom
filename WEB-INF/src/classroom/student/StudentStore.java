package classroom.student;

import classroom.db.Database;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

final class StudentStore {
    Optional<Student> find(String username) throws SQLException {
        String sql = """
                SELECT s.student_number, s.full_name, s.programme, s.semester, s.cgpa,
                       COUNT(a.class_date) AS classes_held, COALESCE(SUM(a.present), 0) AS classes_attended
                FROM classroom_students s
                LEFT JOIN classroom_attendance a ON a.username = s.username
                WHERE s.username = ?
                GROUP BY s.student_number, s.full_name, s.programme, s.semester, s.cgpa
                """;
        try (var connection = Database.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Student(
                        rows.getString("student_number"),
                        rows.getString("full_name"),
                        rows.getString("programme"),
                        rows.getInt("semester"),
                        rows.getBigDecimal("cgpa"),
                        rows.getInt("classes_held"),
                        rows.getInt("classes_attended")));
            }
        }
    }

    record Student(String number, String name, String programme, int semester, BigDecimal cgpa,
                   int classesHeld, int classesAttended) {
    }
}
