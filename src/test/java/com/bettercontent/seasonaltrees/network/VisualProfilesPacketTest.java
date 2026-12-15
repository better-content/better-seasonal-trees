package com.bettercontent.seasonaltrees.network;

import com.bettercontent.seasonaltrees.network.SeasonalNetwork.VisualProfile;
import com.bettercontent.seasonaltrees.network.SeasonalNetwork.VisualProfilesPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class VisualProfilesPacketTest {
    private static VisualProfilesPacket snapshot(int count) {
        return new VisualProfilesPacket(1, IntStream.range(0, count).mapToObj(i -> new VisualProfile(
                new ResourceLocation("dtru", "tree_" + i), 0, 1, 8, 9, 2, 3, 0xffcc00, "none")).toList());
    }

    @Test void roundTripsFullRegionsCatalogueAndRejectsOversizedCounts() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var packet = snapshot(68);
            VisualProfilesPacket.encode(packet, buffer);
            assertEquals(packet, VisualProfilesPacket.decode(buffer));
            assertEquals(0, buffer.readableBytes());
            assertThrows(IllegalArgumentException.class, () -> VisualProfilesPacket.encode(snapshot(129), buffer));
            assertEquals(0, buffer.readableBytes());
            buffer.writeVarLong(1);
            buffer.writeVarInt(129);
            assertThrows(IllegalArgumentException.class, () -> VisualProfilesPacket.decode(buffer));
        } finally {
            buffer.release();
        }
    }
}
