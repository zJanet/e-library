package com.elibrary.domain;

import com.elibrary.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publication_id", nullable = false)
    private Publication publication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowStatus status;

    @Column(nullable = false)
    private LocalDateTime borrowedAt;

    @Column(nullable = false)
    private LocalDateTime dueAt;

    private LocalDateTime returnedAt;

    protected BorrowRecord() {}

    public BorrowRecord(String userId, Publication publication, int loanDays) {
        this.userId = userId;
        this.publication = publication;
        this.status = BorrowStatus.BORROWED;
        this.borrowedAt = LocalDateTime.now();
        this.dueAt = this.borrowedAt.plusDays(loanDays);
    }

    public void markReturned() {
        if (this.status == BorrowStatus.RETURNED) {
            throw new BusinessRuleException("This borrow record has already been returned.");
        }
        this.status = BorrowStatus.RETURNED;
        this.returnedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public Publication getPublication() { return publication; }
    public BorrowStatus getStatus() { return status; }
    public LocalDateTime getBorrowedAt() { return borrowedAt; }
    public LocalDateTime getDueAt() { return dueAt; }
    public LocalDateTime getReturnedAt() { return returnedAt; }
}
