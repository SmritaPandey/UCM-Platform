package com.ucm.controller;

import com.ucm.service.ConsentWalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/wallet")
public class WalletController {

    private final ConsentWalletService service;
    public WalletController(ConsentWalletService service) { this.service = service; }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.getOrCreateWallet(
            Long.valueOf(req.get("principalId").toString()), (String) req.get("principalName")));
    }

    @GetMapping("/{walletId}")
    public ResponseEntity<?> getById(@PathVariable String walletId) {
        return service.getByWalletId(walletId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/principal/{id}")
    public ResponseEntity<?> getByPrincipal(@PathVariable Long id) {
        return service.getByPrincipal(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(service.getAllWallets()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
