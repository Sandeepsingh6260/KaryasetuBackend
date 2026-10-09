package co.karyasetu.mapper;

import co.karyasetu.dto.response.WorkspaceResponse;
import co.karyasetu.model.Workspace;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceMapper {

    public WorkspaceResponse toWorkspaceResponse(Workspace workspace, long memberCount) {
        if (workspace == null) {
            return null;
        }
        return WorkspaceResponse.builder()
            .id(workspace.getId())
            .name(workspace.getName())
            .ownerId(workspace.getOwner() != null ? workspace.getOwner().getId() : null)
            .ownerName(workspace.getOwner() != null ? workspace.getOwner().getFullName() : null)
            .memberCount(memberCount)
            .createdAt(workspace.getCreatedAt())
            .build();
    }
}
