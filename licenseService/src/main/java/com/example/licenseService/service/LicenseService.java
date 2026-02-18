package com.example.licenseService.service;

import com.example.licenseService.adapters.dataBase.ContentRepository;
import com.example.licenseService.entity.Content;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LicenseService {

    private final ContentRepository contentRepository;

    public LicenseService(ContentRepository contentRepository) {this.contentRepository = contentRepository;}

    public ResponseEntity<Boolean> isUserEntitled(String contentId, UserDetails userDetails) {
        List<Content> contents = contentRepository.findByContentId(contentId);
        if (contents.isEmpty()) {
            return ResponseEntity.ok(false);
        }
        boolean isEntitled = contents.stream()
                                     .anyMatch(content -> content.getUser().getUsername().equals(userDetails.getUsername()));

        return ResponseEntity.ok(isEntitled);
    }

}
