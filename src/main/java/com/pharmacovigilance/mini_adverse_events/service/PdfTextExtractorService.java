package com.pharmacovigilance.mini_adverse_events.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfTextExtractorService {

    public String extractText(MultipartFile file) throws IOException {
        Path tempPdf = Files.createTempFile("icsr-pdf-", ".pdf");
        try {
            file.transferTo(tempPdf.toFile());
            PagePdfDocumentReader reader = new PagePdfDocumentReader(new FileSystemResource(tempPdf));
            List<Document> pages = reader.get();
            return pages.stream()
                    .map(Document::getText)
                    .filter(text -> text != null && !text.isBlank())
                    .collect(Collectors.joining("\n\n"))
                    .trim();
        } finally {
            Files.deleteIfExists(tempPdf);
        }
    }
}
