package fr.wildya.servermanager.common.game.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.wildya.utils.common.EnumBundledColor;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;

import java.util.List;

public record TeamWithPlayer(@JsonProperty("color") @Nonnull EnumBundledColor bundledColor,
                             @JsonProperty("playerList") @Nonnull List<UUIDWithName> playerList,
                             @JsonProperty("scoreLine") @Nonnull String scoreLine) {
    
}
