package com.example.licenseService.adapters.rest;

import com.example.licenseService.entity.ContentDto;
import com.example.licenseService.service.ContentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/content")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @PostMapping("/addContent")
    public ResponseEntity<?> addContent(@RequestBody ContentDto contentDto) {
        log.info("content details : {}", contentDto.getContentId());
        try {
            var createdContent = contentService.createContent(contentDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                                 .body(Map.of("message", "content created", "content Id", createdContent.getContentId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("message", e.getMessage()));
        }
    }

}
