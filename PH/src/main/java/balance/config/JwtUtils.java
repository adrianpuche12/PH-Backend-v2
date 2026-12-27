package balance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Base64;
import java.util.Map;

public final class JwtUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JwtUtils() {}

    @SuppressWarnings("unchecked")
    public static String extractUsername(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        try {
            String token = authHeader.substring(7);
            String[] parts = token.split("\\.");
            if (parts.length < 2) return null;
            String padded = parts[1];
            int mod = padded.length() % 4;
            if (mod == 2) padded += "==";
            else if (mod == 3) padded += "=";
            byte[] decoded = Base64.getUrlDecoder().decode(padded);
            Map<String, Object> claims = MAPPER.readValue(decoded, Map.class);
            Object username = claims.get("preferred_username");
            return username != null ? username.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
