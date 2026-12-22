package com.consultastro.consultastro_backend.content;

import com.consultastro.consultastro_backend.common.ApiException;
import com.consultastro.consultastro_backend.common.Audit;
import com.consultastro.consultastro_backend.common.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

/** Owner-editable configuration. Secrets never live here; they come from the environment. */
@Service
@RequiredArgsConstructor
public class Settings {

    /** Defaults make a fresh install usable, and keep unknown contact details empty instead of invented. */
    private static final Map<String, String> DEFAULTS = Map.of(
            "site", """
                    {"brand":"consultASTRO","logoUrl":"","faviconUrl":"","email":"","phone":"","whatsapp":"","address":"","taxId":"","currency":"INR","timezone":"Asia/Kolkata",
                     "social":{"instagram":"","youtube":"","facebook":"","x":""},"bookingPolicy":"","refundPolicy":"",
                     "maintenance":false,"maintenanceMessage":"","flags":{"ai":true,"kundli":true,"matching":true,"booking":true}}""",
            "homepage", """
                    {"banner":{"enabled":false,"text":"","link":""},
                     "hero":{"title":"Decode Your Destiny.","titleAccent":"Understand Your Universe.","subtitle":"Ancient Vedic Wisdom Meets Artificial Intelligence.","show3d":true,
                       "ctas":[{"label":"Generate Your Kundli","to":"/kundli"},{"label":"Explore AI Astrology","to":"/ai-astrology"},{"label":"Book Expert Consultation","to":"/services"}]},
                     "sections":[{"id":"today","enabled":true},{"id":"explorer","enabled":true},{"id":"services","enabled":true},{"id":"stats","enabled":true},{"id":"nakshatras","enabled":true},{"id":"articles","enabled":true},{"id":"testimonials","enabled":true},{"id":"faq","enabled":true}],
                     "stats":[],"testimonials":[],"faq":[],"footerText":""}""",
            "seo", """
                    {"titleSuffix":" | consultASTRO","defaultDescription":"Vedic Kundli, dasha and compatibility calculations with AI explanations and human consultations.","defaultImage":"","allowIndexing":true,"extraSitemapPaths":[]}""",
            "astrology", """
                    {"ayanamsas":["LAHIRI","RAMAN","KRISHNAMURTI"],"defaultAyanamsa":"LAHIRI","chartStyles":["north","south","east"],"vargas":["D1","D9","D10","D7","D12"]}""",
            "ai", """
                    {"enabled":true,"provider":"anthropic","model":"claude-sonnet-5-6","maxTokens":1200,"dailyLimit":20,"inputPricePerMillion":0,"outputPricePerMillion":0,"languages":["en","hi"]}""");

    private final Db db;
    private final JsonMapper json;
    private final Audit audit;

    public JsonNode get(String name) {
        String fallback = DEFAULTS.get(name);
        if (fallback == null) throw ApiException.notFound("This setting");
        return json.readTree(db.one("SELECT value FROM settings WHERE name = ?", name).map(r -> (String) r.get("value")).orElse(fallback));
    }

    @Transactional
    public JsonNode put(String name, JsonNode value) {
        JsonNode before = get(name);
        if (!value.isObject()) throw ApiException.bad("The setting must be an object");
        for (String field : before.propertyNames()) if (!value.has(field)) throw ApiException.bad("\"" + field + "\" is missing");
        if (name.equals("ai")) {
            if (!java.util.Set.of("anthropic", "openai").contains(value.path("provider").asString(""))) throw ApiException.bad("The provider must be anthropic or openai");
            if (value.path("maxTokens").asInt(0) < 100 || value.path("maxTokens").asInt(0) > 8000) throw ApiException.bad("The response limit must be between 100 and 8000 tokens");
            if (value.path("dailyLimit").asInt(-1) < 0) throw ApiException.bad("The daily limit cannot be negative");
        }
        db.update("INSERT INTO settings (name, value) VALUES (?, ?) ON DUPLICATE KEY UPDATE value = VALUES(value)", name, json.writeValueAsString(value));
        audit.log("SETTINGS_UPDATED", "settings", name, before, value);
        return value;
    }
}
