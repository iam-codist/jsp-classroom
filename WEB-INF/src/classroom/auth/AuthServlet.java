package classroom.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

@WebServlet({"/register", "/login", "/logout"})
public class AuthServlet extends HttpServlet {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,20}");
    private final UserStore users = new UserStore();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/register" -> show(request, response, "register");
            case "/login" -> {
                if ("1".equals(request.getParameter("registered"))) {
                    request.setAttribute("message", "Account created. You can now log in.");
                }
                show(request, response, "login");
            }
            case "/logout" -> {
                response.setHeader("Allow", "POST");
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            switch (request.getServletPath()) {
                case "/register" -> register(request, response);
                case "/login" -> login(request, response);
                case "/logout" -> logout(request, response);
                default -> {
                    response.setHeader("Allow", "GET, HEAD");
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                }
            }
        } catch (SQLException error) {
            log("Could not access classroom accounts", error);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Classroom database unavailable.");
        }
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || !USERNAME.matcher(username).matches()) {
            request.setAttribute("message", "Use 3 to 20 letters, digits, or underscores for the username.");
            show(request, response, "register");
            return;
        }

        if (password == null || password.length() < 8 || password.length() > 128) {
            request.setAttribute("message", "Use a password between 8 and 128 characters.");
            show(request, response, "register");
            return;
        }

        if (!users.register(username, password)) {
            request.setAttribute("message", "That username is already taken.");
            show(request, response, "register");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/login?registered=1");
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null || !users.matches(username, password)) {
            request.setAttribute("message", "Invalid username or password.");
            show(request, response, "login");
            return;
        }

        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("username", username);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }

    private void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }
}
