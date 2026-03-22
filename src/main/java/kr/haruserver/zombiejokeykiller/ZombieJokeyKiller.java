package kr.haruserver.zombiejokeykiller;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.server.world.ServerWorld;

public class ZombieJokeyKiller implements ModInitializer {

    @Override
    public void onInitialize() {
        // Chicken Cleaner 로직 등록
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // 서버 부하 방지를 위해 1초(20틱)마다 실행
            if (server.getTicks() % 20 != 0) return;

            for (ServerWorld world : server.getWorlds()) {
                // 월드 내 모든 엔티티를 순회하며 닭 탐색
                for (var entity : world.iterateEntities()) {
                    if (entity instanceof ChickenEntity chicken) {

                        // Y 좌표가 50 이하인 경우
                        if (chicken.getY() <= 50.0) {
                            // discard()는 아이템이나 경험치를 남기지 않고 엔티티를 즉시 삭제합니다.
                            chicken.discard();

                            // 팁: 작동 여부를 확인하고 싶다면 아래 로그 주석을 해제하세요.
                            // System.out.println("[ZombieJokeyKiller] Y=50 이하 닭 제거: " + chicken.getBlockPos());
                        }
                    }
                }
            }
        });

        System.out.println("[ZombieJokeyKiller] Chicken Cleaner 가 성공적으로 등록되었습니다.");
    }
}