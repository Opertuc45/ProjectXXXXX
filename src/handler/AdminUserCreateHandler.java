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
                    "<head>\n" +
                    "    <title>Create User</title>\n" +
                    "    <link rel=\"stylesheet\" href=\"/style.css\">\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "<div class=\"container\">\n" +
                    "    <div class=\"nav-bar\">\n" +
                    "        <div class=\"nav-left\">\n" +
                    "            <a href=\"/admin/users\">Users</a>\n" +
                    "            <a href=\"/admin/products\">Products</a>\n" +
                    "        </div>\n" +
                    "        <div class=\"nav-right\">\n" +
                    "            <a href=\"/logout\" class=\"logout-btn\">Logout</a>\n" +
                    "        </div>\n" +
                    "    </div>\n" +
                    "    <h2>Create New User</h2>\n" +
                    "    <form method=\"post\">\n" +
                    "        <label>Username: <input type=\"text\" name=\"username\" required></label>\n" +
                    "        <label>Password: <input type=\"password\" name=\"password\" required></label>\n" +
                    "        <label>Role: <select name=\"role\">\n" +
                    "            <option value=\"USER\">USER</option>\n" +
                    "            <option value=\"ADMIN\">ADMIN</option>\n" +
                    "        </select></label>\n" +
                    "        <button type=\"submit\">Create</button>\n" +
                    "    </form>\n" +
                    "    <a href=\"/admin/users\" class=\"back-link\">Back</a>\n" +
                    "</div>\n" +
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