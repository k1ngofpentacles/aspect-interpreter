package dev.movingcastle.aspectinterpreter;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.core.registries.BuiltInRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/** Server → client: the finished entity guess table (entity id → aspect id → amount). A few kilobytes. */
record EntityTablePayload(Map<String, Map<String, Integer>> table) implements CustomPacketPayload {
    static final Type<EntityTablePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AspectInterpreter.MODID, "entity_table"));

    /** Far above the number of aspects any pack defines; only a guard against a hostile count. */
    static final int MAX_ASPECTS = 1024;

    static final StreamCodec<RegistryFriendlyByteBuf, EntityTablePayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeMap(p.table(), FriendlyByteBuf::writeUtf,
                    (b, m) -> b.writeMap(m, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt)),
            buf -> {
                // Bounded before allocating: at most one entry per entity type, and per entity at most one per aspect.
                int n = OverlayPayload.boundedCount(buf.readVarInt(), BuiltInRegistries.ENTITY_TYPE.size(), "entities");
                Map<String, Map<String, Integer>> table = new LinkedHashMap<>();
                for (int i = 0; i < n; i++) {
                    String entity = buf.readUtf();
                    int k = OverlayPayload.boundedCount(buf.readVarInt(), MAX_ASPECTS, "aspects");
                    Map<String, Integer> aspects = new LinkedHashMap<>();
                    for (int j = 0; j < k; j++) aspects.put(buf.readUtf(), buf.readVarInt());
                    table.put(entity, aspects);
                }
                return new EntityTablePayload(table);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
