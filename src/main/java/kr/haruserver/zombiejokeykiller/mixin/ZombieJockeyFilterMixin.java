package kr.haruserver.zombiejokeykiller.mixin;

import de.z0rdak.yawp.api.core.RegionManager;
import de.z0rdak.yawp.core.flag.FlagState;
import de.z0rdak.yawp.core.region.IMarkableRegion;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;
import java.util.List;

@Mixin(ZombieEntity.class)
public abstract class ZombieJockeyFilterMixin {

    @Inject(
            method = "initialize",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/mob/ZombieEntity;startRiding(Lnet/minecraft/entity/Entity;ZZ)Z"),
            cancellable = true
    )
    private void cancelChickenJockey(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, EntityData entityData, CallbackInfoReturnable<EntityData> cir) {
        ZombieEntity self = (ZombieEntity) (Object) this;
        BlockPos fabricPos = self.getBlockPos();
        String worldName = world.toServerWorld().getRegistryKey().getValue().toString();

        var apiOpt = RegionManager.get().getDimRegionApiByKey(worldName);
        if (apiOpt.isPresent()) {
            Object regionApi = apiOpt.get();
            try {
                // 1. 리플렉션으로 getRegionsAt 메서드 획득
                // 팁: 런타임 매핑 이름이 다를 수 있으므로, 메서드 이름을 정확히 확인해야 합니다.
                // 여기서는 'getRegionsAt'이라는 이름을 가진 메서드를 찾습니다.
                Method getRegionsMethod = regionApi.getClass().getMethod("getRegionsAt", fabricPos.getClass());

                // 2. 메서드 실행 (fabricPos를 Object로 전달하면 런타임에서 class_2338로 매칭됨)
                List<?> regions = (List<?>) getRegionsMethod.invoke(regionApi, fabricPos);

                if (regions != null) {
                    boolean isMonsterSpawnDenied = regions.stream().anyMatch(region -> {
                        // IMarkableRegion 인터페이스는 공통으로 사용 가능하다고 가정
                        if (region instanceof IMarkableRegion r) {
                            var flag = r.getFlags().getFlagMap().get("spawning_monster");
                            return flag != null && flag.getState() == FlagState.DENIED;
                        }
                        return false;
                    });

                    // 3. 몬스터 스폰 차단 로직 수행
                    if (isMonsterSpawnDenied) {
                        self.discard();
                        cir.setReturnValue(entityData);
                    }
                }
            } catch (Exception ignored) {}
        }
    }
}