package com.sxilverr.effectcontrol;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
//? if >=1.21.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.saveddata.SavedDataType;
*///?}

public class EffectControlData extends SavedData {
    private static final String FILE_ID = EffectControl.MOD_ID;
    private static final String FLAG_PREFIX = "flag:";
    private static final String KEEP_PREFIX = "keep:";

    private final Map<UUID, Map<String, Integer>> counts = new HashMap<>();

    //? if >=1.21.5 {
    /*private record Entry(UUID player, Map<String, Integer> rules) {
    }

    private static final Codec<Entry> ENTRY_CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("player").forGetter(Entry::player),
            Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("rules").forGetter(Entry::rules)
    ).apply(i, Entry::new));

    private static final Codec<EffectControlData> CODEC = ENTRY_CODEC.listOf().fieldOf("players").codec().xmap(entries -> {
        EffectControlData data = new EffectControlData();
        entries.forEach(entry -> data.counts.put(entry.player(), new HashMap<>(entry.rules())));
        return data;
    }, data -> data.counts.entrySet().stream()
            .filter(entry -> !entry.getValue().isEmpty())
            .map(entry -> new Entry(entry.getKey(), entry.getValue()))
            .toList());

    private static final SavedDataType<EffectControlData> TYPE =
            new SavedDataType<>(FILE_ID, EffectControlData::new, CODEC, null);

    public static EffectControlData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }
    *///?} else if >=1.20.5 {
    /*public static EffectControlData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<EffectControlData>(
                        EffectControlData::new, (tag, registries) -> load(tag), null), FILE_ID);
    }
    *///?} else {
    public static EffectControlData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(EffectControlData::load, EffectControlData::new, FILE_ID);
    }
    //?}

    public int count(UUID player, String key) {
        Map<String, Integer> rules = counts.get(player);
        if (rules == null) {
            return 0;
        }
        return rules.getOrDefault(key, 0);
    }

    public void increment(UUID player, String key) {
        counts.computeIfAbsent(player, id -> new HashMap<>()).merge(key, 1, Integer::sum);
        setDirty();
    }

    public boolean hasFlag(UUID player, String name) {
        return count(player, FLAG_PREFIX + name) > 0;
    }

    public void setFlag(UUID player, String name) {
        mark(player, FLAG_PREFIX + name);
    }

    public void clearFlag(UUID player, String name) {
        unmark(player, FLAG_PREFIX + name);
    }

    public boolean keeps(UUID player, ResourceLocation effect) {
        return count(player, KEEP_PREFIX + effect) > 0;
    }

    public void keep(UUID player, ResourceLocation effect) {
        mark(player, KEEP_PREFIX + effect);
    }

    public void release(UUID player, ResourceLocation effect) {
        unmark(player, KEEP_PREFIX + effect);
    }

    public void releaseMissing(ServerPlayer player) {
        Map<String, Integer> values = counts.get(player.getUUID());
        if (values != null && values.keySet().removeIf(key -> key.startsWith(KEEP_PREFIX)
                && !Effects.has(player, ResourceLocation.tryParse(key.substring(KEEP_PREFIX.length()))))) {
            setDirty();
        }
    }

    private void mark(UUID player, String key) {
        counts.computeIfAbsent(player, id -> new HashMap<>()).put(key, 1);
        setDirty();
    }

    private void unmark(UUID player, String key) {
        Map<String, Integer> values = counts.get(player);
        if (values != null && values.remove(key) != null) {
            setDirty();
        }
    }

    public void reset(UUID player) {
        if (counts.remove(player) != null) {
            setDirty();
        }
    }

    public void resetAll() {
        if (!counts.isEmpty()) {
            counts.clear();
            setDirty();
        }
    }

    //? if <1.20.5 {
    @Override
    public CompoundTag save(CompoundTag tag) {
        return write(tag);
    }
    //?} else if <1.21.5 {
    /*@Override
    public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        return write(tag);
    }
    *///?}

    //? if <1.21.5 {
    private CompoundTag write(CompoundTag tag) {
        ListTag players = new ListTag();
        for (Map.Entry<UUID, Map<String, Integer>> entry : counts.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }
            CompoundTag player = new CompoundTag();
            player.putUUID("player", entry.getKey());
            CompoundTag rules = new CompoundTag();
            entry.getValue().forEach(rules::putInt);
            player.put("rules", rules);
            players.add(player);
        }
        tag.put("players", players);
        return tag;
    }

    public static EffectControlData load(CompoundTag tag) {
        EffectControlData data = new EffectControlData();
        ListTag players = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag player = players.getCompound(i);
            if (!player.hasUUID("player")) {
                continue;
            }
            CompoundTag rules = player.getCompound("rules");
            Map<String, Integer> values = new HashMap<>();
            for (String key : rules.getAllKeys()) {
                values.put(key, rules.getInt(key));
            }
            if (!values.isEmpty()) {
                data.counts.put(player.getUUID("player"), values);
            }
        }
        return data;
    }
    //?}
}
