package com.example.licenseService.service;

import com.example.licenseService.adapters.dataBase.ContentRepository;
import com.example.licenseService.adapters.dataBase.UserRepository;
import com.example.licenseService.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private ContentRepository contentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ContentMapper contentMapper;

    @InjectMocks
    private ContentService contentService;

    private ContentDto contentDto;
    private User mockUser;
    private Content mockContent;

    @BeforeEach
    void setUp() {
        contentDto = new ContentDto();
        contentDto.setContentId("C123");
        contentDto.setUserId(1L);

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("vivek");

        mockContent = new Content();
        mockContent.setContentId("C123");
        mockContent.setUser(mockUser);
    }

    @Test
    void testCreateContent_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(contentRepository.save(any(Content.class))).thenReturn(mockContent);
        when(contentMapper.convert(mockContent)).thenReturn(contentDto);

        ContentDto result = contentService.createContent(contentDto);

        assertNotNull(result);
        assertEquals("C123", result.getContentId());
        verify(userRepository, times(1)).findById(1L);
        verify(contentRepository, times(1)).save(any(Content.class));
        verify(contentMapper, times(1)).convert(mockContent);
    }

    @Test
    void testCreateContent_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            contentService.createContent(contentDto);
        });

        assertEquals("User NotFound", exception.getMessage());
        verify(userRepository, times(1)).findById(1L);
        verifyNoInteractions(contentRepository);
        verifyNoInteractions(contentMapper);
    }
}
