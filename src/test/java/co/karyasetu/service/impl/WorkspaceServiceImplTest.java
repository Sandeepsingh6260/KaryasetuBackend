package co.karyasetu.service.impl;

import co.karyasetu.dto.request.WorkspaceRequest;
import co.karyasetu.dto.response.WorkspaceResponse;
import co.karyasetu.mapper.WorkspaceMapper;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.Workspace;
import co.karyasetu.model.WorkspaceMember;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.repository.WorkspaceMemberRepository;
import co.karyasetu.repository.WorkspaceRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceImplTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WorkspaceMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkspaceMapper workspaceMapper;

    @InjectMocks
    private WorkspaceServiceImpl workspaceService;

    private UserAccount mockOwner;
    private Workspace mockWorkspace;

    @BeforeEach
    void setUp() {
        mockOwner = UserAccount.builder()
            .id(1L)
            .email("owner@karyasetu.co")
            .fullName("Owner User")
            .role(UserRole.CUSTOMER)
            .build();

        mockWorkspace = Workspace.builder()
            .id(100L)
            .name("Karyasetu Construction")
            .owner(mockOwner)
            .build();
    }

    @Test
    void createWorkspace_Success() {
        WorkspaceRequest request = WorkspaceRequest.builder()
            .name("Karyasetu Construction")
            .build();

        WorkspaceResponse expectedResponse = WorkspaceResponse.builder()
            .id(100L)
            .name("Karyasetu Construction")
            .ownerId(1L)
            .memberCount(1)
            .build();

        when(workspaceRepository.save(any(Workspace.class))).thenReturn(mockWorkspace);
        when(workspaceMapper.toWorkspaceResponse(any(Workspace.class), eq(1L))).thenReturn(expectedResponse);

        WorkspaceResponse response = workspaceService.createWorkspace(mockOwner, request);

        assertNotNull(response);
        assertEquals("Karyasetu Construction", response.getName());
        verify(memberRepository).save(any(WorkspaceMember.class));
    }

    @Test
    void getUserWorkspaces_Success() {
        WorkspaceMember member = WorkspaceMember.builder()
            .workspace(mockWorkspace)
            .user(mockOwner)
            .build();

        WorkspaceResponse expectedResponse = WorkspaceResponse.builder()
            .id(100L)
            .name("Karyasetu Construction")
            .build();

        when(memberRepository.findByUserId(1L)).thenReturn(List.of(member));
        when(memberRepository.countByWorkspaceId(100L)).thenReturn(1L);
        when(workspaceMapper.toWorkspaceResponse(mockWorkspace, 1L)).thenReturn(expectedResponse);

        List<WorkspaceResponse> responses = workspaceService.getUserWorkspaces(mockOwner);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Karyasetu Construction", responses.get(0).getName());
    }
}
