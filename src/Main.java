import com.sun.net.httpserver.HttpServer;
import config.Database;
import handler.*;

import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        Database.initTables(); // создание таблиц и admin

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Регистрация обработчиков
        server.createContext("/login", new LoginHandler());
        server.createContext("/logout", new LogoutHandler());

        // Админка: пользователи
        server.createContext("/admin/users", new AdminUserListHandler());
        server.createContext("/admin/users/create", new AdminUserCreateHandler());
        server.createContext("/admin/users/edit", new AdminUserEditHandler());
        server.createContext("/admin/users/delete", new AdminUserDeleteHandler());

        // Админка: продукты
        server.createContext("/admin/products", new AdminProductListHandler());
        server.createContext("/admin/products/create", new AdminProductCreateHandler());
        server.createContext("/admin/products/edit", new AdminProductEditHandler());
        server.createContext("/admin/products/delete", new AdminProductDeleteHandler());

        // Обработчик для CSS (статический файл)
        server.createContext("/style.css", new StaticHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on http://localhost:8080/login");
    }
}