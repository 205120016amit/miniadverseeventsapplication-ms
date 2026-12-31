package com.pharmacovigilance.mini_adverse_events.controller;

import com.pharmacovigilance.mini.api.ApiApi;
import com.pharmacovigilance.mini.model.AdverseEventExtraction;
import com.pharmacovigilance.mini.model.AdverseEventRequest;
import com.pharmacovigilance.mini_adverse_events.service.AdverseEventExtractionService;
import com.pharmacovigilance.mini_adverse_events.service.PdfTextExtractorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@RestController
public class AdverseEventController implements ApiApi {

    private final AdverseEventExtractionService extractionService;
    private final PdfTextExtractorService pdfTextExtractorService;

    public AdverseEventController(AdverseEventExtractionService extractionService, PdfTextExtractorService pdfTextExtractorService) {
        this.extractionService = extractionService;
        this.pdfTextExtractorService = pdfTextExtractorService;
    }

    @Override
    public ResponseEntity<AdverseEventExtraction> extractAdverseEvent(AdverseEventRequest request) {
        AdverseEventExtraction result = extractionService.extract(request.getNarrative());
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<AdverseEventExtraction> extractAdverseEventFromPdf(
            MultipartFile file,
            String reportId) {

        validatePdfFile(file);

        final String narrative;
        try {
            narrative = pdfTextExtractorService.extractText(file);
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Failed to read uploaded PDF file",
                    ex);
        }

        if (narrative == null || narrative.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No extractable text found in PDF; OCR or multimodal input is required for scanned files");
        }

        String enrichedNarrative = buildNarrativeWithReportId(reportId, narrative);
        AdverseEventExtraction extraction = extractionService.extract(enrichedNarrative);
        return ResponseEntity.ok(extraction);
    }

    private void validatePdfFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF file must not be empty");
        }

        String filename = file.getOriginalFilename() == null
                ? ""
                : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String contentType = file.getContentType();

        boolean validPdf = MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType)
                || filename.endsWith(".pdf");

        if (!validPdf) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only application/pdf files are supported");
        }
    }

    private String buildNarrativeWithReportId(String reportId, String narrative) {
        if (reportId == null || reportId.isBlank()) {
            return narrative;
        }
        return "Report ID: " + reportId.trim() + "\n\n" + narrative;
    }
}
