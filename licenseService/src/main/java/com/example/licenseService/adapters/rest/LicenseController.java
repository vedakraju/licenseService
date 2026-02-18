package com.example.licenseService.adapters.rest;

import com.example.licenseService.service.LicenseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/license")
public class LicenseController {

    private final LicenseService licenseService;

    public LicenseController(LicenseService licenseService) {this.licenseService = licenseService;}

    @GetMapping("/isEntitled")
    public ResponseEntity<Boolean> isEntitled(@RequestParam String contentId,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        log.info("contentId : {} , userDetails : {}", contentId, userDetails);
        return licenseService.isUserEntitled(contentId, userDetails);
    }

}
