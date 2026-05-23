package handler;

import com.sun.net.httpserver.HttpExchange;
import session.SessionManager;

import java.io.IOException;

public class LogoutHandler extends BaseHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null && cookie.contains("sessionId=")) {
            String sessionId = cookie.split("sessionId=")[1].split(";")[0];
            SessionManager.invalidateSession(sessionId);
        }
        exchange.getResponseHeaders().set("Set-Cookie", "sessionId=; Path=/; Max-Age=0");
        redirect(exchange, "/login");
    }
}
