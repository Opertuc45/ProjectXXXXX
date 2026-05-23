package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.UserDao;
import model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminUserEditHandler extends BaseHandler {

    private final UserDao userDao = new UserDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());
            String idStr = queryParams.get("id");
            if (idStr == null) {
                sendResponse(exchange, 400, "Missing id");
                return;
            }
            try {
                int id = Integer.parseInt(idStr);
                User user = userDao.getById(id);
                if (user == null) {
                    sendResponse(exchange, 404, "User not found");
                    return;
                }
                String userSelected = "USER".equals(user.getRole()) ? "selected" : "";
                String adminSelected = "ADMIN".equals(user.getRole()) ? "selected" : "";
                String form = "<!DOCTYPE html>\n" +
                        "<html>\n" +
                        "<head>\n" +
                        "    <title>Edit User</title>\n" +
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
                        "    <h2>Edit User</h2>\n" +
                        "    <form method=\"post\">\n" +
                        "        <input type=\"hidden\" name=\"id\" value=\"" + user.getId() + "\">\n" +
                        "        <label>Username: <input type=\"text\" name=\"username\" value=\"" + escapeHtml(user.getUsername()) + "\" required></label>\n" +
                        "        <label>Password: <input type=\"password\" name=\"password\" placeholder=\"Leave blank to keep unchanged\"></label>\n" +
                        "        <label>Role: <select name=\"role\">\n" +
                        "            <option value=\"USER\" " + userSelected + ">USER</option>\n" +
                        "            <option value=\"ADMIN\" " + adminSelected + ">ADMIN</option>\n" +
                        "        </select></label>\n" +
                        "        <button type=\"submit\">Update</button>\n" +
                        "    </form>\n" +
                        "    <a href=\"/admin/users\" class=\"back-link\">Back</a>\n" +
                        "</div>\n" +
                        "</body>\n" +
                        "</html>";
                sendResponse(exchange, 200, form);
            } catch (NumberFormatException | SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error loading user");
            }
        } else if ("POST".equalsIgnoreCase(method)) {
            Map<String, String> params = parseFormData(exchange);
            int id = Integer.parseInt(params.get("id"));
            String username = params.get("username");
            String password = params.get("password");
            String role = params.get("role");
            try {
                User user = userDao.getById(id);
                if (user == null) {
                    sendResponse(exchange, 404, "User not found");
                    return;
                }
                user.setUsername(username);
                if (password != null && !password.trim().isEmpty()) {
                    user.setPassword(password);
                }
                user.setRole(role);
                userDao.update(user);
                redirect(exchange, "/admin/users");
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error updating user");
            }
        }
    }
}