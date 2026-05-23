package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.UserDao;
import model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminUserCreateHandler extends BaseHandler {

    private final UserDao userDao = new UserDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            String form = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head><title>Create User</title></head>\n" +
                    "<body>\n" +
                    "    <h2>Create New User</h2>\n" +
                    "    <form method=\"post\">\n" +
                    "        Username: <input type=\"text\" name=\"username\" required><br>\n" +
                    "        Password: <input type=\"password\" name=\"password\" required><br>\n" +
                    "        Role: <select name=\"role\">\n" +
                    "            <option value=\"USER\">USER</option>\n" +
                    "            <option value=\"ADMIN\">ADMIN</option>\n" +
                    "        </select><br>\n" +
                    "        <button type=\"submit\">Create</button>\n" +
                    "    </form>\n" +
                    "    <a href=\"/admin/users\">Back</a>\n" +
                    "</body>\n" +
                    "</html>";
            sendResponse(exchange, 200, form);
        } else if ("POST".equalsIgnoreCase(method)) {
            Map<String, String> params = parseFormData(exchange);
            String username = params.get("username");
            String password = params.get("password");
            String role = params.get("role");
            try {
                userDao.create(new User(username, password, role));
                redirect(exchange, "/admin/users");
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error creating user");
            }
        }
    }
}