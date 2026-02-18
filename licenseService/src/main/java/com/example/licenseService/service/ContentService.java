package com.example.licenseService.service;

import com.example.licenseService.adapters.dataBase.ContentRepository;
import com.example.licenseService.adapters.dataBase.UserRepository;
import com.example.licenseService.entity.Content;
import com.example.licenseService.entity.ContentDto;
import com.example.licenseService.entity.ContentMapper;
import com.example.licenseService.entity.User;
import org.springframework.stereotype.Service;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final UserRepository userRepository;
    private final ContentMapper contentMapper;

    public ContentService(ContentRepository contentRepository,
                          UserRepository userRepository,
                          ContentMapper contentMapper) {
        this.contentRepository = contentRepository;
        this.userRepository = userRepository;
        this.contentMapper = contentMapper;
    }

    public ContentDto createContent(ContentDto contentDto) {
        User user = userRepository.findById(contentDto.getUserId())
                                  .orElseThrow(() -> new RuntimeException("User NotFound"));
        Content content = new Content();
        content.setContentId(contentDto.getContentId());
        content.setUser(user);
        return contentMapper.convert(contentRepository.save(content));
    }

}
