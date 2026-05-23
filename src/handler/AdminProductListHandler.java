package handler;

import com.sun.net.httpserver.HttpExchange;
import dao.ProductDao;
import model.Product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AdminProductListHandler extends BaseHandler {

    private final ProductDao productDao = new ProductDao();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;

        try {
            List<Product> products = productDao.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html>\n");
            sb.append("<html>\n");
            sb.append("<head>\n");
            sb.append("    <title>Admin - Products</title>\n");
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
            sb.append("    <h1>Products</h1>\n");
            sb.append("    <a href=\"/admin/products/create\" class=\"button\">Create New Product</a><br><br>\n");
            sb.append("<table>\n");
            sb.append(" <thead>\n");
            sb.append(" <tr>\n");
            sb.append("     <th>ID</th><th>Name</th><th>Price</th><th>Actions</th>\n");
            sb.append(" </tr>\n");
            sb.append(" </thead>\n");
            sb.append(" <tbody>\n");
            for (Product p : products) {
                sb.append("        <tr>\n");
                sb.append("            <td>").append(p.getId()).append("</td>\n");
                sb.append("            <td>").append(escapeHtml(p.getName())).append("</td>\n");
                sb.append("            <td>").append(p.getPrice()).append("</td>\n");
                sb.append("            <td>\n");
                sb.append("                <a href=\"/admin/products/edit?id=").append(p.getId()).append("\">Edit</a>\n");
                sb.append("                <a href=\"/admin/products/delete?id=").append(p.getId()).append("\" onclick='return confirm(\"Delete product?\");'>Delete</a>\n");
                sb.append("            </td>\n");
                sb.append("        </tr>\n");
            }
            sb.append(" </tbody>\n");
            sb.append("</table>\n");;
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