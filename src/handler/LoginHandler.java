package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.UserDao;
import model.User;
import session.SessionManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class LoginHandler extends BaseHandler {

    private final UserDao userDao = new UserDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if ("GET".equalsIgnoreCase(method)) {
            String form = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head><title>Login</title></head>\n" +
                    "<link rel=\"stylesheet\" href=\"/style.css\">\n" +
                    "<body>\n" +
                    "    <div class=\"container\">\n" +
                    "    <h2>Login</h2>\n" +
                    "    <form method=\"post\">\n" +
                    "        <label>Username: <input type=\"text\" name=\"username\" required></label><br>\n" +
                    "        <label>Password: <input type=\"password\" name=\"password\" required></label><br>\n" +
                    "        <button type=\"submit\">Login</button>\n" +
                    "    </form>\n" +
                    "</body>\n" +
                    "</html>";
            sendResponse(exchange, 200, form);
        } else if ("POST".equalsIgnoreCase(method)) {
            Map<String, String> params = parseFormData(exchange);
            String username = params.get("username");
            String password = params.get("password");

            try {
                User user = userDao.getByUsername(username);
                if (user != null && user.getPassword().equals(password)) {
                    String sessionId = SessionManager.createSession(user);
                    exchange.getResponseHeaders().set("Set-Cookie", "sessionId=" + sessionId + "; Path=/");
                    redirect(exchange, "/admin/users");
                } else {
                    sendResponse(exchange, 401, "<html><body><h2>Invalid credentials</h2><a href='/login'>Try again</a></body></html>");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Database error");
            }
        }
    }
}