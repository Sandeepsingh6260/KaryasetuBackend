package co.karyasetu.service.impl;

import co.karyasetu.dto.request.ChatMessageRequest;
import co.karyasetu.dto.response.ChatMessageResponse;
import co.karyasetu.exception.ForbiddenException;
import co.karyasetu.exception.ResourceNotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.ChatMessageMapper;
import co.karyasetu.model.Channel;
import co.karyasetu.model.ChatMessage;
import co.karyasetu.model.UserAccount;
import co.karyasetu.repository.ChannelRepository;
import co.karyasetu.repository.ChatMessageRepository;
import co.karyasetu.repository.WorkspaceMemberRepository;
import co.karyasetu.service.ChatService;
import co.karyasetu.socket.ChatSocketBroadcaster;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final ChatMessageMapper messageMapper;
    private final ChatSocketBroadcaster broadcaster;

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(Long channelId, UserAccount sender, ChatMessageRequest request) {
        if (sender == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        Channel channel = channelRepository.findById(channelId)
            .orElseThrow(() -> new ResourceNotFoundException("Channel nahi mila"));

        Long workspaceId = channel.getWorkspace().getId();
        if (!memberRepository.existsByWorkspaceIdAndUserId(workspaceId, sender.getId())) {
            throw new ForbiddenException("Aap is workspace ke member nahi hain");
        }

        ChatMessage message = ChatMessage.builder()
            .channel(channel)
            .sender(sender)
            .content(request.getContent().trim())
            .build();
        messageRepository.save(message);

        ChatMessageResponse response = messageMapper.toChatMessageResponse(message);

        log.info("Sent chat message id={} in channelId={} by senderId={}", message.getId(), channelId, sender.getId());

        // Live Socket event broadcast
        broadcaster.broadcastToUser(sender.getId(), "chat_message", response);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getChannelMessages(Long channelId, UserAccount user, int limit) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }

        Channel channel = channelRepository.findById(channelId)
            .orElseThrow(() -> new ResourceNotFoundException("Channel nahi mila"));

        Long workspaceId = channel.getWorkspace().getId();
        if (!memberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
            throw new ForbiddenException("Aap is workspace ke member nahi hain");
        }

        int pageSize = limit > 0 && limit <= 100 ? limit : 50;
        return messageRepository.findByChannelIdOrderByCreatedAtDesc(channelId, PageRequest.of(0, pageSize)).stream()
            .map(messageMapper::toChatMessageResponse)
            .toList();
    }
}
