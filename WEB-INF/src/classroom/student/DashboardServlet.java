package classroom.student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

/** Checks the login session, prepares one student's dashboard and forwards to its JSP. */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final StudentStore students = new StudentStore();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Student records are private. Ask the browser to avoid storing this response.
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("username") instanceof String username)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Use the identity from the server-side session to choose which student's records to read.
        request.setAttribute("username", html(username));
        try {
            students.find(username).ifPresent(student -> {
                request.setAttribute("studentNumber", html(student.number()));
                request.setAttribute("studentName", html(student.name()));
                request.setAttribute("programme", html(student.programme()));
                request.setAttribute("semester", student.semester());
                request.setAttribute("cgpa", student.cgpa());
                // Attendance is attended / held × 100. Give students with zero classes a useful message.
                request.setAttribute("attendance", student.classesHeld() == 0
                        ? "No classes recorded"
                        : String.format(Locale.ROOT, "%.1f%% (%d of %d classes)",
                                100.0 * student.classesAttended() / student.classesHeld(),
                                student.classesAttended(), student.classesHeld()));
            });
        } catch (SQLException error) {
            log("Could not load the student dashboard", error);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Classroom database unavailable.");
            return;
        }
        // The JSP reads these request attributes to render the dashboard.
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    // These values appear in HTML text nodes. Escape ampersands before adding entities for angle brackets.
    private static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
