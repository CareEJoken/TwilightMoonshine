package twilightmoonshine.event;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomKing;
import twilightmoonshine.entity.MushroomMonster;

@EventBusSubscriber(modid = TwilightMoonshine.MODID)
public class EntitySetup {

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TwilightMoonshine.MOON_RABBIT.value(),
            Rabbit.createAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .build());
        event.put(TwilightMoonshine.MUSHROOM_MONSTER.value(),
            MushroomMonster.createAttributes().build());
        event.put(TwilightMoonshine.MUSHROOM_KING.value(),
            MushroomKing.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
            TwilightMoonshine.MUSHROOM_MONSTER.value(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            MushroomMonster::checkMushroomTowerSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
}
