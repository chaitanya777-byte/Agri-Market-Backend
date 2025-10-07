package com.agrimarket.agrimarket.repository;


import com.agrimarket.agrimarket.entity.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {

    Optional<Content> findByContentType(String contentType);

    List<Content> findByContentTypeAndIsActive(String contentType, Boolean isActive);

    @Query("SELECT c FROM Content c WHERE c.contentType = :type AND c.isActive = true")
    Optional<Content> getContent(@Param("type") String type);

    @Query("SELECT c FROM Content c WHERE c.title LIKE %:keyword% OR c.description LIKE %:keyword%")
    List<Content> searchContent(@Param("keyword") String keyword);
}
