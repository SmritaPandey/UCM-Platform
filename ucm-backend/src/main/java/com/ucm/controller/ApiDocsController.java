package com.ucm.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Native Java API Documentation Controller
 * Zero external dependencies — replaces Swagger/SpringDoc.
 * Serves both JSON API catalog and interactive HTML documentation.
 */
@RestController
@RequestMapping("/api/docs")
public class ApiDocsController {

    private final RequestMappingHandlerMapping handlerMapping;

    public ApiDocsController(@Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    /** JSON API catalog — lists all API endpoints */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getApiCatalog() {
        Map<String, Object> catalog = new LinkedHashMap<>();
        catalog.put("platform", "UCM — Universal Consent & Trust Operating System");
        catalog.put("version", "2.0.0");
        catalog.put("compliance", List.of("DPDP Act 2023", "ISO 27001", "ISO 27701", "ISO 31000", "GDPR-Interop"));
        catalog.put("generatedAt", LocalDateTime.now().toString());
        catalog.put("totalEndpoints", 0);

        List<Map<String, Object>> endpoints = new ArrayList<>();
        Map<RequestMappingInfo, HandlerMethod> methods = handlerMapping.getHandlerMethods();

        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : methods.entrySet()) {
            RequestMappingInfo info = entry.getKey();
            HandlerMethod hm = entry.getValue();

            // Skip Spring's internal error handlers and this docs controller itself
            String className = hm.getBeanType().getSimpleName();
            if (className.equals("BasicErrorController")) continue;

            Set<String> patterns = info.getPatternValues();
            Set<String> httpMethods = info.getMethodsCondition().getMethods()
                    .stream().map(Enum::name).collect(Collectors.toSet());
            if (httpMethods.isEmpty()) httpMethods = Set.of("GET");

            for (String pattern : patterns) {
                for (String method : httpMethods) {
                    Map<String, Object> ep = new LinkedHashMap<>();
                    ep.put("method", method);
                    ep.put("path", pattern);
                    ep.put("controller", className);
                    ep.put("handler", hm.getMethod().getName());
                    ep.put("module", classifyModule(pattern));

                    // Extract parameters
                    List<Map<String, String>> params = new ArrayList<>();
                    for (Parameter p : hm.getMethod().getParameters()) {
                        Map<String, String> param = new LinkedHashMap<>();
                        param.put("name", p.getName());
                        param.put("type", p.getType().getSimpleName());
                        if (p.isAnnotationPresent(PathVariable.class)) param.put("in", "path");
                        else if (p.isAnnotationPresent(RequestBody.class)) param.put("in", "body");
                        else if (p.isAnnotationPresent(RequestParam.class)) param.put("in", "query");
                        else param.put("in", "other");
                        params.add(param);
                    }
                    if (!params.isEmpty()) ep.put("parameters", params);
                    endpoints.add(ep);
                }
            }
        }

        // Sort by path, then method
        endpoints.sort(Comparator.comparing((Map<String, Object> e) -> (String) e.get("path"))
                .thenComparing(e -> (String) e.get("method")));

        catalog.put("totalEndpoints", endpoints.size());

        // Group by module
        Map<String, List<Map<String, Object>>> grouped = endpoints.stream()
                .collect(Collectors.groupingBy(e -> (String) e.get("module"), LinkedHashMap::new, Collectors.toList()));
        catalog.put("modules", grouped);

        return ResponseEntity.ok(catalog);
    }

    /** Interactive HTML API documentation page — no external dependencies */
    @GetMapping(value = "/ui", produces = "text/html")
    public ResponseEntity<String> getApiDocsUI() {
        // Get endpoints for HTML rendering
        List<Map<String, Object>> endpoints = new ArrayList<>();
        Map<RequestMappingInfo, HandlerMethod> methods = handlerMapping.getHandlerMethods();

        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : methods.entrySet()) {
            HandlerMethod hm = entry.getValue();
            String className = hm.getBeanType().getSimpleName();
            if (className.equals("BasicErrorController")) continue;

            RequestMappingInfo info = entry.getKey();
            Set<String> patterns = info.getPatternValues();
            Set<String> httpMethods = info.getMethodsCondition().getMethods()
                    .stream().map(Enum::name).collect(Collectors.toSet());
            if (httpMethods.isEmpty()) httpMethods = Set.of("GET");

            for (String pattern : patterns) {
                for (String method : httpMethods) {
                    Map<String, Object> ep = new LinkedHashMap<>();
                    ep.put("method", method);
                    ep.put("path", pattern);
                    ep.put("controller", className);
                    ep.put("handler", hm.getMethod().getName());
                    ep.put("module", classifyModule(pattern));

                    List<String> paramDescs = new ArrayList<>();
                    for (Parameter p : hm.getMethod().getParameters()) {
                        String loc = "other";
                        if (p.isAnnotationPresent(PathVariable.class)) loc = "path";
                        else if (p.isAnnotationPresent(RequestBody.class)) loc = "body";
                        else if (p.isAnnotationPresent(RequestParam.class)) loc = "query";
                        paramDescs.add(p.getName() + " (" + p.getType().getSimpleName() + ", " + loc + ")");
                    }
                    ep.put("params", paramDescs);
                    endpoints.add(ep);
                }
            }
        }

        endpoints.sort(Comparator.comparing((Map<String, Object> e) -> (String) e.get("module"))
                .thenComparing(e -> (String) e.get("path"))
                .thenComparing(e -> (String) e.get("method")));

        Map<String, List<Map<String, Object>>> grouped = endpoints.stream()
                .collect(Collectors.groupingBy(e -> (String) e.get("module"), LinkedHashMap::new, Collectors.toList()));

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='utf-8'>");
        sb.append("<meta name='viewport' content='width=device-width,initial-scale=1'>");
        sb.append("<title>UCM API Documentation</title>");
        sb.append("<style>");
        sb.append("*{box-sizing:border-box;margin:0;padding:0}");
        sb.append("body{font-family:'Segoe UI',system-ui,-apple-system,sans-serif;background:#0f172a;color:#e2e8f0;line-height:1.6}");
        sb.append(".header{background:linear-gradient(135deg,#1e293b,#334155);border-bottom:1px solid #475569;padding:24px 32px}");
        sb.append(".header h1{font-size:24px;font-weight:700;background:linear-gradient(135deg,#60a5fa,#a78bfa);-webkit-background-clip:text;-webkit-text-fill-color:transparent}");
        sb.append(".header p{color:#94a3b8;font-size:13px;margin-top:4px}");
        sb.append(".badges{display:flex;gap:8px;margin-top:12px;flex-wrap:wrap}");
        sb.append(".badge{padding:3px 10px;border-radius:4px;font-size:10px;font-weight:700;background:rgba(59,130,246,0.15);color:#60a5fa;border:1px solid rgba(59,130,246,0.3)}");
        sb.append(".badge.green{background:rgba(16,185,129,0.15);color:#34d399;border-color:rgba(16,185,129,0.3)}");
        sb.append(".content{max-width:1200px;margin:0 auto;padding:24px 32px}");
        sb.append(".stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:16px;margin-bottom:32px}");
        sb.append(".stat-card{background:#1e293b;border:1px solid #334155;border-radius:12px;padding:16px}");
        sb.append(".stat-card .label{font-size:11px;color:#64748b;text-transform:uppercase;letter-spacing:1px}");
        sb.append(".stat-card .value{font-size:28px;font-weight:700;color:#60a5fa;margin-top:4px}");
        sb.append(".module{margin-bottom:24px}");
        sb.append(".module-title{font-size:16px;font-weight:700;padding:12px 16px;background:linear-gradient(135deg,#1e293b,#0f172a);border:1px solid #334155;border-radius:10px 10px 0 0;display:flex;align-items:center;gap:8px}");
        sb.append(".module-title .dot{width:8px;height:8px;border-radius:50%;background:#60a5fa}");
        sb.append(".endpoint{display:flex;align-items:center;gap:12px;padding:10px 16px;border:1px solid #1e293b;border-top:none;background:#0f172a;transition:background 0.2s}");
        sb.append(".endpoint:hover{background:#1e293b}");
        sb.append(".endpoint:last-child{border-radius:0 0 10px 10px}");
        sb.append(".method{font-size:11px;font-weight:800;padding:3px 8px;border-radius:4px;min-width:52px;text-align:center;font-family:monospace}");
        sb.append(".GET{background:rgba(16,185,129,0.15);color:#34d399}.POST{background:rgba(59,130,246,0.15);color:#60a5fa}");
        sb.append(".PUT{background:rgba(245,158,11,0.15);color:#fbbf24}.DELETE{background:rgba(239,68,68,0.15);color:#f87171}");
        sb.append(".PATCH{background:rgba(168,85,247,0.15);color:#c084fc}");
        sb.append(".path{font-family:'Cascadia Code','Fira Code',monospace;font-size:13px;color:#e2e8f0;flex:1}");
        sb.append(".handler{font-size:11px;color:#64748b}");
        sb.append(".params{font-size:10px;color:#475569;margin-left:8px}");
        sb.append(".footer{text-align:center;padding:32px;color:#475569;font-size:11px;border-top:1px solid #1e293b;margin-top:32px}");
        sb.append(".toc{background:#1e293b;border:1px solid #334155;border-radius:12px;padding:16px;margin-bottom:24px}");
        sb.append(".toc h3{font-size:13px;color:#94a3b8;margin-bottom:8px}");
        sb.append(".toc a{color:#60a5fa;text-decoration:none;font-size:12px;display:inline-block;margin:2px 8px}");
        sb.append(".toc a:hover{text-decoration:underline}");
        sb.append("</style></head><body>");

        // Header
        sb.append("<div class='header'>");
        sb.append("<h1>UCM — Universal Trust Operating System</h1>");
        sb.append("<p>Native API Documentation — Zero External Dependencies • Production-Grade • DPDP Act 2023 Compliant</p>");
        sb.append("<div class='badges'>");
        sb.append("<span class='badge green'>").append(endpoints.size()).append(" Endpoints</span>");
        sb.append("<span class='badge'>").append(grouped.size()).append(" Modules</span>");
        sb.append("<span class='badge'>DPDP Act 2023</span><span class='badge'>ISO 27001</span><span class='badge'>GDPR-Interop</span>");
        sb.append("<span class='badge green'>v2.0.0</span>");
        sb.append("</div></div>");

        // Content
        sb.append("<div class='content'>");

        // Stats
        sb.append("<div class='stats'>");
        sb.append("<div class='stat-card'><div class='label'>Total Endpoints</div><div class='value'>").append(endpoints.size()).append("</div></div>");
        sb.append("<div class='stat-card'><div class='label'>Modules</div><div class='value'>").append(grouped.size()).append("</div></div>");
        sb.append("<div class='stat-card'><div class='label'>GET Endpoints</div><div class='value'>").append(endpoints.stream().filter(e -> "GET".equals(e.get("method"))).count()).append("</div></div>");
        sb.append("<div class='stat-card'><div class='label'>POST Endpoints</div><div class='value'>").append(endpoints.stream().filter(e -> "POST".equals(e.get("method"))).count()).append("</div></div>");
        sb.append("</div>");

        // Table of contents
        sb.append("<div class='toc'><h3>📑 Modules</h3>");
        for (String mod : grouped.keySet()) {
            sb.append("<a href='#").append(mod.replace(" ", "-")).append("'>").append(mod)
              .append(" (").append(grouped.get(mod).size()).append(")</a>");
        }
        sb.append("</div>");

        // Endpoints by module
        for (Map.Entry<String, List<Map<String, Object>>> group : grouped.entrySet()) {
            sb.append("<div class='module' id='").append(group.getKey().replace(" ", "-")).append("'>");
            sb.append("<div class='module-title'><span class='dot'></span>").append(group.getKey())
              .append(" <span style='font-size:11px;color:#64748b;font-weight:400'>(")
              .append(group.getValue().size()).append(" endpoints)</span></div>");

            for (Map<String, Object> ep : group.getValue()) {
                String method = (String) ep.get("method");
                @SuppressWarnings("unchecked")
                List<String> params = (List<String>) ep.get("params");

                sb.append("<div class='endpoint'>");
                sb.append("<span class='method ").append(method).append("'>").append(method).append("</span>");
                sb.append("<span class='path'>").append(ep.get("path")).append("</span>");
                sb.append("<span class='handler'>").append(ep.get("controller")).append(".").append(ep.get("handler")).append("()</span>");
                if (params != null && !params.isEmpty()) {
                    sb.append("<span class='params'>").append(String.join(", ", params)).append("</span>");
                }
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        // Footer
        sb.append("<div class='footer'>UCM v2.0.0 — Native Java API Documentation<br>");
        sb.append("No external dependencies (Swagger-free) • Generated at ").append(LocalDateTime.now()).append("</div>");
        sb.append("</div></body></html>");

        return ResponseEntity.ok(sb.toString());
    }

    /** Classify an endpoint path into its logical module */
    private String classifyModule(String path) {
        if (path.contains("/ledger")) return "Consent Ledger Network";
        if (path.contains("/credit-score")) return "Consent Credit Score";
        if (path.contains("/ndce")) return "NDCE — Compliance Exchange";
        if (path.contains("/pet")) return "Privacy Enhancing Technology";
        if (path.contains("/ai-governance")) return "AI Governance Engine";
        if (path.contains("/wallet")) return "Consent Wallet";
        if (path.contains("/notifications")) return "Consent Notifications";
        if (path.contains("/interop")) return "Global Interoperability";
        if (path.contains("/security")) return "Quantum-Safe Security";
        if (path.contains("/performance")) return "Performance & Scale";
        if (path.contains("/consent")) return "Consent Management";
        if (path.contains("/breach")) return "Breach Notification";
        if (path.contains("/policies") || path.contains("/policy")) return "Policy Engine";
        if (path.contains("/audit")) return "Audit Trail";
        if (path.contains("/grievance")) return "Grievance Center";
        if (path.contains("/sector")) return "Sector Management";
        if (path.contains("/compliance")) return "Compliance Mapping";
        if (path.contains("/platform")) return "Platform Core";
        if (path.contains("/auth") || path.contains("/users")) return "Authentication";
        if (path.contains("/docs")) return "API Documentation";
        return "System";
    }
}
