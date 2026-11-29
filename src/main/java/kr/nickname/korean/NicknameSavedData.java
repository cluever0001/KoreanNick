package kr.nickname.korean;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class NicknameSavedData extends SavedData {
    private static final String DATA_NAME = "korean_nicknames";
    private final Map<UUID, String> nicknames = new HashMap<>();

    private static final Factory<NicknameSavedData> FACTORY =
        new Factory<>(NicknameSavedData::new, NicknameSavedData::load);

    public static NicknameSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static NicknameSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        NicknameSavedData data = new NicknameSavedData();
        CompoundTag entries = tag.getCompound("Nicknames");
        for (String key : entries.getAllKeys()) {
            try {
                data.nicknames.put(UUID.fromString(key), entries.getString(key));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID entries rather than preventing the world from loading.
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag entries = new CompoundTag();
        nicknames.forEach((uuid, nickname) -> entries.putString(uuid.toString(), nickname));
        tag.put("Nicknames", entries);
        return tag;
    }

    public String getNickname(UUID uuid) {
        return nicknames.get(uuid);
    }

    public void setNickname(UUID uuid, String nickname) {
        nicknames.put(uuid, nickname);
        setDirty();
    }

    public void removeNickname(UUID uuid) {
        nicknames.remove(uuid);
        setDirty();
    }

    public boolean isTakenByOther(UUID owner, String nickname) {
        return nicknames.entrySet().stream()
            .anyMatch(entry -> !entry.getKey().equals(owner) && entry.getValue().equalsIgnoreCase(nickname));
    }
}
