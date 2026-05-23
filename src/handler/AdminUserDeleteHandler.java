package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.UserDao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminUserDeleteHandler extends BaseHandler {

    private final UserDao userDao = new UserDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
        String idStr = params.get("id");
        if (idStr == null) {
            sendResponse(exchange, 400, "Missing id");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            userDao.delete(id);
            redirect(exchange, "/admin/users");
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "Error deleting user");
        }
    }
}
