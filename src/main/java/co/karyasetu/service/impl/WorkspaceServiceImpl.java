package co.karyasetu.service.impl;

import co.karyasetu.dto.request.WorkspaceRequest;
import co.karyasetu.dto.response.WorkspaceResponse;
import co.karyasetu.exception.ForbiddenException;
import co.karyasetu.exception.ResourceNotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.WorkspaceMapper;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.Workspace;
import co.karyasetu.model.WorkspaceMember;
import co.karyasetu.model.enums.WorkspaceRole;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.repository.WorkspaceMemberRepository;
import co.karyasetu.repository.WorkspaceRepository;
import co.karyasetu.service.WorkspaceService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkspaceServiceImpl implements WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorkspaceMapper workspaceMapper;

    @Override
    @Transactional
    public WorkspaceResponse createWorkspace(UserAccount user, WorkspaceRequest request) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        Workspace workspace = Workspace.builder()
            .name(request.getName().trim())
            .owner(user)
            .build();
        workspaceRepository.save(workspace);

        WorkspaceMember ownerMember = WorkspaceMember.builder()
            .workspace(workspace)
            .user(user)
            .role(WorkspaceRole.OWNER)
            .build();
        memberRepository.save(ownerMember);

        log.info("Created workspace id={} name={} ownerId={}", workspace.getId(), workspace.getName(), user.getId());
        return workspaceMapper.toWorkspaceResponse(workspace, 1L);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getUserWorkspaces(UserAccount user) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        return memberRepository.findByUserId(user.getId()).stream()
            .map(member -> {
                Workspace ws = member.getWorkspace();
                long count = memberRepository.countByWorkspaceId(ws.getId());
                return workspaceMapper.toWorkspaceResponse(ws, count);
            })
            .toList();
    }

    @Override
    @Transactional
    public boolean addMember(Long workspaceId, Long newUserId, UserAccount currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
            .orElseThrow(() -> new ResourceNotFoundException("Workspace nahi mila"));

        WorkspaceMember currentMember = memberRepository.findByWorkspaceIdAndUserId(workspaceId, currentUser.getId())
            .orElseThrow(() -> new ForbiddenException("Aap is workspace ke member nahi hain"));

        if (currentMember.getRole() != WorkspaceRole.OWNER && currentMember.getRole() != WorkspaceRole.ADMIN) {
            throw new ForbiddenException("Members add karne ki permission sirf Owner/Admin ko hai");
        }

        UserAccount newUser = userRepository.findById(newUserId)
            .orElseThrow(() -> new ResourceNotFoundException("User nahi mila"));

        if (memberRepository.existsByWorkspaceIdAndUserId(workspaceId, newUserId)) {
            return true;
        }

        WorkspaceMember newMember = WorkspaceMember.builder()
            .workspace(workspace)
            .user(newUser)
            .role(WorkspaceRole.MEMBER)
            .build();
        memberRepository.save(newMember);

        log.info("Added user id={} to workspace id={}", newUserId, workspaceId);
        return true;
    }
}
