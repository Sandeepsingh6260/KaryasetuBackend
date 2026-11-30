package co.karyasetu.service.impl;

import co.karyasetu.dto.request.ChatMessageRequest;
import co.karyasetu.dto.response.ChatMessageResponse;
import co.karyasetu.mapper.ChatMessageMapper;
import co.karyasetu.model.Channel;
import co.karyasetu.model.ChatMessage;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.Workspace;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.ChannelRepository;
import co.karyasetu.repository.ChatMessageRepository;
import co.karyasetu.repository.WorkspaceMemberRepository;
import co.karyasetu.socket.ChatSocketBroadcaster;
import java.util.Optional;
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
class ChatServiceImplTest {

    @Mock
    private ChatMessageRepository messageRepository;

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private WorkspaceMemberRepository memberRepository;

    @Mock
    private ChatMessageMapper messageMapper;

    @Mock
    private ChatSocketBroadcaster broadcaster;

    @InjectMocks
    private ChatServiceImpl chatService;

    private UserAccount mockSender;
    private Channel mockChannel;
    private ChatMessage mockMessage;

    @BeforeEach
    void setUp() {
        mockSender = UserAccount.builder()
            .id(1L)
            .email("sender@karyasetu.co")
            .fullName("Sender User")
            .role(UserRole.CUSTOMER)
            .build();

        Workspace workspace = Workspace.builder().id(100L).build();
        mockChannel = Channel.builder().id(200L).workspace(workspace).name("general").build();

        mockMessage = ChatMessage.builder()
            .id(300L)
            .channel(mockChannel)
            .sender(mockSender)
            .content("Hello Team")
            .build();
    }

    @Test
    void sendMessage_Success() {
        ChatMessageRequest request = ChatMessageRequest.builder().content("Hello Team").build();
        ChatMessageResponse expectedResponse = ChatMessageResponse.builder()
            .id(300L)
            .channelId(200L)
            .senderId(1L)
            .content("Hello Team")
            .build();

        when(channelRepository.findById(200L)).thenReturn(Optional.of(mockChannel));
        when(memberRepository.existsByWorkspaceIdAndUserId(100L, 1L)).thenReturn(true);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(mockMessage);
        when(messageMapper.toChatMessageResponse(any(ChatMessage.class))).thenReturn(expectedResponse);

        ChatMessageResponse response = chatService.sendMessage(200L, mockSender, request);

        assertNotNull(response);
        assertEquals("Hello Team", response.getContent());
        verify(broadcaster).broadcastToUser(eq(1L), eq("chat_message"), eq(expectedResponse));
    }
}
