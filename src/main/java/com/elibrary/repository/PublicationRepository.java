package com.elibrary.repository;

import com.elibrary.domain.Publication;
import com.elibrary.domain.PublicationType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PublicationRepository extends JpaRepository<Publication, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Publication p WHERE p.id = :id")
    Optional<Publication> findByIdWithLock(@Param("id") Long id);

    @Query("""
        SELECT p FROM Publication p
        WHERE (:type IS NULL OR p.type = :type)
          AND (:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.author) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<Publication> searchPublications(
            @Param("type") PublicationType type,
            @Param("keyword") String keyword,
            Pageable pageable);
}
