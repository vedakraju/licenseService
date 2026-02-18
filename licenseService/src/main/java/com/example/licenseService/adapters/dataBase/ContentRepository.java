package com.example.licenseService.adapters.dataBase;

import com.example.licenseService.entity.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends JpaRepository<Content, String> {

    List<Content> findByContentId(String contentId);

}
