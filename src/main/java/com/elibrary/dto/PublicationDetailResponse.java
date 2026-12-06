package com.elibrary.dto;

import com.elibrary.domain.Publication;
import com.elibrary.domain.PublicationType;
import java.time.LocalDate;

public record PublicationDetailResponse(
        Long id,
        String title,
        String author,
        PublicationType type,
        String isbnOrIssn,
        String description,
        LocalDate publishedDate,
        int availableCopies,
        int totalCopies
) {
    public static PublicationDetailResponse from(Publication p) {
        return new PublicationDetailResponse(
                p.getId(), p.getTitle(), p.getAuthor(), p.getType(),
                p.getIsbnOrIssn(), p.getDescription(), p.getPublishedDate(),
                p.getAvailableCopies(), p.getTotalCopies()
        );
    }
}
