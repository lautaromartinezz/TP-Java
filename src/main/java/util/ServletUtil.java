package util;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ServletUtil {

    public static Map<String, String[]> parseBody(HttpServletRequest request) {
        Map<String, String[]> result = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (Exception e) {
            AppLogger.warn(ServletUtil.class, "Error leyendo body: " + e.getMessage());
        }

        if (sb.length() == 0) {
            return result;
        }

        Map<String, java.util.ArrayList<String>> temp = new HashMap<>();
        String[] pairs = sb.toString().split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                temp.computeIfAbsent(key, k -> new java.util.ArrayList<String>()).add(value);
            }
        }

        for (Map.Entry<String, java.util.ArrayList<String>> entry : temp.entrySet()) {
            result.put(entry.getKey(), entry.getValue().toArray(new String[0]));
        }
        return result;
    }

    public static String getParam(Map<String, String[]> map, String name) {
        String[] values = map.get(name);
        if (values == null || values.length == 0) {
            return null;
        }
        return values[0];
    }

    public static String[] getParamValues(Map<String, String[]> map, String name) {
        return map.get(name);
    }

    public static Integer parseInt(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
