package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.UserDao;
import model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AdminUserListHandler extends BaseHandler {

    private final UserDao userDao = new UserDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        try {
            List<User> users = userDao.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>\n");
            sb.append("<html>\n");
            sb.append("<head>\n");
            sb.append("    <title>Admin - Users</title>\n");
            sb.append("    <link rel=\"stylesheet\" href=\"/style.css\">\n");
            sb.append("</head>\n");
            sb.append("<body>\n");
            sb.append("<div class=\"container\">\n");
            sb.append("    <div class=\"nav-bar\">\n");
            sb.append("        <div class=\"nav-left\">\n");
            sb.append("            <a href=\"/admin/users\">Users</a>\n");
            sb.append("            <a href=\"/admin/products\">Products</a>\n");
            sb.append("        </div>\n");
            sb.append("        <div class=\"nav-right\">\n");
            sb.append("            <a href=\"/logout\" class=\"logout-btn\">Logout</a>\n");
            sb.append("        </div>\n");
            sb.append("    </div>\n");
            sb.append("    <h1>Users</h1>\n");
            sb.append("    <a href=\"/admin/users/create\" class=\"button\">Create New User</a><br><br>\n");
            sb.append("    <table>\n");
            sb.append("        <tr>\n");
            sb.append("            <th>ID</th><th>Username</th><th>Role</th><th>Actions</th>\n");
            sb.append("        </tr>\n");
            for (User u : users) {
                sb.append("        <tr>\n");
                sb.append("            <td>").append(u.getId()).append("</td>\n");
                sb.append("            <td>").append(escapeHtml(u.getUsername())).append("</td>\n");
                sb.append("            <td>").append(u.getRole()).append("</td>\n");
                sb.append("            <td>\n");
                sb.append("                <a href=\"/admin/users/edit?id=").append(u.getId()).append("\">Edit</a>\n");
                sb.append("                <a href=\"/admin/users/delete?id=").append(u.getId()).append("\" onclick='return confirm(\"Delete user?\");'>Delete</a>\n");
                sb.append("            </td>\n");
                sb.append("        </tr>\n");
            }
            sb.append("    </table>\n");
            sb.append("</div>\n");
            sb.append("</body>\n");
            sb.append("</html>");
            sendResponse(exchange, 200, sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "Database error");
        }
    }
}