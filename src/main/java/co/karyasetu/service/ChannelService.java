package co.karyasetu.service;

import co.karyasetu.dto.request.ChannelRequest;
import co.karyasetu.dto.response.ChannelResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface ChannelService {

    ChannelResponse createChannel(Long workspaceId, UserAccount user, ChannelRequest request);

    List<ChannelResponse> getWorkspaceChannels(Long workspaceId, UserAccount user);
}
