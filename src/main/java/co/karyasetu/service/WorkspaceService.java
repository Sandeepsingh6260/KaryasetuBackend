package co.karyasetu.service;

import co.karyasetu.dto.request.WorkspaceRequest;
import co.karyasetu.dto.response.WorkspaceResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface WorkspaceService {

    WorkspaceResponse createWorkspace(UserAccount user, WorkspaceRequest request);

    List<WorkspaceResponse> getUserWorkspaces(UserAccount user);

    boolean addMember(Long workspaceId, Long newUserId, UserAccount currentUser);
}
