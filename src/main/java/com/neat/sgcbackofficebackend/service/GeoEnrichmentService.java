package com.neat.sgcbackofficebackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neat.sgcbackofficebackend.entity.AttendanceGeoEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Enriquece evento de geo com dados do IP via ip-api.com (sem chave; apenas para dev/homolog).
 */
@Service
public class GeoEnrichmentService {

    private static final String IP_API_TEMPLATE = "http://ip-api.com/json/%s?fields=status,message,country,regionName,city,lat,lon,isp,org,mobile,proxy,hosting";

    /** Instância local: evita depender de bean {@code ObjectMapper} (nem sempre exposto no contexto). */
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void enrichFromIp(AttendanceGeoEvent event, String clientIp) {
        if (clientIp == null || clientIp.isBlank()) {
            return;
        }
        event.setIpAddress(clientIp);
        if (isLocalOrUnknown(clientIp)) {
            return;
        }
        try {
            String url = String.format(IP_API_TEMPLATE, clientIp.trim());
            String body = RestClient.create().get().uri(url).retrieve().body(String.class);
            if (body == null) {
                return;
            }
            JsonNode root = objectMapper.readTree(body);
            if (!"success".equals(root.path("status").asText())) {
                return;
            }
            event.setIpCountry(text(root, "country"));
            event.setIpRegion(text(root, "regionName"));
            event.setIpCity(text(root, "city"));
            if (root.hasNonNull("lat")) {
                event.setIpLatitude(root.get("lat").asDouble());
            }
            if (root.hasNonNull("lon")) {
                event.setIpLongitude(root.get("lon").asDouble());
            }
            event.setIsp(text(root, "isp"));
            event.setIpOrganization(text(root, "org"));
            boolean mobile = root.path("mobile").asBoolean(false);
            boolean proxy = root.path("proxy").asBoolean(false);
            boolean hosting = root.path("hosting").asBoolean(false);
            event.setVpn(proxy || hosting);
            if (mobile) {
                event.setConnectionType("mobile");
            } else {
                event.setConnectionType("fixed");
            }
            event.setRawPayload(body);
        } catch (RestClientException | java.io.IOException ignored) {
            // mantém apenas IP preenchido
        }
    }

    private static boolean isLocalOrUnknown(String ip) {
        return ip.startsWith("127.") || ip.equals("0:0:0:0:0:0:0:1") || "::1".equals(ip) || ip.equals("unknown");
    }

    private static String text(JsonNode root, String field) {
        JsonNode n = root.get(field);
        return n != null && !n.isNull() ? n.asText() : null;
    }
}
