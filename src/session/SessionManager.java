package session;

import model.User;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    // Хранилище сессий: sessionId -> User
    private static final Map<String, User> sessions = new ConcurrentHashMap<>();

    // Создать новую сессию для пользователя, вернуть sessionId
    public static String createSession(User user) {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, user);
        return sessionId;
    }

    // Получить пользователя по sessionId (или null, если сессии нет)
    public static User getUser(String sessionId) {
        return sessions.get(sessionId);
    }

    // Удалить сессию (выход)
    public static void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
    }

    // Проверить, существует ли сессия
    public static boolean isValid(String sessionId) {
        return sessions.containsKey(sessionId);
    }
}
