package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.ProductDao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminProductDeleteHandler extends BaseHandler {

    private final ProductDao productDao = new ProductDao();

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
            productDao.delete(id);
            redirect(exchange, "/admin/products");
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "Error deleting product");
        }
    }
}
