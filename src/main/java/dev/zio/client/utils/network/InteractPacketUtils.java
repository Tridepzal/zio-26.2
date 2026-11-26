/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.utils.network;

import dev.zio.client.ClientAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.entity.Entity;

/**
 * Since 26.1 attacking and interacting use separate packets ({@link ServerboundAttackPacket} and
 * {@link ServerboundInteractPacket}); these helpers treat both as one "entity interaction".
 */
public final class InteractPacketUtils implements ClientAccess {
   private InteractPacketUtils() {
   }

   public static boolean isEntityPacket(Packet<?> packet) {
      return packet instanceof ServerboundAttackPacket || packet instanceof ServerboundInteractPacket;
   }

   public static int getEntityId(Packet<?> packet) {
      if (packet instanceof ServerboundAttackPacket attack) {
         return attack.entityId();
      }
      if (packet instanceof ServerboundInteractPacket interact) {
         return interact.entityId();
      }
      return -1;
   }

   public static Entity getEntity(Packet<?> packet) {
      ClientLevel level = ClientAccess.zioMinecraft.level;
      int entityId = getEntityId(packet);
      return level == null || entityId < 0 ? null : level.getEntity(entityId);
   }

   public static Action getAction(Packet<?> packet) {
      if (packet instanceof ServerboundAttackPacket) {
         return Action.ATTACK;
      }
      return packet instanceof ServerboundInteractPacket ? Action.INTERACT : null;
   }

   public enum Action {
      INTERACT,
      ATTACK,
      INTERACT_AT
   }
}
