package com.elibrary.controller;

import com.elibrary.domain.PublicationType;
import com.elibrary.dto.*;
import com.elibrary.service.LibraryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/publications")
    public ResponseEntity<Page<PublicationSummaryResponse>> browsePublications(
            @RequestParam(required = false) PublicationType type,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        return ResponseEntity.ok(libraryService.browsePublications(type, keyword, pageable));
    }

    @GetMapping("/publications/{id}")
    public ResponseEntity<PublicationDetailResponse> getPublicationDetails(@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.getPublicationDetails(id));
    }

    @PostMapping("/publications/{id}/borrow")
    public ResponseEntity<BorrowRecordResponse> borrowPublication(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long id) {
        BorrowRecordResponse response = libraryService.borrowPublication(userId, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/publications/{id}/return")
    public ResponseEntity<BorrowRecordResponse> returnPublication(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(libraryService.returnPublication(userId, id));
    }

    @GetMapping("/users/me/borrows")
    public ResponseEntity<List<BorrowRecordResponse>> getCurrentlyBorrowed(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(libraryService.getCurrentlyBorrowed(userId));
    }
}
