package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWorldAfterEventsWrapper {

    public static final BedrockEntityDieAfterEventSignalWrapper ENTITY_DIE = new BedrockEntityDieAfterEventSignalWrapper();
    public static final BedrockEntityHurtAfterEventSignalWrapper ENTITY_HURT = new BedrockEntityHurtAfterEventSignalWrapper();
    public static final BedrockPlayerSpawnAfterEventSignalWrapper PLAYER_SPAWN = new BedrockPlayerSpawnAfterEventSignalWrapper();
    public static final BedrockPlayerLeaveAfterEventSignalWrapper PLAYER_LEAVE = new BedrockPlayerLeaveAfterEventSignalWrapper();
    public static final BedrockPlayerEmoteAfterEventSignalWrapper PLAYER_EMOTE = new BedrockPlayerEmoteAfterEventSignalWrapper();
    public static final BedrockWorldLoadAfterEventSignalWrapper WORLD_LOAD = new BedrockWorldLoadAfterEventSignalWrapper();

    @HostAccess.Export
    public final BedrockEntityDieAfterEventSignalWrapper entityDie = ENTITY_DIE;
    
    @HostAccess.Export
    public final BedrockEntityHurtAfterEventSignalWrapper entityHurt = ENTITY_HURT;
    
    @HostAccess.Export
    public final BedrockPlayerSpawnAfterEventSignalWrapper playerSpawn = PLAYER_SPAWN;
    
    @HostAccess.Export
    public final BedrockPlayerLeaveAfterEventSignalWrapper playerLeave = PLAYER_LEAVE;

    @HostAccess.Export
    public final BedrockPlayerEmoteAfterEventSignalWrapper playerEmote = PLAYER_EMOTE;

    @HostAccess.Export
    public final BedrockWorldLoadAfterEventSignalWrapper worldLoad = WORLD_LOAD;



    public BedrockWorldAfterEventsWrapper() {}

    @HostAccess.Export
    public Object blockContainerClosed() {
        throw new UnsupportedOperationException("WorldAfterEvents.blockContainerClosed not implemented");
    }

    @HostAccess.Export
    public Object blockContainerOpened() {
        throw new UnsupportedOperationException("WorldAfterEvents.blockContainerOpened not implemented");
    }

    @HostAccess.Export
    public Object blockExplode() {
        throw new UnsupportedOperationException("WorldAfterEvents.blockExplode not implemented");
    }

    @HostAccess.Export
    public Object buttonPush() {
        throw new UnsupportedOperationException("WorldAfterEvents.buttonPush not implemented");
    }

    @HostAccess.Export
    public Object dataDrivenEntityTrigger() {
        throw new UnsupportedOperationException("WorldAfterEvents.dataDrivenEntityTrigger not implemented");
    }

    @HostAccess.Export
    public Object effectAdd() {
        throw new UnsupportedOperationException("WorldAfterEvents.effectAdd not implemented");
    }

    @HostAccess.Export
    public Object entityContainerClosed() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityContainerClosed not implemented");
    }

    @HostAccess.Export
    public Object entityContainerOpened() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityContainerOpened not implemented");
    }



    @HostAccess.Export
    public Object entityHeal() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityHeal not implemented");
    }

    @HostAccess.Export
    public Object entityHealthChanged() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityHealthChanged not implemented");
    }

    @HostAccess.Export
    public Object entityHitBlock() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityHitBlock not implemented");
    }

    @HostAccess.Export
    public Object entityHitEntity() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityHitEntity not implemented");
    }



    @HostAccess.Export
    public Object entityItemDrop() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityItemDrop not implemented");
    }

    @HostAccess.Export
    public Object entityItemPickup() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityItemPickup not implemented");
    }

    @HostAccess.Export
    public Object entityLoad() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityLoad not implemented");
    }

    @HostAccess.Export
    public Object entityRemove() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityRemove not implemented");
    }

    @HostAccess.Export
    public Object entitySpawn() {
        throw new UnsupportedOperationException("WorldAfterEvents.entitySpawn not implemented");
    }

    @HostAccess.Export
    public Object entityUpgrade() {
        throw new UnsupportedOperationException("WorldAfterEvents.entityUpgrade not implemented");
    }

    @HostAccess.Export
    public Object explosion() {
        throw new UnsupportedOperationException("WorldAfterEvents.explosion not implemented");
    }

    @HostAccess.Export
    public Object gameRuleChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.gameRuleChange not implemented");
    }

    @HostAccess.Export
    public Object itemCompleteUse() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemCompleteUse not implemented");
    }

    @HostAccess.Export
    public Object itemReleaseUse() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemReleaseUse not implemented");
    }

    @HostAccess.Export
    public Object itemStartUse() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemStartUse not implemented");
    }

    @HostAccess.Export
    public Object itemStartUseOn() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemStartUseOn not implemented");
    }

    @HostAccess.Export
    public Object itemStopUse() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemStopUse not implemented");
    }

    @HostAccess.Export
    public Object itemStopUseOn() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemStopUseOn not implemented");
    }

    @HostAccess.Export
    public Object itemUse() {
        throw new UnsupportedOperationException("WorldAfterEvents.itemUse not implemented");
    }

    @HostAccess.Export
    public Object leverAction() {
        throw new UnsupportedOperationException("WorldAfterEvents.leverAction not implemented");
    }

    @HostAccess.Export
    public Object pistonActivate() {
        throw new UnsupportedOperationException("WorldAfterEvents.pistonActivate not implemented");
    }

    @HostAccess.Export
    public Object playerBreakBlock() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerBreakBlock not implemented");
    }

    @HostAccess.Export
    public Object playerButtonInput() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerButtonInput not implemented");
    }

    @HostAccess.Export
    public Object playerDimensionChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerDimensionChange not implemented");
    }



    @HostAccess.Export
    public Object playerGameModeChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerGameModeChange not implemented");
    }

    @HostAccess.Export
    public Object playerHotbarSelectedSlotChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerHotbarSelectedSlotChange not implemented");
    }

    @HostAccess.Export
    public Object playerInputModeChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerInputModeChange not implemented");
    }

    @HostAccess.Export
    public Object playerInputPermissionCategoryChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerInputPermissionCategoryChange not implemented");
    }

    @HostAccess.Export
    public Object playerInteractWithBlock() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerInteractWithBlock not implemented");
    }

    @HostAccess.Export
    public Object playerInteractWithEntity() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerInteractWithEntity not implemented");
    }

    @HostAccess.Export
    public Object playerInventoryItemChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerInventoryItemChange not implemented");
    }

    @HostAccess.Export
    public Object playerJoin() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerJoin not implemented");
    }



    @HostAccess.Export
    public Object playerPlaceBlock() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerPlaceBlock not implemented");
    }



    @HostAccess.Export
    public Object playerSwingStart() {
        throw new UnsupportedOperationException("WorldAfterEvents.playerSwingStart not implemented");
    }

    @HostAccess.Export
    public Object pressurePlatePop() {
        throw new UnsupportedOperationException("WorldAfterEvents.pressurePlatePop not implemented");
    }

    @HostAccess.Export
    public Object pressurePlatePush() {
        throw new UnsupportedOperationException("WorldAfterEvents.pressurePlatePush not implemented");
    }

    @HostAccess.Export
    public Object projectileHitBlock() {
        throw new UnsupportedOperationException("WorldAfterEvents.projectileHitBlock not implemented");
    }

    @HostAccess.Export
    public Object projectileHitEntity() {
        throw new UnsupportedOperationException("WorldAfterEvents.projectileHitEntity not implemented");
    }

    @HostAccess.Export
    public Object targetBlockHit() {
        throw new UnsupportedOperationException("WorldAfterEvents.targetBlockHit not implemented");
    }

    @HostAccess.Export
    public Object tripWireTrip() {
        throw new UnsupportedOperationException("WorldAfterEvents.tripWireTrip not implemented");
    }

    @HostAccess.Export
    public Object weatherChange() {
        throw new UnsupportedOperationException("WorldAfterEvents.weatherChange not implemented");
    }

    @HostAccess.Export
    public Object worldLoad() {
        throw new UnsupportedOperationException("WorldAfterEvents.worldLoad not implemented");
    }
}
