package com.tomato.live.controller;

import com.tomato.live.dto.SupportChatRequest;
import com.tomato.live.dto.SupportChatResponse;
import com.tomato.live.service.SupportService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/chat")
    public ResponseEntity<SupportChatResponse> chat(
            @Valid @RequestBody SupportChatRequest request,
            Principal principal
    ) {
        SupportChatResponse response =
                supportService.chat(principal.getName(), request);

        return ResponseEntity.ok(response);
    }
}