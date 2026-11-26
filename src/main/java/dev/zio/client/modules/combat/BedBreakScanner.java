/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * Zio is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.zio.client.modules.combat;

import dev.zio.client.ClientAccess;
import dev.zio.client.ClientContext;
import dev.zio.client.utils.combat.DamageUtils;
import dev.zio.client.utils.entity.EntityUtils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

public class BedBreakScanner implements ClientAccess {
   private final BedAuraModule module;
   private Vec3 eyePosition;
   private float range;
   private float minimumDamage;
   private float maximumSelfDamage;

   private void refreshSettings() {
      LocalPlayer eyePlayer = ClientAccess.zioMinecraft.player;

      this.eyePosition = eyePlayer.getEyePosition();

      Float rangeValue = this.module.breakRangeSetting.getValue();
      this.range = rangeValue;

      Float minimumValue = this.module.minDamageSetting.getValue();
      this.minimumDamage = minimumValue;

      Float maximumValue = this.module.maxSelfDamageSetting.getValue();
      this.maximumSelfDamage = maximumValue;
   }

   public BlockPos scanBreakPosition(LivingEntity target) {
      this.refreshSettings();
      float bestDamage = 0.0F;
      BlockPos bestPosition = null;

      // Beds stopped being block entities in 26.1, so scan the blocks within range instead.
      int radius = (int)Math.ceil(this.range);
      BlockPos origin = BlockPos.containing(this.eyePosition);
      for (BlockPos scanned : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))) {
         BlockState stateSnapshot = ClientAccess.zioMinecraft.level.getBlockState(scanned);
         if (stateSnapshot.getBlock() instanceof BedBlock && stateSnapshot.getValue(BedBlock.PART) != BedPart.FOOT) {
            BlockPos candidatePosition = scanned.immutable();
            Vec3 candidateCenter = Vec3.atCenterOf(candidatePosition);
            if (!(candidateCenter.distanceTo(this.eyePosition) > this.range)) {
               float targetDamage = DamageUtils.getBedDamage(candidateCenter, target);
               LocalPlayer selfPlayer = ClientAccess.zioMinecraft.player;
               float selfDamage = DamageUtils.getBedDamage(candidateCenter, selfPlayer);
               if (selfDamage >= EntityUtils.getPlayerHealthWithAbsorption()) {
                  if (this.module.antiSuicideSetting.getValue()) {
                     continue;
                  }
               }

               if (!(selfDamage > this.maximumSelfDamage)
                  && !(targetDamage < this.minimumDamage)
                  && (bestPosition == null || targetDamage > bestDamage)) {
                  bestPosition = candidatePosition;
                  bestDamage = targetDamage;
               }
            }
         }
      }

      return bestPosition;
   }

   public BedBreakScanner(BedAuraModule module) {
      this.module = module;
   }
}
