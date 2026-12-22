package fix.siftsnowfix.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Subtly Dungeons fa implementare SimpleSnowloggedBlock a OGNI blocco e, nel random tick,
 * se la luce di blocco è > 11 chiama setValue(SNOWLOGGED_LAYERS) senza controllare che la
 * proprietà esista. Su blocchi luminosi senza quella proprietà (portale del Sift) crasha.
 *
 * Qui intercettiamo BlockStateBase.randomTick, che viene eseguito PRIMA di
 * BlockBehaviour.randomTick, quindi l'ordine tra le mod non conta, e saltiamo il tick
 * solo nella condizione esatta che causerebbe il crash.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    private static final boolean SUBTLYD = FabricLoader.getInstance().isModLoaded("subtlyd");

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void siftfix$skipCrashingTick(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!SUBTLYD) return;
        BlockState state = (BlockState) (Object) this;
        if (!state.hasProperty(BlockStateProperties.SNOWLOGGED_LAYERS)
                && level.getBrightness(LightLayer.BLOCK, pos) > 11) {
            ci.cancel();
        }
    }
}
