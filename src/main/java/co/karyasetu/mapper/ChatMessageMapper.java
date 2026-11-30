package co.karyasetu.mapper;

import co.karyasetu.dto.response.ChatMessageResponse;
import co.karyasetu.model.ChatMessage;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    public ChatMessageResponse toChatMessageResponse(ChatMessage message) {
        if (message == null) {
            return null;
        }
        return ChatMessageResponse.builder()
            .id(message.getId())
            .channelId(message.getChannel() != null ? message.getChannel().getId() : null)
            .senderId(message.getSender() != null ? message.getSender().getId() : null)
            .senderName(message.getSender() != null ? message.getSender().getFullName() : null)
            .content(message.getContent())
            .createdAt(message.getCreatedAt())
            .build();
    }
}
