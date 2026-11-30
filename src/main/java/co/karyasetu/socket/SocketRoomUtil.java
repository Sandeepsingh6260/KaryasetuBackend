package co.karyasetu.socket;

import org.springframework.stereotype.Component;

@Component
public class SocketRoomUtil {

    public String getUserRoom(Long userId) {
        return "user_" + userId;
    }

    public String getLabourCategoryRoom(String categoryId) {
        return "category_" + categoryId;
    }
}
