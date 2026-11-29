package kr.nickname.korean;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class NicknameService {
    private NicknameService() {}

    public static void apply(ServerPlayer player, String nickname) {
        // Entity custom names are used by vanilla name-tag rendering.
        // The full TAB/chat/command-selector integration is a separate implementation step.
        player.setCustomName(Component.literal(nickname));
        player.setCustomNameVisible(true);
    }

    public static void reset(ServerPlayer player) {
        player.setCustomName(null);
        player.setCustomNameVisible(false);
    }
}
