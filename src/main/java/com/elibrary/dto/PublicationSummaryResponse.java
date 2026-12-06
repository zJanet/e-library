package com.elibrary.dto;

import com.elibrary.domain.Publication;
import com.elibrary.domain.PublicationType;

public record PublicationSummaryResponse(
        Long id,
        String title,
        String author,
        PublicationType type,
        int availableCopies,
        int totalCopies
) {
    public static PublicationSummaryResponse from(Publication p) {
        return new PublicationSummaryResponse(
                p.getId(), p.getTitle(), p.getAuthor(), p.getType(),
                p.getAvailableCopies(), p.getTotalCopies()
        );
    }
}
