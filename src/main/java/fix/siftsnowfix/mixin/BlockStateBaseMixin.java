
package fix.siftsnowfix.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    private static final boolean SUBTLYD =
            FabricLoader.getInstance().isModLoaded("subtlyd");

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void siftfix$skipCrashingTick(
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {
        if (!SUBTLYD) return;

        BlockState state = (BlockState) (Object) this;

        boolean hasSnowloggedLayers = state.getProperties().stream()
                .anyMatch(property ->
                        property.getName().equals("snowlogged_layers"));

        if (!hasSnowloggedLayers
                && level.getBrightness(LightLayer.BLOCK, pos) > 11) {
            ci.cancel();
        }
    }
}
