package com.pharmacovigilance.mini_adverse_events.service;

import com.pharmacovigilance.mini.model.AdverseEventExtraction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AdverseEventExtractionService {

    private static final String SYSTEM_PROMPT = """
        You are a pharmacovigilance data-extraction pipeline.
        Extract structured adverse-event fields strictly from the provided narrative.
        Rules:
        - Do not invent drug names, dates, dosages, or outcomes not supported by the text.
        - Use UNKNOWN for seriousness if hospitalization, life-threatening status, disability, or death is not stated.
        - List any key fields absent from the narrative in missingFields.
        """;

    private final ChatClient chatClient;

    public AdverseEventExtractionService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }

    public AdverseEventExtraction extract(String narrative) {
        return chatClient.prompt()
                .user(u -> u.text("""
                    Extract structured fields from this medicine side-effect report:
                    ---
                    {narrative}
                    ---
                    """).param("narrative", narrative))
                .call()
                .entity(AdverseEventExtraction.class);
    }
}
