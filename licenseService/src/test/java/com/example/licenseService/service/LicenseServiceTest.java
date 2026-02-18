package com.example.licenseService.service;

import com.example.licenseService.adapters.dataBase.ContentRepository;
import com.example.licenseService.entity.Content;
import com.example.licenseService.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LicenseServiceTest {

    @Mock
    private ContentRepository contentRepository;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private LicenseService licenseService;

    private final String contentId = "CONTENT123";

    @BeforeEach
    void setup() {
        when(userDetails.getUsername()).thenReturn("vivek");
    }

    @Test
    void testUserIsEntitled_shouldReturnTrue() {
        User user = new User();
        user.setUsername("vivek");

        Content content = new Content();
        content.setContentId(contentId);
        content.setUser(user);

        when(contentRepository.findByContentId(contentId)).thenReturn(List.of(content));

        ResponseEntity<Boolean> response = licenseService.isUserEntitled(contentId, userDetails);
        assertEquals(true, response.getBody());
    }

    @Test
    void testUserNotEntitled_shouldReturnFalse() {
        User otherUser = new User();
        otherUser.setUsername("someone_else");

        Content content = new Content();
        content.setContentId(contentId);
        content.setUser(otherUser);

        when(contentRepository.findByContentId(contentId)).thenReturn(List.of(content));

        ResponseEntity<Boolean> response = licenseService.isUserEntitled(contentId, userDetails);
        assertEquals(false, response.getBody());
    }

}
