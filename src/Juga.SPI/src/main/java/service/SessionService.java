package service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.AuthenticationContext;
import org.keycloak.sessions.AuthenticationSessionModel;

public class SessionService {
    private static final String KEY = "authenticationContext";
    private static final ObjectMapper objectMapper = new ObjectMapper();


    private static void set(AuthenticationSessionModel session, String key, Object value) {
        try {
            if (key == null || key.isEmpty() || key.isBlank()) {
                return;
            }
            session.setAuthNote(key, objectMapper.writeValueAsString(value));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static <T> T get(AuthenticationSessionModel session, String key, Class<T> valueType) {
        try {
            String content = session.getAuthNote(key);
            if (content == null || content.isEmpty() || content.isBlank()) {
                return null;
            }
            return objectMapper.readValue(content, valueType);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static AuthenticationContext getAuthenticationContext(AuthenticationSessionModel session) {
        return get(session, KEY, AuthenticationContext.class);
    }

    public static void set(AuthenticationSessionModel session, AuthenticationContext value) {
        set(session, KEY, value);
    }
}
