/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.utils.world;

import java.util.Map;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.clock.ClockNetworkState;
import net.minecraft.world.clock.WorldClock;

/**
 * Since 26.1 the time of day is a {@link WorldClock} (the dimension's default clock) instead of a
 * plain "day time" value on the level. These helpers read and override it on the client.
 */
public final class ClientTimeCompat {
   private ClientTimeCompat() {
   }

   private static Optional<Holder<WorldClock>> dayClock(ClientLevel level) {
      return level.dimensionType().defaultClock();
   }

   public static long getDayTime(ClientLevel level) {
      return dayClock(level).map(clock -> level.clockManager().getTotalTicks(clock)).orElse(level.getGameTime());
   }

   public static long getDayTime(ClientLevel level, ClientboundSetTimePacket packet) {
      return dayClock(level)
         .map(clock -> packet.clockUpdates().get(clock))
         .map(ClockNetworkState::totalTicks)
         .orElseGet(() -> getDayTime(level));
   }

   /**
    * Equivalent of the removed {@code ClientLevel#setTimeFromServer(long, long, boolean)}.
    */
   public static void setTime(ClientLevel level, long gameTime, long dayTime, boolean tickDayTime) {
      level.setTimeFromServer(gameTime);
      dayClock(level).ifPresent(
         clock -> level.clockManager().handleUpdates(gameTime, Map.of(clock, new ClockNetworkState(dayTime, 0.0F, tickDayTime ? 1.0F : 0.0F)))
      );
      level.environmentAttributes().invalidateTickCache();
   }
}
