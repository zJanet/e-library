package com.elibrary.service;

import com.elibrary.domain.BorrowRecord;
import com.elibrary.domain.BorrowStatus;
import com.elibrary.domain.Publication;
import com.elibrary.domain.PublicationType;
import com.elibrary.dto.BorrowRecordResponse;
import com.elibrary.exception.BusinessRuleException;
import com.elibrary.exception.ResourceNotFoundException;
import com.elibrary.repository.BorrowRecordRepository;
import com.elibrary.repository.PublicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @InjectMocks
    private LibraryService libraryService;

    private Publication sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Publication(
                "Clean Architecture",
                "Robert C. Martin",
                PublicationType.BOOK,
                "978-0134494166",
                "Software design guide",
                LocalDate.of(2017, 9, 20),
                2
        );
    }

    @Test
    @DisplayName("Should successfully borrow a book and decrement available copies")
    void borrowPublication_Success() {
        String userId = "user-001";
        Long pubId = 1L;

        when(borrowRecordRepository.existsByUserIdAndPublicationIdAndStatus(userId, pubId, BorrowStatus.BORROWED))
                .thenReturn(false);
        when(publicationRepository.findByIdWithLock(pubId))
                .thenReturn(Optional.of(sampleBook));
        when(borrowRecordRepository.save(any(BorrowRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BorrowRecordResponse response = libraryService.borrowPublication(userId, pubId);

        assertNotNull(response);
        assertEquals("Clean Architecture", response.publicationTitle());
        assertEquals(BorrowStatus.BORROWED, response.status());
        assertEquals(1, sampleBook.getAvailableCopies()); // 库存从 2 减为 1
        verify(borrowRecordRepository).save(any(BorrowRecord.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when user already borrowed the same publication")
    void borrowPublication_AlreadyBorrowed_ThrowsException() {
        String userId = "user-001";
        Long pubId = 1L;

        when(borrowRecordRepository.existsByUserIdAndPublicationIdAndStatus(userId, pubId, BorrowStatus.BORROWED))
                .thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> libraryService.borrowPublication(userId, pubId));
        verify(publicationRepository, never()).findByIdWithLock(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when no copies are available")
    void borrowPublication_NoCopiesAvailable_ThrowsException() {
        Publication zeroCopyBook = new Publication(
                "Rare Book", "Author", PublicationType.BOOK,
                "123-456", "Desc", LocalDate.now(), 0
        );

        when(borrowRecordRepository.existsByUserIdAndPublicationIdAndStatus("user-001", 1L, BorrowStatus.BORROWED))
                .thenReturn(false);
        when(publicationRepository.findByIdWithLock(1L))
                .thenReturn(Optional.of(zeroCopyBook));

        assertThrows(BusinessRuleException.class, () -> libraryService.borrowPublication("user-001", 1L));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when publication does not exist")
    void getPublicationDetails_NotFound_ThrowsException() {
        when(publicationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> libraryService.getPublicationDetails(999L));
    }

    @Test
    @DisplayName("Should successfully return a borrowed book and restore available copies")
    void returnPublication_Success() {
        String userId = "user-001";
        Long pubId = 1L;
        sampleBook.borrowCopy(); // 模拟已借出 1 本，剩余 1 本
        BorrowRecord activeRecord = new BorrowRecord(userId, sampleBook, 14);

        when(borrowRecordRepository.findByUserIdAndPublicationIdAndStatus(userId, pubId, BorrowStatus.BORROWED))
                .thenReturn(Optional.of(activeRecord));
        when(publicationRepository.findByIdWithLock(pubId))
                .thenReturn(Optional.of(sampleBook));

        BorrowRecordResponse response = libraryService.returnPublication(userId, pubId);

        assertEquals(BorrowStatus.RETURNED, response.status());
        assertNotNull(response.returnedAt());
        assertEquals(2, sampleBook.getAvailableCopies()); // 库存恢复为 2
    }
}
