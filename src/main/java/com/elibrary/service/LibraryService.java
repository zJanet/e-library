package com.elibrary.service;

import com.elibrary.domain.*;
import com.elibrary.dto.*;
import com.elibrary.exception.*;
import com.elibrary.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibraryService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final PublicationRepository publicationRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public LibraryService(PublicationRepository publicationRepository,
                          BorrowRecordRepository borrowRecordRepository) {
        this.publicationRepository = publicationRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    // 1. browse book/journal (support pagination, filter by type, search by keyword)
    @Transactional(readOnly = true)
    public Page<PublicationSummaryResponse> browsePublications(PublicationType type, String keyword, Pageable pageable) {
        String sanitizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return publicationRepository.searchPublications(type, sanitizedKeyword, pageable)
                .map(PublicationSummaryResponse::from);
    }

    // 2. get publication details
    @Transactional(readOnly = true)
    public PublicationDetailResponse getPublicationDetails(Long publicationId) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publication not found with id: " + publicationId));
        return PublicationDetailResponse.from(publication);
    }

    // 3. borrow
    @Transactional
    public BorrowRecordResponse borrowPublication(String userId, Long publicationId) {
        validateUserId(userId);

        if (borrowRecordRepository.existsByUserIdAndPublicationIdAndStatus(userId, publicationId, BorrowStatus.BORROWED)) {
            throw new BusinessRuleException("User already has an active borrow for this publication.");
        }

        Publication publication = publicationRepository.findByIdWithLock(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publication not found with id: " + publicationId));

        publication.borrowCopy();

        BorrowRecord record = new BorrowRecord(userId, publication, DEFAULT_LOAN_DAYS);
        BorrowRecord savedRecord = borrowRecordRepository.save(record);

        return BorrowRecordResponse.from(savedRecord);
    }

    // 4. return
    @Transactional
    public BorrowRecordResponse returnPublication(String userId, Long publicationId) {
        validateUserId(userId);

        BorrowRecord record = borrowRecordRepository
                .findByUserIdAndPublicationIdAndStatus(userId, publicationId, BorrowStatus.BORROWED)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active borrow record found for user " + userId + " and publication " + publicationId));

        Publication publication = publicationRepository.findByIdWithLock(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Publication not found with id: " + publicationId));

        record.markReturned();
        publication.returnCopy();

        return BorrowRecordResponse.from(record);
    }

    // 5. check user's e-book borrow history
    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getCurrentlyBorrowed(String userId) {
        validateUserId(userId);
        return borrowRecordRepository
                .findAllByUserIdAndStatusOrderByBorrowedAtDesc(userId, BorrowStatus.BORROWED)
                .stream()
                .map(BorrowRecordResponse::from)
                .toList();
    }

    private void validateUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new BusinessRuleException("Header 'X-User-Id' must not be blank.");
        }
    }
}
