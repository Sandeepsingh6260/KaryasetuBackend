package co.karyasetu.config;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.corundumstudio.socketio.listener.DisconnectListener;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Slf4j
@org.springframework.context.annotation.Configuration
public class SocketIOConfig {

    @Value("${socket.host:localhost}")
    private String host;

    @Value("${socket.port:8086}")
    private Integer port;

    @Bean
    public SocketIOServer socketIOServer() {
        Configuration config = new Configuration();
        config.setHostname(host);
        config.setPort(port);
        config.setOrigin("*");

        SocketIOServer server = new SocketIOServer(config);

        server.addConnectListener(client -> {
            log.info("Socket.IO client connected: sessionId={}, remoteAddr={}",
                    client.getSessionId(), client.getRemoteAddress());
        });

        server.addDisconnectListener(client -> {
            log.info("Socket.IO client disconnected: sessionId={}", client.getSessionId());
        });

        // Event: joinChannel
        server.addEventListener("joinChannel", Map.class, (client, data, ackSender) -> {
            Object channelId = data != null ? data.get("channelId") : null;
            if (channelId != null) {
                String room = "channel_" + channelId;
                client.joinRoom(room);
                log.info("Client {} joined room {}", client.getSessionId(), room);
            }
        });

        // Event: leaveChannel
        server.addEventListener("leaveChannel", Map.class, (client, data, ackSender) -> {
            Object channelId = data != null ? data.get("channelId") : null;
            if (channelId != null) {
                String room = "channel_" + channelId;
                client.leaveRoom(room);
                log.info("Client {} left room {}", client.getSessionId(), room);
            }
        });

        // Event: sendMessage
        server.addEventListener("sendMessage", Map.class, (client, data, ackSender) -> {
            if (data == null) return;
            Object channelId = data.get("channelId");
            if (channelId != null) {
                String room = "channel_" + channelId;
                log.info("Broadcasting incomingMessage to room {}: {}", room, data);
                server.getRoomOperations(room).sendEvent("incomingMessage", data);
            }
        });

        return server;
    }

    @Component
    public static class SocketServerRunner implements CommandLineRunner {
        private final SocketIOServer server;

        public SocketServerRunner(SocketIOServer server) {
            this.server = server;
        }

        @Override
        public void run(String... args) {
            try {
                server.start();
                log.info(">>> Netty Socket.IO Server successfully started on port {} <<<",
                        server.getConfiguration().getPort());
            } catch (Exception e) {
                log.warn("Netty Socket.IO Server failed to bind (port may already be occupied): {}",
                        e.getMessage());
            }
        }

        @PreDestroy
        public void stop() {
            try {
                if (server != null) {
                    server.stop();
                    log.info("Netty Socket.IO Server stopped.");
                }
            } catch (Exception ignored) {}
        }
    }
}
