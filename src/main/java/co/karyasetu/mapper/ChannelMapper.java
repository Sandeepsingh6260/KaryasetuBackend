package co.karyasetu.mapper;

import co.karyasetu.dto.response.ChannelResponse;
import co.karyasetu.model.Channel;
import org.springframework.stereotype.Component;

@Component
public class ChannelMapper {

    public ChannelResponse toChannelResponse(Channel channel) {
        if (channel == null) {
            return null;
        }
        return ChannelResponse.builder()
            .id(channel.getId())
            .workspaceId(channel.getWorkspace() != null ? channel.getWorkspace().getId() : null)
            .name(channel.getName())
            .createdById(channel.getCreatedBy() != null ? channel.getCreatedBy().getId() : null)
            .createdByName(channel.getCreatedBy() != null ? channel.getCreatedBy().getFullName() : null)
            .createdAt(channel.getCreatedAt())
            .build();
    }
}
