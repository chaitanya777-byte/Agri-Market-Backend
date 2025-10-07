package com.agrimarket.agrimarket.service;

import com.agrimarket.agrimarket.entity.Content;
import com.agrimarket.agrimarket.repository.ContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ContentService {

    @Autowired
    private ContentRepository contentRepository;

    public Optional<Content> getContent(String contentType) {
        return contentRepository.getContent(contentType);
    }

    public Map<String, Object> getContentData(String contentType) {
        Optional<Content> content = getContent(contentType);
        Map<String, Object> result = new HashMap<>();

        if (content.isPresent()) {
            Content c = content.get();
            result.put("id", c.getId());
            result.put("title", c.getTitle());
            result.put("description", c.getDescription());
            result.put("contentData", c.getContentData());
            result.put("imageUrl", c.getImageUrl());
            result.put("isActive", c.getIsActive());
        } else {
            result.put("message", "Content not found");
        }

        return result;
    }

    public List<Content> getAllContent() {
        return contentRepository.findAll();
    }

    public List<Content> getActiveContent(String contentType) {
        return contentRepository.findByContentTypeAndIsActive(contentType, true);
    }

    public Content createContent(Content content) {
        return contentRepository.save(content);
    }

    public Content updateContent(Long id, Content contentData) {
        Content existingContent = contentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Content not found"));

        if (contentData.getTitle() != null) {
            existingContent.setTitle(contentData.getTitle());
        }
        if (contentData.getDescription() != null) {
            existingContent.setDescription(contentData.getDescription());
        }
        if (contentData.getContentData() != null) {
            existingContent.setContentData(contentData.getContentData());
        }
        if (contentData.getImageUrl() != null) {
            existingContent.setImageUrl(contentData.getImageUrl());
        }
        if (contentData.getIsActive() != null) {
            existingContent.setIsActive(contentData.getIsActive());
        }

        return contentRepository.save(existingContent);
    }

    public void deleteContent(Long id) {
        contentRepository.deleteById(id);
    }

    public List<Content> searchContent(String keyword) {
        return contentRepository.searchContent(keyword);
    }
}
