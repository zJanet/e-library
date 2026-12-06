package com.elibrary.dto;

import com.elibrary.domain.BorrowRecord;
import com.elibrary.domain.BorrowStatus;
import java.time.LocalDateTime;

public record BorrowRecordResponse(
        Long recordId,
        Long publicationId,
        String publicationTitle,
        BorrowStatus status,
        LocalDateTime borrowedAt,
        LocalDateTime dueAt,
        LocalDateTime returnedAt
) {
    public static BorrowRecordResponse from(BorrowRecord r) {
        return new BorrowRecordResponse(
                r.getId(), r.getPublication().getId(), r.getPublication().getTitle(),
                r.getStatus(), r.getBorrowedAt(), r.getDueAt(), r.getReturnedAt()
        );
    }
}
