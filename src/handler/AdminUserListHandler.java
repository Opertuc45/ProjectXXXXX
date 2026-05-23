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
            sb.append("<!DOCTYPE html><html><head><title>Admin - Users</title></head><body>");
            sb.append("<h1>Users</h1><a href='/admin/users/create'>Create New User</a> | ");
            sb.append("<a href='/admin/products'>Manage Products</a> | ");
            sb.append("<a href='/logout'>Logout</a><hr>");
            sb.append("<table border='1'><tr><th>ID</th><th>Username</th><th>Role</th><th>Actions</th></tr>");
            for (User u : users) {
                sb.append("<tr>");
                sb.append("<td>").append(u.getId()).append("</td>");
                sb.append("<td>").append(u.getUsername()).append("</td>");
                sb.append("<td>").append(u.getRole()).append("</td>");
                sb.append("<td><a href='/admin/users/edit?id=").append(u.getId()).append("'>Edit</a> ");
                sb.append("<a href='/admin/users/delete?id=").append(u.getId()).append("' onclick='return confirm(\"Delete?\")'>Delete</a></td>");
                sb.append("</tr>");
            }
            sb.append("</table></body></html>");
            sendResponse(exchange, 200, sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "DB error");
        }
    }
}
