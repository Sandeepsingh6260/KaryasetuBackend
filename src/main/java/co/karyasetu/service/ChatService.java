package co.karyasetu.service;

import co.karyasetu.dto.request.ChatMessageRequest;
import co.karyasetu.dto.response.ChatMessageResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface ChatService {

    ChatMessageResponse sendMessage(Long channelId, UserAccount sender, ChatMessageRequest request);

    List<ChatMessageResponse> getChannelMessages(Long channelId, UserAccount user, int limit);
}
