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
                    "<head><title>Create Product</title></head>\n" +
                    "<body>\n" +
                    "    <h2>Create New Product</h2>\n" +
                    "    <form method=\"post\">\n" +
                    "        Name: <input type=\"text\" name=\"name\" required><br>\n" +
                    "        Price: <input type=\"number\" step=\"0.01\" name=\"price\" required><br>\n" +
                    "        <button type=\"submit\">Create</button>\n" +
                    "    </form>\n" +
                    "    <a href=\"/admin/products\">Back</a>\n" +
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