package com.agrimarket.agrimarket.controller;


import com.agrimarket.agrimarket.entity.Content;
import com.agrimarket.agrimarket.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/content")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ContentController {

    @Autowired
    private ContentService contentService;

    @GetMapping("/{type}")
    public ResponseEntity<Map<String, Object>> getContent(@PathVariable String type) {
        try {
            Map<String, Object> content = contentService.getContentData(type);

            // If no content found, return default content
            if (content.containsKey("message")) {
                content = getDefaultContent(type);
            }

            return ResponseEntity.ok(content);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<List<Content>> getAllContent() {
        try {
            List<Content> content = contentService.getAllContent();
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createContent(@RequestBody Content content) {
        try {
            Content createdContent = contentService.createContent(content);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Content created successfully",
                    "content", createdContent
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateContent(@PathVariable Long id, @RequestBody Content content) {
        try {
            Content updatedContent = contentService.updateContent(id, content);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Content updated successfully",
                    "content", updatedContent
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteContent(@PathVariable Long id) {
        try {
            contentService.deleteContent(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Content deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Content>> searchContent(@RequestParam String keyword) {
        try {
            List<Content> results = contentService.searchContent(keyword);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private Map<String, Object> getDefaultContent(String type) {
        Map<String, Object> defaultContent = new HashMap<>();

        switch (type.toLowerCase()) {
            case "home":
                defaultContent.put("title", "Welcome to AgriMarket! 🌾");
                defaultContent.put("description", "Fresh produce directly from local farmers");
                defaultContent.put("imageUrl", "/api/placeholder/500/400");
                break;
            case "about":
                defaultContent.put("title", "About AgriMarket");
                defaultContent.put("description", "Connecting farmers with buyers for quality produce");
                break;
            case "hero":
                defaultContent.put("title", "Fresh Farm to Table");
                defaultContent.put("description", "Discover the best local produce");
                break;
            default:
                defaultContent.put("title", "Content");
                defaultContent.put("description", "Default content");
        }

        return defaultContent;
    }
}
