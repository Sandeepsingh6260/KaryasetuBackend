package co.karyasetu.socket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSocketBroadcaster {

    private final SocketRoomUtil roomUtil;

    public void broadcastToUser(Long userId, String event, Object data) {
        String room = roomUtil.getUserRoom(userId);
        log.info("Socket broadcast event '{}' to room '{}'", event, room);
    }

    public void broadcastToCategory(String categoryId, String event, Object data) {
        String room = roomUtil.getLabourCategoryRoom(categoryId);
        log.info("Socket broadcast event '{}' to room '{}'", event, room);
    }
}
