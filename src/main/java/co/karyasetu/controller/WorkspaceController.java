package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.WorkspaceRequest;
import co.karyasetu.dto.response.WorkspaceResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.service.WorkspaceService;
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
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PostMapping
    public ApiResponse<WorkspaceResponse> createWorkspace(
        @AuthenticationPrincipal UserAccount user,
        @Valid @RequestBody WorkspaceRequest request
    ) {
        return ApiResponse.success("Workspace ban gaya", workspaceService.createWorkspace(user, request));
    }

    @GetMapping
    public ApiResponse<List<WorkspaceResponse>> getUserWorkspaces(@AuthenticationPrincipal UserAccount user) {
        return ApiResponse.success(workspaceService.getUserWorkspaces(user));
    }

    @PostMapping("/{workspaceId}/members")
    public ApiResponse<Boolean> addMember(
        @PathVariable Long workspaceId,
        @RequestParam Long userId,
        @AuthenticationPrincipal UserAccount currentUser
    ) {
        boolean added = workspaceService.addMember(workspaceId, userId, currentUser);
        return ApiResponse.success("Member add ho gaya", added);
    }
}
