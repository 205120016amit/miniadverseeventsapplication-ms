package com.pharmacovigilance.mini_adverse_events.controller;

import com.pharmacovigilance.mini.api.ApiApi;
import com.pharmacovigilance.mini.model.AdverseEventExtraction;
import com.pharmacovigilance.mini.model.AdverseEventRequest;
import com.pharmacovigilance.mini_adverse_events.service.AdverseEventExtractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdverseEventController implements ApiApi {

    private final AdverseEventExtractionService extractionService;

    public AdverseEventController(AdverseEventExtractionService extractionService) {
        this.extractionService = extractionService;
    }

    @Override
    public ResponseEntity<AdverseEventExtraction> extractAdverseEvent(AdverseEventRequest request) {
        AdverseEventExtraction result = extractionService.extract(request.getNarrative());
        return ResponseEntity.ok(result);
    }
}
