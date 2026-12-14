# JSP and Servlet login project

Build a small web app where a student creates an account, logs in, sees a private dashboard, and logs out. Start with one URL that displays a page. Then add one behavior at a time.

For a code walkthrough, start in [DashboardServlet.java](WEB-INF/src/classroom/student/DashboardServlet.java). Follow its call to [StudentStore.java](WEB-INF/src/classroom/student/StudentStore.java), then see how [dashboard.jsp](WEB-INF/views/dashboard.jsp) renders the result.

## 1. Set up Java and Tomcat

Use **JDK 17 or newer**, **Apache Tomcat 11** and **MySQL 8.4 or newer**. Download the Tomcat 11 **Core** distribution for your operating system and extract it to a folder you can write to. Run `javac -version` and `mysql --version` to check your command-line setup. Use the same JDK to compile the app and run Tomcat. [Tomcat version compatibility](https://tomcat.apache.org/whichversion.html) · [MySQL Connector/J compatibility](https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html)

Download the repository as a ZIP and extract it into Tomcat's `webapps` directory. Name the extracted folder `jsp-classroom` and open it in VS Code. Download the platform-independent MySQL Connector/J distribution and put its `mysql-connector-j-*.jar` in `WEB-INF/lib`. Create that folder if needed. [MySQL Connector/J download](https://dev.mysql.com/downloads/connector/j/)

```text
jsp-classroom/
├── compile.sh
├── compile.bat
├── seed.sh
├── seed.bat
└── WEB-INF/
    ├── src/classroom/        Java packages for login, JDBC and the dashboard
    ├── views/                 JSP pages
    ├── classes/              Generated when you compile
    ├── lib/                  Library JARs
    └── seed.sql              MySQL tables and demo data
```

The app has one `WEB-INF`. Tomcat loads classes from `WEB-INF/classes`, and the servlet forwards requests to the JSPs in `WEB-INF/views`. Tomcat serves the app directly from `webapps/jsp-classroom`. [Tomcat web application layout and deployment](https://tomcat.apache.org/tomcat-11.0-doc/appdev/deployment.html)

### Set up the classroom database

Start MySQL and make sure the `mysql` command is on your `PATH`. Run the seed script with a MySQL account that can create the database and tables. Use `-p` to prompt for its password.

```sh
sh ./seed.sh -u root -p
```

In Windows Command Prompt, run `seed.bat -u root -p`. The seed creates the `jsp_classroom` database and its tables if they are missing. Repeated runs preserve existing rows and insert missing demo rows.

Keep your private database settings in `WEB-INF/.jsp-classroom.properties` inside the project. For a new setup, copy [the template](.jsp-classroom.properties.example) there.

```sh
cp -i .jsp-classroom.properties.example WEB-INF/.jsp-classroom.properties
chmod 600 WEB-INF/.jsp-classroom.properties
```

In Windows Command Prompt:

```bat
copy /-Y .jsp-classroom.properties.example "WEB-INF\.jsp-classroom.properties"
```

Edit `user` and `password` in your private copy. Use `password=` if your local MySQL account has an empty password. Update `url` if your MySQL host, port or database name differs from the template.

The application account needs `SELECT` and `INSERT` on `classroom_users` and `SELECT` on `classroom_students` and `classroom_attendance`. For the classroom demo, sign in as `ananya_rao` or `arjun_nair` with `Classroom123!`. Ananya attended 4 of 5 classes (80.0%) and Arjun attended 5 of 6 (83.3%).

### Compile and run after each checkpoint

Run the commands **from the project folder** after seeding the database and setting up `WEB-INF/.jsp-classroom.properties`.

**macOS or Linux**

In a regular terminal, `compile.sh` finds the Servlet API in the Tomcat installation that contains `webapps/jsp-classroom`. For VS Code, point the first entry under `java.project.referencedLibraries` in `.vscode/settings.json` to your Tomcat `lib/servlet-api.jar`, then open a new terminal. The checked-in path matches Homebrew on Apple Silicon.

```sh
sh ./compile.sh
../../bin/catalina.sh run
```

**Windows Command Prompt in VS Code**

Set the first entry under `java.project.referencedLibraries` in `.vscode/settings.json` to your Windows Tomcat JAR path, such as `C:/tools/apache-tomcat-11/lib/servlet-api.jar`. Open a new **Command Prompt** terminal in VS Code so it loads the source path and classpath.

```bat
compile.bat
..\..\bin\catalina.bat run
```

Both scripts compile the Java files directly into `WEB-INF/classes` and print the login URL on success.

Once Tomcat starts, open [http://localhost:8080/jsp-classroom/](http://localhost:8080/jsp-classroom/). `/jsp-classroom` comes from the folder name under `webapps`. `WEB-INF/web.xml` makes `login` the welcome page, and `@WebServlet` maps `/login` to the servlet. After a code change, stop your local Tomcat with `Ctrl+C`, rerun the commands for your operating system, then start Tomcat again. [Tomcat directory deployment](https://tomcat.apache.org/tomcat-11.0-doc/deployer-howto.html)

## 2. Display the login JSP

Copy `login.jsp` to `WEB-INF/views/`. Create `AuthServlet.java` in `WEB-INF/src/classroom/auth/` with this first version.

```java
package classroom.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/login")
public class AuthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                .forward(request, response);
    }
}
```

Draw this on the board and have a student narrate the arrows.

```text
Browser → GET /login → AuthServlet.doGet → login.jsp → HTML response
```

Say, “The servlet decides which page to show. The JSP produces the HTML. A forward happens inside Tomcat, so the browser still shows `/jsp-classroom/login`.” Putting views under `WEB-INF` makes them reachable through a servlet forward. [Tomcat application layout](https://tomcat.apache.org/tomcat-11.0-doc/appdev/deployment.html)

**Checkpoint.** Deploy, open `/jsp-classroom/login`, and show the username and password fields. In browser DevTools, open **Network** and reload to see `GET`.

## 3. Register a user

1. Copy `register.jsp`, `UserStore.java` and `Database.java` into the matching folders. Treat the database classes as supplied helpers during the lesson. `register(username, password)` saves a salted password hash in MySQL and returns `false` for a duplicate. Use made-up credentials for this local exercise. [OWASP password storage guidance](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
2. Change the annotation to `@WebServlet({"/register", "/login"})`. Add the `Pattern` import, the `USERNAME` constant, and the `users` field from the finished `AuthServlet.java`.
3. Copy the `show(...)` helper from the finished servlet. It constructs the JSP path and forwards. In `doGet`, use the `/register` and `/login` cases from the finished file and a `default` case that returns 404. `request.getServletPath()` gives the route inside the app.
4. Add `doPost` and `register(...)` from the finished file. For this checkpoint, include the `/register` and `default` cases in `doPost`. You will add the `/login` and `/logout` cases in steps 5 and 6.

Show where the JSP and Java meet. The input's `name` becomes the key used by `getParameter`.

```html
<form method="post" action="${pageContext.request.contextPath}/register">
    <label>Username <input name="username" required></label>
    <label>Password <input name="password" type="password" required></label>
    <button type="submit">Create account</button>
</form>
```

```java
String username = request.getParameter("username");
String password = request.getParameter("password");
```

Walk through the registration branches. The servlet checks the input, tries to store the account, and redirects to the login page when registration succeeds. If a check fails, it puts a message on the current request and forwards to `register.jsp`. `${requestScope.message}` displays that message. A redirect creates a fresh browser request, so the success redirect carries `registered=1` and the login handler sets its own message.

**Checkpoint.** Open `/jsp-classroom/register`. Create `ananya` with the practice password `Classroom123!`. The browser should show the login page and “Account created.” Register `ananya` again to see the duplicate message. In **Network**, show the successful `POST /register` redirect followed by `GET /login?registered=1`.

## 4. Protect the dashboard

1. Copy `dashboard.jsp` to the views folder. Copy `DashboardServlet.java` and `StudentStore.java` into `WEB-INF/src/classroom/student/`. `DashboardServlet` handles `/dashboard`.
2. Trace the session check in `DashboardServlet.doGet(...)` before looking at the JSP.

```java
HttpSession session = request.getSession(false);
if (session == null || !(session.getAttribute("username") instanceof String username)) {
    response.sendRedirect(request.getContextPath() + "/login");
    return;
}
```

Say, “`getSession(false)` looks for an existing session. The username must be present before we render the dashboard.” `StudentStore` uses that username to fetch the student's profile and count classes. The servlet calculates the attendance percentage, and the JSP displays it.

**Checkpoint.** In a private window, type `/jsp-classroom/dashboard` directly. Expect a redirect to `/jsp-classroom/login`.

## 5. Log in and create a session

Add `case "/login" -> login(request, response);` to `doPost` and copy `login(...)` from the finished servlet. That method reads the form fields, calls `users.matches(...)`, and writes the username to the HTTP session after a successful check.

```java
HttpSession session = request.getSession();
request.changeSessionId();
session.setAttribute("username", username);
response.sendRedirect(request.getContextPath() + "/dashboard");
```

Explain that calling `getSession()` here obtains or creates a session. Tomcat issues a new session ID on successful login. On the next request the browser sends its `JSESSIONID` cookie, which lets Tomcat find that browser's session. The username itself is stored in the server-side session.

**Checkpoint.** Submit a wrong password for `ananya_rao` first and read the error. Then sign in with `Classroom123!` and look for Ananya's student details and 80.0% attendance. Refresh the dashboard to show that the session survives a new request. A private window has a separate cookie jar, so the same URL there still goes to login.

## 6. Add logout

Add `"/logout"` to `@WebServlet`, add the `/logout` cases from the finished file to `doGet` and `doPost`, and copy `logout(...)`. The dashboard form sends `POST /logout`. The servlet calls `session.invalidate()` and redirects to `/login`.

```java
HttpSession session = request.getSession(false);
if (session != null) {
    session.invalidate();
}
response.sendRedirect(request.getContextPath() + "/login");
```

**Checkpoint.** After the final redeploy, log in, click **Log out**, and revisit `/jsp-classroom/dashboard` directly. Ask a student to predict the response before the browser makes the request.

## Whiteboard recap

| Student action | Browser request | What the servlet does |
| --- | --- | --- |
| Open registration | `GET /register` | Forwards to `register.jsp` |
| Create an account | `POST /register` | Stores credentials as a salted hash and redirects to login |
| Open login | `GET /login` | Forwards to `login.jsp` |
| Submit valid credentials | `POST /login` | Stores the username in the session and redirects |
| Open the dashboard | `GET /dashboard` | Checks the session, then forwards or redirects to login |
| Log out | `POST /logout` | Invalidates the session and redirects to login |

Close the lesson with this question. **Why would setting the username with `request.setAttribute(...)` in the login method fail after the redirect?** The dashboard receives a new request. The session carries the username across requests.

## If a student gets stuck

| Symptom | Where to look |
| --- | --- |
| Tomcat fails to start with an address already in use | Check whether another server is using the HTTP port. Use the actual Tomcat port in the browser. |
| `/login` shows 404 | Use `/jsp-classroom/login`, check the folder name under `webapps`, and verify `@WebServlet` contains `/login`. |
| A form POST shows 405 | Check that the target route has a `doPost` case and that you redeployed after adding it. |
| The script cannot find `servlet-api.jar` | Run from `jsp-classroom` inside Tomcat's `webapps`. If you use VS Code, check the JAR path in `.vscode/settings.json` and open a new terminal. |
| The script cannot find `javac` | Add the JDK 17 or newer `bin` folder to your `PATH`, then run `javac -version`. |
| `jakarta.servlet` imports fail in the editor | Add Tomcat 11 as the project runtime or add `lib/servlet-api.jar` to the editor's compile classpath. |
| The compiler cannot find `com.mysql.cj.jdbc.Driver` | Put the Connector/J JAR in `WEB-INF/lib` and open a new VS Code terminal. |
| Login or dashboard shows “Classroom database unavailable” | Check that MySQL is running and the seed script succeeded. Check the Tomcat log for a missing configuration file or placeholders in `WEB-INF/.jsp-classroom.properties`. |
| Login reports success but the dashboard redirects back | Inspect the login response for `JSESSIONID` and the dashboard request for the same cookie. Use the same hostname on both requests. |
