package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SoulCapability implements ICapabilitySerializable<CompoundTag> {
    public static final ResourceLocation KEY = SoulContinent.id("soul_data");
    public static final Capability<SoulData> SOUL = CapabilityManager.get(new CapabilityToken<>() {});

    private final SoulData data = new SoulData();
    private final LazyOptional<SoulData> optional = LazyOptional.of(() -> data);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return SOUL.orEmpty(cap, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        data.load(nbt);
    }

    private static final java.util.Map<java.util.UUID, SoulData> FALLBACK = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Данные души игрока. Если capability временно недоступна (смена измерения, клон после смерти),
     * возвращается кэшированный объект того же игрока, а не новый пустой — душа не теряется.
     */
    public static SoulData get(Player player) {
        SoulData d = player.getCapability(SOUL).resolve().orElse(null);
        if (d != null) {
            FALLBACK.put(player.getUUID(), d);
            return d;
        }
        return FALLBACK.computeIfAbsent(player.getUUID(), k -> new SoulData());
    }
}
