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
            sb.append("<!DOCTYPE html><html><head><title>Admin - Products</title></head><body>");
            sb.append("<h1>Products</h1><a href='/admin/products/create'>Create New Product</a> | ");
            sb.append("<a href='/admin/users'>Manage Users</a> | ");
            sb.append("<a href='/logout'>Logout</a><hr>");
            sb.append("<table border='1'>");
            sb.append("<tr><th>ID</th><th>Name</th><th>Price</th><th>Actions</th></tr>");
            for (Product p : products) {
                sb.append("<tr>");
                sb.append("<td>").append(p.getId()).append("</td>");
                sb.append("<td>").append(escapeHtml(p.getName())).append("</td>");
                sb.append("<td>").append(p.getPrice()).append("</td>");
                sb.append("<td>");
                sb.append("<a href='/admin/products/edit?id=").append(p.getId()).append("'>Edit</a> ");
                sb.append("<a href='/admin/products/delete?id=").append(p.getId()).append("' onclick='return confirm(\"Delete?\")'>Delete</a>");
                sb.append("</td>");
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
