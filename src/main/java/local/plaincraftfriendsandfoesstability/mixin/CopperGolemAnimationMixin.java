package local.plaincraftfriendsandfoesstability.mixin;

import com.faboslav.friendsandfoes.common.entity.CopperGolemEntity;
import com.faboslav.friendsandfoes.common.entity.animation.animator.loader.json.AnimationHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {CopperGolemEntity.class},
   remap = false
)
public abstract class CopperGolemAnimationMixin {
   @Redirect(
      method = {"tryToStartAnimation(Lcom/faboslav/friendsandfoes/common/entity/animation/animator/loader/json/AnimationHolder;)V"},
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lcom/faboslav/friendsandfoes/common/entity/CopperGolemEntity;isKeyframeAnimationRunning(Lcom/faboslav/friendsandfoes/common/entity/animation/animator/loader/json/AnimationHolder;)Z",
         remap = false
      ),
      remap = false
   )
   private boolean plaincraft$skipMissingAnimation(CopperGolemEntity var1, AnimationHolder var2) {
      try {
         return var1.isKeyframeAnimationRunning(var2);
      } catch (RuntimeException var5) {
         String var4 = var5.getMessage();
         if (var4 != null && var4.startsWith("Keyframe animation '") && var4.endsWith("' is not added.")) {
            return true;
         } else {
            throw var5;
         }
      }
   }
}
