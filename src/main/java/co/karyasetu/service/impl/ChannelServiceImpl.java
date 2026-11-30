package co.karyasetu.service.impl;

import co.karyasetu.dto.request.ChannelRequest;
import co.karyasetu.dto.response.ChannelResponse;
import co.karyasetu.exception.ForbiddenException;
import co.karyasetu.exception.ResourceNotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.ChannelMapper;
import co.karyasetu.model.Channel;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.Workspace;
import co.karyasetu.repository.ChannelRepository;
import co.karyasetu.repository.WorkspaceMemberRepository;
import co.karyasetu.repository.WorkspaceRepository;
import co.karyasetu.service.ChannelService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelServiceImpl implements ChannelService {

    private final ChannelRepository channelRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final ChannelMapper channelMapper;

    @Override
    @Transactional
    public ChannelResponse createChannel(Long workspaceId, UserAccount user, ChannelRequest request) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        Workspace workspace = workspaceRepository.findById(workspaceId)
            .orElseThrow(() -> new ResourceNotFoundException("Workspace nahi mila"));

        if (!memberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
            throw new ForbiddenException("Aap is workspace ke member nahi hain");
        }

        Channel channel = Channel.builder()
            .workspace(workspace)
            .name(request.getName().trim())
            .createdBy(user)
            .build();
        channelRepository.save(channel);

        log.info("Created channel id={} name={} in workspaceId={}", channel.getId(), channel.getName(), workspaceId);
        return channelMapper.toChannelResponse(channel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChannelResponse> getWorkspaceChannels(Long workspaceId, UserAccount user) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        if (!memberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
            throw new ForbiddenException("Aap is workspace ke member nahi hain");
        }

        return channelRepository.findByWorkspaceId(workspaceId).stream()
            .map(channelMapper::toChannelResponse)
            .toList();
    }
}
