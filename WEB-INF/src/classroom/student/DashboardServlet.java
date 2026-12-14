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

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final StudentStore students = new StudentStore();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("username") instanceof String username)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("username", html(username));
        try {
            students.find(username).ifPresent(student -> {
                request.setAttribute("studentNumber", html(student.number()));
                request.setAttribute("studentName", html(student.name()));
                request.setAttribute("programme", html(student.programme()));
                request.setAttribute("semester", student.semester());
                request.setAttribute("cgpa", student.cgpa());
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
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
