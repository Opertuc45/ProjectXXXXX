package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.ProductDao;
import model.Product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class AdminProductEditHandler extends BaseHandler {

    private final ProductDao productDao = new ProductDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
            String idStr = params.get("id");
            if (idStr == null) {
                sendResponse(exchange, 400, "Missing id");
                return;
            }
            try {
                int id = Integer.parseInt(idStr);
                Product product = productDao.getById(id);
                if (product == null) {
                    sendResponse(exchange, 404, "Product not found");
                    return;
                }
                String form = "<!DOCTYPE html>\n" +
                        "<html>\n" +
                        "<head><title>Edit Product</title></head>\n" +
                        "<body>\n" +
                        "    <h2>Edit Product</h2>\n" +
                        "    <form method=\"post\">\n" +
                        "        <input type=\"hidden\" name=\"id\" value=\"" + product.getId() + "\">\n" +
                        "        Name: <input type=\"text\" name=\"name\" value=\"" + escapeHtml(product.getName()) + "\" required><br>\n" +
                        "        Price: <input type=\"number\" step=\"0.01\" name=\"price\" value=\"" + product.getPrice() + "\" required><br>\n" +
                        "        <button type=\"submit\">Update</button>\n" +
                        "    </form>\n" +
                        "    <a href=\"/admin/products\">Back</a>\n" +
                        "</body>\n" +
                        "</html>";
                sendResponse(exchange, 200, form);
            } catch (NumberFormatException | SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error loading product");
            }
        } else if ("POST".equalsIgnoreCase(method)) {
            Map<String, String> params = parseFormData(exchange);
            int id = Integer.parseInt(params.get("id"));
            String name = params.get("name");
            double price = Double.parseDouble(params.get("price"));
            try {
                Product product = productDao.getById(id);
                if (product == null) {
                    sendResponse(exchange, 404, "Product not found");
                    return;
                }
                product.setName(name);
                product.setPrice(price);
                productDao.update(product);
                redirect(exchange, "/admin/products");
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Error updating product");
            }
        }
    }
}
