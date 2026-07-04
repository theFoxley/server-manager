package fr.wildya.servermanager.api.listeners;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.HostGameResponse;
import jakarta.annotation.Nonnull;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

public class HostGameRespondedListener {

    @Nonnull
    private final JsonMapper objectMapper;

    public HostGameRespondedListener(@Nonnull final JsonMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void onMessage(@Nonnull final byte[] body) {
        final HostGameResponse o = objectMapper.readValue(body, HostGameResponse.class);
        if (o instanceof HostGameResponse(
                HostGameResponse.EnumResponseType responseType, UUID minecraftId, ServerIdentity serverIdentity
        )) {
//            proxyServer.getPlayer(playerId)
//                    .ifPresent(player -> player.sendMessage(Component.text(message1)));
        }
    }
}
