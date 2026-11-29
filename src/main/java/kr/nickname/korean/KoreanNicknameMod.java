package kr.nickname.korean;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@Mod(KoreanNicknameMod.MOD_ID)
public final class KoreanNicknameMod {
    public static final String MOD_ID = "korean_nickname";

    public KoreanNicknameMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::onLogin);
        NeoForge.EVENT_BUS.addListener(this::onRespawn);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("nick")
                .then(Commands.argument("nickname", StringArgumentType.greedyString())
                    .executes(ctx -> {
                        if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) {
                            ctx.getSource().sendFailure(Component.literal("플레이어만 사용할 수 있습니다."));
                            return 0;
                        }

                        String nickname = StringArgumentType.getString(ctx, "nickname").trim();
                        if (!NicknameRules.isValid(nickname)) {
                            ctx.getSource().sendFailure(Component.literal(
                                "닉네임은 1~16자여야 하며 줄바꿈은 사용할 수 없습니다."
                            ));
                            return 0;
                        }

                        NicknameSavedData data = NicknameSavedData.get(player.getServer());
                        if (data.isTakenByOther(player.getUUID(), nickname)) {
                            ctx.getSource().sendFailure(Component.literal("이미 사용 중인 닉네임입니다."));
                            return 0;
                        }

                        data.setNickname(player.getUUID(), nickname);
                        NicknameService.apply(player, nickname);
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("닉네임이 '" + nickname + "'(으)로 변경되었습니다."),
                            false
                        );
                        return 1;
                    })
                )
                .executes(ctx -> {
                    if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                        String current = NicknameSavedData.get(player.getServer())
                            .getNickname(player.getUUID());
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("현재 닉네임: " + (current == null ? player.getGameProfile().getName() : current)),
                            false
                        );
                        return 1;
                    }
                    return 0;
                })
        );

        event.getDispatcher().register(
            Commands.literal("nickreset")
                .executes(ctx -> {
                    if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                    NicknameSavedData.get(player.getServer()).removeNickname(player.getUUID());
                    NicknameService.reset(player);
                    ctx.getSource().sendSuccess(() -> Component.literal("닉네임이 계정 이름으로 초기화되었습니다."), false);
                    return 1;
                })
        );
    }

    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            String nickname = NicknameSavedData.get(player.getServer()).getNickname(player.getUUID());
            if (nickname != null) NicknameService.apply(player, nickname);
        }
    }

    private void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            String nickname = NicknameSavedData.get(player.getServer()).getNickname(player.getUUID());
            if (nickname != null) NicknameService.apply(player, nickname);
        }
    }

    private void onServerStopping(ServerStoppingEvent event) {
        // SavedData is persisted by the world's data storage during normal shutdown.
    }
}
