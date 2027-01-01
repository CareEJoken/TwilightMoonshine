package twilightmoonshine.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightmoonshine.villager.TwilightVillagerTrades;

@Mixin(Villager.class)
public abstract class VillagerTradesMixin {

    @Inject(method = "updateTrades", at = @At("HEAD"), cancellable = true)
    private void twilightmoonshine$replaceTrades(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (TwilightVillagerTrades.tryReplaceLevelTrades(self, level)) {
            ci.cancel();
        }
    }

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void twilightmoonshine$appendTrades(ServerLevel level, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        TwilightVillagerTrades.appendLevelTrades(self, level);
    }
}
