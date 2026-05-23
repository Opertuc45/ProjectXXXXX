package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.ProductDao;
import model.Product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminProductCreateHandler extends BaseHandler {

    private final ProductDao productDao = new ProductDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            String form = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <title>Create Product</title>\n" +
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
                    "    <h2>Create New Product</h2>\n" +
                    "    <form method=\"post\">\n" +
                    "        <label>Name: <input type=\"text\" name=\"name\" required></label>\n" +
                    "        <label>Price: <input type=\"number\" step=\"0.01\" name=\"price\" required></label>\n" +
                    "        <button type=\"submit\">Create</button>\n" +
                    "    </form>\n" +
                    "    <a href=\"/admin/products\" class=\"back-link\">Back</a>\n" +
                    "</div>\n" +
                    "</body>\n" +
                    "</html>";
            sendResponse(exchange, 200, form);
        } else if ("POST".equalsIgnoreCase(method)) {
            Map<String, String> params = parseFormData(exchange);
            String name = params.get("name");
            double price = Double.parseDouble(params.get("price"));
            try {
                productDao.create(new Product(name, price));
                redirect(exchange, "/admin/products");
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error creating product");
            }
        }
    }
}