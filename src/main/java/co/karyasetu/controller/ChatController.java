package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.ChatMessageRequest;
import co.karyasetu.dto.response.ChatMessageResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.service.ChatService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/channels/{channelId}/messages")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ApiResponse<ChatMessageResponse> sendMessage(
        @PathVariable Long channelId,
        @AuthenticationPrincipal UserAccount sender,
        @Valid @RequestBody ChatMessageRequest request
    ) {
        return ApiResponse.success("Message bhej diya gaya", chatService.sendMessage(channelId, sender, request));
    }

    @GetMapping
    public ApiResponse<List<ChatMessageResponse>> getMessages(
        @PathVariable Long channelId,
        @AuthenticationPrincipal UserAccount user,
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.success(chatService.getChannelMessages(channelId, user, limit));
    }
}
