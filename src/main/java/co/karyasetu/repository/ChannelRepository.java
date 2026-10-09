package co.karyasetu.repository;

import co.karyasetu.model.Channel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChannelRepository extends JpaRepository<Channel, Long> {

    List<Channel> findByWorkspaceId(Long workspaceId);
}
