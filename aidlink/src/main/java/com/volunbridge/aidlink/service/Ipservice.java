package com.volunbridge.aidlink.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.volunbridge.aidlink.dto.Coordinates;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class Ipservice {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 從 HttpServletRequest 中獲取使用者的 IP 地址，並考慮 X-Forwarded-For 標頭。
     * @param request HTTP 請求
     * @return 使用者的 IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        String remoteAddr = "";
        if (request != null) {
            remoteAddr = request.getHeader("X-Forwarded-For");
            if (remoteAddr == null || remoteAddr.isEmpty()) {
                remoteAddr = request.getRemoteAddr();
            }
        }
        return remoteAddr.split(",")[0].trim();
    }

    /**
     * 根據請求獲取使用者的台灣行政區域。
     * @param request HTTP 請求
     * @return 台灣行政區域名稱 (例如 "Taipei City")，如果無法確定則返回 "Unknown"。
     */
    public String getTaiwanRegionFromRequest(HttpServletRequest request) {
        String ip = getClientIp(request);

        if (ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1")) {
            return "Localhost";
        }

        String url = "http://ip-api.com/json/" + ip + "?fields=status,country,regionName";

        try {
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.path("status").asText().equals("success") && root.path("country").asText().equals("Taiwan")) {
                return root.path("regionName").asText();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }

        return "Unknown";
    }

    /**
     * 根據請求獲取使用者的地理經緯度。
     * @param request HTTP 請求
     * @return Coordinates 物件包含經緯度，如果無法確定則返回 null。
     */
    public Coordinates getCoordinatesFromRequest(HttpServletRequest request) {
        String ip = getClientIp(request);

        if (ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1")) {
            // 對於本地請求，可以返回一個預設值或 null
            return null;
        }

        String url = "http://ip-api.com/json/" + ip + "?fields=status,lat,lon";

        try {
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.path("status").asText().equals("success")) {
                double lat = root.path("lat").asDouble();
                double lon = root.path("lon").asDouble();
                return new Coordinates(lat, lon);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        return null;
    }
}
