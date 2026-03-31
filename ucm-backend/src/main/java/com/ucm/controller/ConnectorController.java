package com.ucm.controller;

import com.ucm.model.ApiConnector;
import com.ucm.service.ConnectorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/connectors")
@CrossOrigin(origins = "*")
public class ConnectorController {

    private final ConnectorService connectorService;

    public ConnectorController(ConnectorService connectorService) {
        this.connectorService = connectorService;
    }

    @PostMapping
    public ResponseEntity<ApiConnector> register(@RequestBody ApiConnector connector) {
        return ResponseEntity.ok(connectorService.register(connector));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(connectorService.getDashboard());
    }

    @GetMapping("/{connectorId}")
    public ResponseEntity<ApiConnector> getById(@PathVariable String connectorId) {
        return connectorService.getById(connectorId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sector/{sectorCode}")
    public ResponseEntity<?> getBySector(@PathVariable String sectorCode) {
        return ResponseEntity.ok(connectorService.listBySector(sectorCode));
    }

    @PostMapping("/{connectorId}/test")
    public ResponseEntity<Map<String, Object>> test(@PathVariable String connectorId) {
        return ResponseEntity.ok(connectorService.testConnector(connectorId));
    }

    @PostMapping("/{connectorId}/sync")
    public ResponseEntity<Map<String, Object>> sync(@PathVariable String connectorId) {
        return ResponseEntity.ok(connectorService.triggerSync(connectorId));
    }
}
