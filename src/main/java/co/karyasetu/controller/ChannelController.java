package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.ChannelRequest;
import co.karyasetu.dto.response.ChannelResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.service.ChannelService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/workspaces/{workspaceId}/channels")
public class ChannelController {

    private final ChannelService channelService;

    @PostMapping
    public ApiResponse<ChannelResponse> createChannel(
        @PathVariable Long workspaceId,
        @AuthenticationPrincipal UserAccount user,
        @Valid @RequestBody ChannelRequest request
    ) {
        return ApiResponse.success("Channel ban gaya", channelService.createChannel(workspaceId, user, request));
    }

    @GetMapping
    public ApiResponse<List<ChannelResponse>> getChannels(
        @PathVariable Long workspaceId,
        @AuthenticationPrincipal UserAccount user
    ) {
        return ApiResponse.success(channelService.getWorkspaceChannels(workspaceId, user));
    }
}
