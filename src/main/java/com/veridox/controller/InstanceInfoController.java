package com.veridox.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InstanceInfoController {

    private final String hostInstanceId;
    private final String hostAvailabilityZone;
    private final String hostPrivateIp;

    public InstanceInfoController(
            @Value("${HOST_INSTANCE_ID:}") String hostInstanceId,
            @Value("${HOST_AVAILABILITY_ZONE:local}") String hostAvailabilityZone,
            @Value("${HOST_PRIVATE_IP:}") String hostPrivateIp) {
        this.hostInstanceId = hostInstanceId;
        this.hostAvailabilityZone = hostAvailabilityZone;
        this.hostPrivateIp = hostPrivateIp;
    }

    @GetMapping("/instance-info")
    public ResponseEntity<Map<String, String>> getInstanceInfo() {
        InetAddress localHost = resolveLocalHost();
        String containerHostname = localHost != null ? localHost.getHostName() : "unknown";
        String containerIp = localHost != null ? localHost.getHostAddress() : "unknown";

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("instanceId", hasText(hostInstanceId) ? hostInstanceId : containerHostname);
        payload.put("availabilityZone", hasText(hostAvailabilityZone) ? hostAvailabilityZone : "local");
        payload.put("privateIp", hasText(hostPrivateIp) ? hostPrivateIp : containerIp);
        payload.put("containerHostname", containerHostname);
        payload.put("timestamp", Instant.now().toString());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(payload);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private InetAddress resolveLocalHost() {
        try {
            return InetAddress.getLocalHost();
        } catch (Exception ex) {
            return null;
        }
    }
}
