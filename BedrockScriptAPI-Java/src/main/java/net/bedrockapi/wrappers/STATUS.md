# Wrapper & Method Implementation Status

## Utilities
Internal infrastructure — not part of the Bedrock API surface.

| File | Role |
|---|---|
| `BedrockComponentHelper.java` | Resolves component identifier strings to wrapper instances |
| `BedrockProxyObject.java` | Base class for all wrappers; handles GraalVM JS property dispatch |
| `BedrockVector2Wrapper.java` | { x, y } value object |
| `BedrockVector3Wrapper.java` | { x, y, z } value object |
| `BedrockVectorXZWrapper.java` | Horizontal-only vector |
| `VectorHelper.java` | Converts between Bedrock Vector3 and Minecraft Vec3/BlockPos |

---

## Implemented Methods
`[x]` = Verified with add-on test. `[ ]` = Implemented in Java, pending test.

### `BedrockBlockPermutationWrapper.java`
- [ ] `localizationKey()`
- [ ] `canBeDestroyedByLiquidSpread()`
- [ ] `canContainLiquid()`
- [ ] `getItemStack()`
- [ ] `getTags()`
- [ ] `hasTag()`
- [ ] `isLiquidBlocking()`
- [ ] `liquidSpreadCausesSpawn()`
- [ ] `blockName()`
- [ ] `name()`

### `BedrockBlockTypeWrapper.java`
- [ ] `id()`

### `BedrockBlockTypesWrapper.java`
- [ ] `getAll()`

### `BedrockBlockWrapper.java`
- [ ] `dimension()`
- [ ] `isAir()`
- [ ] `isLiquid()`
- [ ] `isValid()`
- [ ] `isWaterlogged()`
- [ ] `localizationKey()`
- [ ] `location()`
- [ ] `permutation()`
- [ ] `typeId()`
- [ ] `x()`
- [ ] `y()`
- [ ] `z()`
- [ ] `above()`
- [ ] `below()`
- [ ] `bottomCenter()`
- [ ] `canBeDestroyedByLiquidSpread()`
- [ ] `canContainLiquid()`
- [ ] `center()`
- [ ] `east()`
- [ ] `getComponents()`
- [ ] `getItemStack()`
- [ ] `getLightLevel()`
- [ ] `getRedstonePower()`
- [ ] `getSkyLightLevel()`
- [ ] `getTags()`
- [ ] `hasComponent()`
- [ ] `hasTag()`
- [ ] `isLiquidBlocking()`
- [ ] `liquidCanFlowFromDirection()`
- [ ] `liquidSpreadCausesSpawn()`
- [ ] `matches()`
- [ ] `north()`
- [ ] `offset()`
- [ ] `setPermutation()`
- [ ] `setType()`
- [ ] `setWaterlogged()`
- [ ] `south()`
- [ ] `west()`

### `BedrockComponentWrapper.java`
- [ ] `typeId()`

### `BedrockContainerSlotWrapper.java`
- [ ] `amount()`
- [ ] `isStackable()`
- [ ] `isValid()`
- [ ] `maxAmount()`
- [ ] `typeId()`
- [ ] `getItem()`
- [ ] `getLore()`
- [ ] `getRawLore()`
- [ ] `getTags()`
- [ ] `hasItem()`
- [ ] `hasTag()`
- [ ] `isStackableWith()`
- [ ] `setItem()`
- [ ] `setLore()`

### `BedrockContainerWrapper.java`
- [ ] `size()`
- [ ] `emptySlotsCount()`
- [ ] `getItem()`
- [ ] `setItem()`
- [ ] `addItem()`
- [ ] `clearAll()`
- [ ] `swapItems()`

### `BedrockCustomCommandRegistryWrapper.java`
- [ ] `registerEnum()`
- [x] `registerCommand()`

### `BedrockDimensionWrapper.java`
- [ ] `heightRange()`
- [x] `id()`
- [ ] `localizationKey()`
- [ ] `createExplosion()`
- [ ] `getBiome()`
- [ ] `getBlock()`
- [ ] `getBlockAbove()`
- [ ] `getBlockBelow()`
- [ ] `getBlockFromRay()`
- [ ] `getEntitiesFromRay()`
- [ ] `getLightLevel()`
- [ ] `getPlayers()`
- [ ] `getSkyLightLevel()`
- [ ] `getTopmostBlock()`
- [ ] `isChunkLoaded()`
- [ ] `playSound()`
- [ ] `runCommand()`
- [ ] `setBlockPermutation()`
- [ ] `setBlockType()`
- [ ] `setWeather()`
- [ ] `spawnEntity()`
- [ ] `spawnItem()`
- [ ] `spawnParticle()`

### `BedrockEffectWrapper.java`
- [ ] `amplifier()`
- [ ] `duration()`

### `BedrockEntityAttributeComponentWrapper.java`
- [ ] `setCurrentValue()`

### `BedrockEntityDamageSourceWrapper.java`
- [ ] `cause()`
- [x] `damagingEntity()`

### `BedrockEntityDieAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockEntityEquippableComponentWrapper.java`
- [ ] `getEquipment()`
- [ ] `setEquipment()`

### `BedrockEntityHurtAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockEntityHurtBeforeEventSignalWrapper.java`
- [x] `subscribe()`
- [x] `unsubscribe()`

### `BedrockEntityInventoryComponentWrapper.java`
- [ ] `getContainer()`

### `BedrockEntityTypeWrapper.java`
- [ ] `id()`

### `BedrockEntityTypesWrapper.java`
- [ ] `getAll()`

### `BedrockEntityWrapper.java`
- [x] `getDimension()`
- [x] `getId()`
- [ ] `getIsClimbing()`
- [ ] `getIsFalling()`
- [ ] `getIsInWater()`
- [ ] `getIsOnGround()`
- [ ] `getIsSleeping()`
- [ ] `getIsSneaking()`
- [ ] `getIsSprinting()`
- [ ] `getIsSwimming()`
- [ ] `getIsValid()`
- [ ] `localizationKey()`
- [x] `getLocation()`
- [ ] `getNameTag()`
- [x] `getTypeId()`
- [ ] `addEffect()`
- [ ] `addItem()`
- [ ] `addTag()`
- [ ] `applyDamage()`
- [ ] `applyImpulse()`
- [ ] `applyKnockback()`
- [ ] `clearDynamicProperties()`
- [ ] `clearVelocity()`
- [x] `extinguishFire()`
- [ ] `getAABB()`
- [ ] `getBlockStandingOn()`
- [ ] `getComponents()`
- [ ] `getComponent()`
- [x] `getDynamicProperty()`
- [x] `getDynamicPropertyIds()`
- [ ] `getDynamicPropertyTotalByteCount()`
- [ ] `getEffect()`
- [ ] `getEffects()`
- [ ] `getHeadLocation()`
- [ ] `getRotation()`
- [ ] `getTags()`
- [ ] `getVelocity()`
- [ ] `getViewDirection()`
- [ ] `hasComponent()`
- [ ] `hasTag()`
- [ ] `kill()`
- [ ] `lookAt()`
- [ ] `remove()`
- [ ] `removeEffect()`
- [ ] `removeTag()`
- [ ] `runCommand()`
- [ ] `setDynamicProperties()`
- [x] `setDynamicProperty()`
- [ ] `setOnFire()`
- [ ] `setRotation()`
- [ ] `teleport()`
- [ ] `tryTeleport()`

### `BedrockGameRulesWrapper.java`
- [ ] `commandBlockOutput()`
- [ ] `commandBlocksEnabled()`
- [ ] `doDayLightCycle()`
- [ ] `doEntityDrops()`
- [ ] `doFireTick()`
- [ ] `doImmediateRespawn()`
- [ ] `doInsomnia()`
- [ ] `doLimitedCrafting()`
- [ ] `doMobLoot()`
- [ ] `doMobSpawning()`
- [ ] `doTileDrops()`
- [ ] `doWeatherCycle()`
- [ ] `drowningDamage()`
- [ ] `fallDamage()`
- [ ] `fireDamage()`
- [ ] `freezeDamage()`
- [ ] `functionCommandLimit()`
- [ ] `keepInventory()`
- [ ] `maxCommandChainLength()`
- [ ] `mobGriefing()`
- [ ] `naturalRegeneration()`
- [ ] `playersSleepingPercentage()`
- [ ] `projectilesCanBreakBlocks()`
- [ ] `pvp()`
- [ ] `randomTickSpeed()`
- [ ] `recipesUnlock()`
- [ ] `respawnBlocksExplode()`
- [ ] `sendCommandFeedback()`
- [ ] `showBorderEffect()`
- [ ] `showCoordinates()`
- [ ] `showDaysPlayed()`
- [ ] `showDeathMessages()`
- [ ] `showRecipeMessages()`
- [ ] `showTags()`
- [ ] `spawnRadius()`
- [ ] `tntExplodes()`
- [ ] `tntExplosionDropDecay()`

### `BedrockItemEnchantableComponentWrapper.java`
- [ ] `addEnchantment()`

### `BedrockItemStackWrapper.java`
- [ ] `getTypeId()`
- [ ] `getAmount()`
- [ ] `setAmount()`
- [ ] `getComponent()`
- [ ] `hasComponent()`

### `BedrockItemTypeWrapper.java`
- [ ] `id()`

### `BedrockItemTypesWrapper.java`
- [ ] `getAll()`

### `BedrockPlayerEmoteAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockPlayerLeaveAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockPlayerSpawnAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockPlayerWrapper.java`
- [ ] `commandPermissionLevel()`
- [ ] `getIsFlying()`
- [ ] `getIsGliding()`
- [ ] `getIsJumping()`
- [ ] `getLevel()`
- [x] `getName()`
- [ ] `name()`
- [ ] `nameTag()`
- [ ] `location()`
- [ ] `getPlayerPermissionLevel()`
- [ ] `getSelectedSlotIndex()`
- [ ] `getTotalXpNeededForNextLevel()`
- [ ] `getXpEarnedAtCurrentLevel()`
- [ ] `addExperience()`
- [ ] `addLevels()`
- [ ] `getGameMode()`
- [ ] `getItemCooldown()`
- [ ] `getSpawnPoint()`
- [ ] `getTotalXp()`
- [ ] `playSound()`
- [ ] `resetLevel()`
- [x] `sendMessage()`
- [ ] `setGameMode()`
- [ ] `setSpawnPoint()`
- [ ] `spawnParticle()`
- [ ] `startItemCooldown()`

### `BedrockScoreboardObjectiveWrapper.java`
- [ ] `displayName()`
- [ ] `id()`
- [ ] `isValid()`
- [ ] `addScore()`
- [ ] `getParticipants()`
- [ ] `getScore()`
- [ ] `getScores()`
- [ ] `hasParticipant()`
- [ ] `removeParticipant()`
- [ ] `setScore()`

### `BedrockScoreboardWrapper.java`
- [ ] `addObjective()`
- [ ] `getObjective()`
- [ ] `getObjectives()`
- [ ] `removeObjective()`

### `BedrockSystemShutdownBeforeEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockSystemStartupBeforeEventSignalWrapper.java`
- [x] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockSystemWrapper.java`
- [ ] `currentTick()`
- [ ] `clearRun()`
- [x] `run()`
- [x] `runInterval()`
- [x] `runTimeout()`

### `BedrockWorldBeforeEventsWrapper.java`
- [x] `entityHurt()`

### `BedrockWorldInitializeAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockWorldInitializeAfterEventWrapper.java`
- [ ] `itemComponentRegistry()`
- [ ] `blockComponentRegistry()`

### `BedrockWorldLoadAfterEventSignalWrapper.java`
- [ ] `subscribe()`
- [ ] `unsubscribe()`

### `BedrockWorldWrapper.java`
- [ ] `isHardcore()`
- [ ] `seed()`
- [ ] `clearDynamicProperties()`
- [ ] `getAbsoluteTime()`
- [x] `getAllPlayers()`
- [ ] `getDay()`
- [ ] `getDefaultSpawnLocation()`
- [ ] `getDifficulty()`
- [ ] `getDimension()`
- [x] `getDynamicProperty()`
- [ ] `getDynamicPropertyIds()`
- [ ] `getDynamicPropertyTotalByteCount()`
- [ ] `getEntity()`
- [ ] `getMoonPhase()`
- [ ] `getPlayers()`
- [ ] `getTimeOfDay()`
- [x] `sendMessage()`
- [ ] `setAbsoluteTime()`
- [ ] `setDefaultSpawnLocation()`
- [ ] `setDifficulty()`
- [ ] `setDynamicProperties()`
- [x] `setDynamicProperty()`
- [ ] `setTimeOfDay()`

---

## Pure Stubs (UnsupportedOperationException)
The following classes have no implementation yet and throw `UnsupportedOperationException` on access:

- `BedrockAABBWrapper.java`
- `BedrockAimAssistCategorySettingsWrapper.java`
- `BedrockAimAssistCategoryWrapper.java`
- `BedrockAimAssistPresetSettingsWrapper.java`
- `BedrockAimAssistPresetWrapper.java`
- `BedrockAimAssistRegistryWrapper.java`
- `BedrockAnimationOptionsWrapper.java`
- `BedrockBiomeFilterWrapper.java`
- `BedrockBiomeTypeWrapper.java`
- `BedrockBiomeTypesWrapper.java`
- `BedrockBlockBoundingBoxWrapper.java`
- `BedrockBlockComponentBlockBreakEventWrapper.java`
- `BedrockBlockComponentBlockStateChangeEventWrapper.java`
- `BedrockBlockComponentEntityEventWrapper.java`
- `BedrockBlockComponentEntityFallOnEventWrapper.java`
- `BedrockBlockComponentOnPlaceEventWrapper.java`
- `BedrockBlockComponentPlayerBreakEventWrapper.java`
- `BedrockBlockComponentPlayerInteractEventWrapper.java`
- `BedrockBlockComponentPlayerPlaceBeforeEventWrapper.java`
- `BedrockBlockComponentRandomTickEventWrapper.java`
- `BedrockBlockComponentRedstoneUpdateEventWrapper.java`
- `BedrockBlockComponentRegistryWrapper.java`
- `BedrockBlockComponentStepOffEventWrapper.java`
- `BedrockBlockComponentStepOnEventWrapper.java`
- `BedrockBlockComponentTickEventWrapper.java`
- `BedrockBlockComponentWrapper.java`
- `BedrockBlockContainerAccessEventOptionsWrapper.java`
- `BedrockBlockContainerClosedAfterEventSignalWrapper.java`
- `BedrockBlockContainerClosedAfterEventWrapper.java`
- `BedrockBlockContainerOpenedAfterEventSignalWrapper.java`
- `BedrockBlockContainerOpenedAfterEventWrapper.java`
- `BedrockBlockCustomComponentAlreadyRegisteredErrorWrapper.java`
- `BedrockBlockCustomComponentInstanceWrapper.java`
- `BedrockBlockCustomComponentReloadNewComponentErrorWrapper.java`
- `BedrockBlockCustomComponentReloadNewEventErrorWrapper.java`
- `BedrockBlockCustomComponentReloadVersionErrorWrapper.java`
- `BedrockBlockCustomComponentWrapper.java`
- `BedrockBlockEventOptionsWrapper.java`
- `BedrockBlockEventWrapper.java`
- `BedrockBlockExplodeAfterEventSignalWrapper.java`
- `BedrockBlockExplodeAfterEventWrapper.java`
- `BedrockBlockFillOptionsWrapper.java`
- `BedrockBlockFilterWrapper.java`
- `BedrockBlockFluidContainerComponentWrapper.java`
- `BedrockBlockHitInformationWrapper.java`
- `BedrockBlockInventoryComponentWrapper.java`
- `BedrockBlockLocationIteratorWrapper.java`
- `BedrockBlockMapColorComponentWrapper.java`
- `BedrockBlockMovableComponentWrapper.java`
- `BedrockBlockPistonComponentWrapper.java`
- `BedrockBlockPrecipitationInteractionsComponentWrapper.java`
- `BedrockBlockRaycastHitWrapper.java`
- `BedrockBlockRaycastOptionsWrapper.java`
- `BedrockBlockRecordPlayerComponentWrapper.java`
- `BedrockBlockRedstoneProducerComponentWrapper.java`
- `BedrockBlockSignComponentWrapper.java`
- `BedrockBlockStateTypeWrapper.java`
- `BedrockBlockStatesWrapper.java`
- `BedrockBlockVolumeBaseWrapper.java`
- `BedrockBlockVolumeWrapper.java`
- `BedrockBookErrorWrapper.java`
- `BedrockBookPageContentErrorWrapper.java`
- `BedrockButtonPushAfterEventSignalWrapper.java`
- `BedrockButtonPushAfterEventWrapper.java`
- `BedrockCameraAttachOptionsWrapper.java`
- `BedrockCameraFadeOptionsWrapper.java`
- `BedrockCameraFadeTimeOptionsWrapper.java`
- `BedrockCameraFixedBoomOptionsWrapper.java`
- `BedrockCameraFovOptionsWrapper.java`
- `BedrockCameraSetFacingOptionsWrapper.java`
- `BedrockCameraSetLocationOptionsWrapper.java`
- `BedrockCameraSetPosOptionsWrapper.java`
- `BedrockCameraSetRotOptionsWrapper.java`
- `BedrockCameraTargetOptionsWrapper.java`
- `BedrockCameraWrapper.java`
- `BedrockCatmullRomSplineWrapper.java`
- `BedrockClientSystemInfoWrapper.java`
- `BedrockCommandErrorWrapper.java`
- `BedrockCommandResultWrapper.java`
- `BedrockContainerAccessSourceFilterWrapper.java`
- `BedrockContainerAccessSourceWrapper.java`
- `BedrockContainerRulesErrorWrapper.java`
- `BedrockContainerRulesWrapper.java`
- `BedrockCustomCommandErrorWrapper.java`
- `BedrockCustomCommandOriginWrapper.java`
- `BedrockCustomCommandParameterWrapper.java`
- `BedrockCustomCommandResultWrapper.java`
- `BedrockCustomCommandWrapper.java`
- `BedrockCustomComponentInvalidRegistryErrorWrapper.java`
- `BedrockCustomComponentNameErrorWrapper.java`
- `BedrockCustomComponentParametersWrapper.java`
- `BedrockCustomDimensionAlreadyRegisteredErrorWrapper.java`
- `BedrockCustomDimensionInvalidRegistryErrorWrapper.java`
- `BedrockCustomDimensionNameErrorWrapper.java`
- `BedrockCustomDimensionReloadNewDimensionErrorWrapper.java`
- `BedrockCustomTextureWrapper.java`
- `BedrockDamagedByEntityConditionWrapper.java`
- `BedrockDataDrivenEntityTriggerAfterEventSignalWrapper.java`
- `BedrockDataDrivenEntityTriggerAfterEventWrapper.java`
- `BedrockDefinitionModifierWrapper.java`
- `BedrockDimensionLocationWrapper.java`
- `BedrockDimensionRegistryWrapper.java`
- `BedrockDimensionTypeWrapper.java`
- `BedrockDimensionTypesWrapper.java`
- `BedrockEaseOptionsWrapper.java`
- `BedrockEffectAddAfterEventSignalWrapper.java`
- `BedrockEffectAddAfterEventWrapper.java`
- `BedrockEffectAddBeforeEventSignalWrapper.java`
- `BedrockEffectAddBeforeEventWrapper.java`
- `BedrockEffectTypeWrapper.java`
- `BedrockEffectTypesWrapper.java`
- `BedrockEmptyLootItemWrapper.java`
- `BedrockEnchantInfoWrapper.java`
- `BedrockEnchantRandomEquipmentFunctionWrapper.java`
- `BedrockEnchantRandomlyFunctionWrapper.java`
- `BedrockEnchantWithLevelsFunctionWrapper.java`
- `BedrockEnchantmentLevelOutOfBoundsErrorWrapper.java`
- `BedrockEnchantmentTypeNotCompatibleErrorWrapper.java`
- `BedrockEnchantmentTypeUnknownIdErrorWrapper.java`
- `BedrockEnchantmentTypeWrapper.java`
- `BedrockEnchantmentTypesWrapper.java`
- `BedrockEnchantmentWrapper.java`
- `BedrockEntityAddRiderComponentWrapper.java`
- `BedrockEntityAgeableComponentWrapper.java`
- `BedrockEntityApplyDamageByProjectileOptionsWrapper.java`
- `BedrockEntityApplyDamageOptionsWrapper.java`
- `BedrockEntityBaseMovementComponentWrapper.java`
- `BedrockEntityBreathableComponentWrapper.java`
- `BedrockEntityCanClimbComponentWrapper.java`
- `BedrockEntityCanFlyComponentWrapper.java`
- `BedrockEntityCanPowerJumpComponentWrapper.java`
- `BedrockEntityColor2ComponentWrapper.java`
- `BedrockEntityColorComponentWrapper.java`
- `BedrockEntityComponentWrapper.java`
- `BedrockEntityContainerAccessEventOptionsWrapper.java`
- `BedrockEntityContainerClosedAfterEventSignalWrapper.java`
- `BedrockEntityContainerClosedAfterEventWrapper.java`
- `BedrockEntityContainerOpenedAfterEventSignalWrapper.java`
- `BedrockEntityContainerOpenedAfterEventWrapper.java`
- `BedrockEntityDataDrivenTriggerEventOptionsWrapper.java`
- `BedrockEntityDefinitionFeedItemWrapper.java`
- `BedrockEntityDieAfterEventWrapper.java`
- `BedrockEntityEffectOptionsWrapper.java`
- `BedrockEntityEnderInventoryComponentWrapper.java`
- `BedrockEntityEventOptionsWrapper.java`
- `BedrockEntityExhaustionComponentWrapper.java`
- `BedrockEntityFilterWrapper.java`
- `BedrockEntityFireImmuneComponentWrapper.java`
- `BedrockEntityFloatsInLiquidComponentWrapper.java`
- `BedrockEntityFlyingSpeedComponentWrapper.java`
- `BedrockEntityFrictionModifierComponentWrapper.java`
- `BedrockEntityHasMarkVariantConditionWrapper.java`
- `BedrockEntityHasVariantConditionWrapper.java`
- `BedrockEntityHealAfterEventSignalWrapper.java`
- `BedrockEntityHealAfterEventWrapper.java`
- `BedrockEntityHealBeforeEventSignalWrapper.java`
- `BedrockEntityHealBeforeEventWrapper.java`
- `BedrockEntityHealEventOptionsWrapper.java`
- `BedrockEntityHealSourceWrapper.java`
- `BedrockEntityHealableComponentWrapper.java`
- `BedrockEntityHealthChangedAfterEventSignalWrapper.java`
- `BedrockEntityHealthChangedAfterEventWrapper.java`
- `BedrockEntityHealthComponentWrapper.java`
- `BedrockEntityHitBlockAfterEventSignalWrapper.java`
- `BedrockEntityHitBlockAfterEventWrapper.java`
- `BedrockEntityHitEntityAfterEventSignalWrapper.java`
- `BedrockEntityHitEntityAfterEventWrapper.java`
- `BedrockEntityHitInformationWrapper.java`
- `BedrockEntityHungerComponentWrapper.java`
- `BedrockEntityHurtAfterEventOptionsWrapper.java`
- `BedrockEntityHurtAfterEventWrapper.java`
- `BedrockEntityHurtBeforeEventOptionsWrapper.java`
- `BedrockEntityHurtBeforeEventWrapper.java`
- `BedrockEntityIsBabyComponentWrapper.java`
- `BedrockEntityIsChargedComponentWrapper.java`
- `BedrockEntityIsChestedComponentWrapper.java`
- `BedrockEntityIsDyeableComponentWrapper.java`
- `BedrockEntityIsHiddenWhenInvisibleComponentWrapper.java`
- `BedrockEntityIsIgnitedComponentWrapper.java`
- `BedrockEntityIsIllagerCaptainComponentWrapper.java`
- `BedrockEntityIsSaddledComponentWrapper.java`
- `BedrockEntityIsShakingComponentWrapper.java`
- `BedrockEntityIsShearedComponentWrapper.java`
- `BedrockEntityIsStackableComponentWrapper.java`
- `BedrockEntityIsStunnedComponentWrapper.java`
- `BedrockEntityIsTamedComponentWrapper.java`
- `BedrockEntityItemComponentWrapper.java`
- `BedrockEntityItemDropAfterEventSignalWrapper.java`
- `BedrockEntityItemDropAfterEventWrapper.java`
- `BedrockEntityItemDropEventOptionsWrapper.java`
- `BedrockEntityItemPickupAfterEventSignalWrapper.java`
- `BedrockEntityItemPickupAfterEventWrapper.java`
- `BedrockEntityItemPickupBeforeEventSignalWrapper.java`
- `BedrockEntityItemPickupBeforeEventWrapper.java`
- `BedrockEntityItemPickupEventOptionsWrapper.java`
- `BedrockEntityKilledConditionWrapper.java`
- `BedrockEntityLavaMovementComponentWrapper.java`
- `BedrockEntityLeashableComponentWrapper.java`
- `BedrockEntityLoadAfterEventSignalWrapper.java`
- `BedrockEntityLoadAfterEventWrapper.java`
- `BedrockEntityMarkVariantComponentWrapper.java`
- `BedrockEntityMovementAmphibiousComponentWrapper.java`
- `BedrockEntityMovementBasicComponentWrapper.java`
- `BedrockEntityMovementComponentWrapper.java`
- `BedrockEntityMovementFlyComponentWrapper.java`
- `BedrockEntityMovementGenericComponentWrapper.java`
- `BedrockEntityMovementGlideComponentWrapper.java`
- `BedrockEntityMovementHoverComponentWrapper.java`
- `BedrockEntityMovementJumpComponentWrapper.java`
- `BedrockEntityMovementSkipComponentWrapper.java`
- `BedrockEntityMovementSwayComponentWrapper.java`
- `BedrockEntityNavigationClimbComponentWrapper.java`
- `BedrockEntityNavigationComponentWrapper.java`
- `BedrockEntityNavigationFloatComponentWrapper.java`
- `BedrockEntityNavigationFlyComponentWrapper.java`
- `BedrockEntityNavigationGenericComponentWrapper.java`
- `BedrockEntityNavigationHoverComponentWrapper.java`
- `BedrockEntityNavigationWalkComponentWrapper.java`
- `BedrockEntityOnFireComponentWrapper.java`
- `BedrockEntityProjectileComponentWrapper.java`
- `BedrockEntityPushThroughComponentWrapper.java`
- `BedrockEntityQueryOptionsWrapper.java`
- `BedrockEntityQueryPropertyOptionsWrapper.java`
- `BedrockEntityQueryScoreOptionsWrapper.java`
- `BedrockEntityRaycastHitWrapper.java`
- `BedrockEntityRaycastOptionsWrapper.java`
- `BedrockEntityRemoveAfterEventSignalWrapper.java`
- `BedrockEntityRemoveAfterEventWrapper.java`
- `BedrockEntityRemoveBeforeEventSignalWrapper.java`
- `BedrockEntityRemoveBeforeEventWrapper.java`
- `BedrockEntityRideableComponentWrapper.java`
- `BedrockEntityRidingComponentWrapper.java`
- `BedrockEntitySaturationComponentWrapper.java`
- `BedrockEntityScaleComponentWrapper.java`
- `BedrockEntitySkinIdComponentWrapper.java`
- `BedrockEntitySpawnAfterEventSignalWrapper.java`
- `BedrockEntitySpawnAfterEventWrapper.java`
- `BedrockEntitySpawnErrorWrapper.java`
- `BedrockEntityStrengthComponentWrapper.java`
- `BedrockEntityTameMountComponentWrapper.java`
- `BedrockEntityTameableComponentWrapper.java`
- `BedrockEntityTypeFamilyComponentWrapper.java`
- `BedrockEntityUnderwaterMovementComponentWrapper.java`
- `BedrockEntityUpgradeAfterEventSignalWrapper.java`
- `BedrockEntityUpgradeAfterEventWrapper.java`
- `BedrockEntityVariantComponentWrapper.java`
- `BedrockEntityVisibilityRulesWrapper.java`
- `BedrockEntityWantsJockeyComponentWrapper.java`
- `BedrockEntityWaypointWrapper.java`
- `BedrockEqualsComparisonWrapper.java`
- `BedrockExplorationMapFunctionWrapper.java`
- `BedrockExplosionAfterEventSignalWrapper.java`
- `BedrockExplosionAfterEventWrapper.java`
- `BedrockExplosionBeforeEventSignalWrapper.java`
- `BedrockExplosionBeforeEventWrapper.java`
- `BedrockExplosionDecayFunctionWrapper.java`
- `BedrockExplosionOptionsWrapper.java`
- `BedrockFeedItemEffectWrapper.java`
- `BedrockFeedItemWrapper.java`
- `BedrockFillContainerFunctionWrapper.java`
- `BedrockFluidContainerWrapper.java`
- `BedrockGameRuleChangeAfterEventSignalWrapper.java`
- `BedrockGameRuleChangeAfterEventWrapper.java`
- `BedrockGetBlocksStandingOnOptionsWrapper.java`
- `BedrockGreaterThanComparisonWrapper.java`
- `BedrockGreaterThanOrEqualsComparisonWrapper.java`
- `BedrockHotbarEventOptionsWrapper.java`
- `BedrockISerializableWrapper.java`
- `BedrockInputEventOptionsWrapper.java`
- `BedrockInputInfoWrapper.java`
- `BedrockInvalidBlockComponentErrorWrapper.java`
- `BedrockInvalidContainerErrorWrapper.java`
- `BedrockInvalidContainerSlotErrorWrapper.java`
- `BedrockInvalidEntityComponentErrorWrapper.java`
- `BedrockInvalidEntityErrorWrapper.java`
- `BedrockInvalidItemStackErrorWrapper.java`
- `BedrockInvalidIteratorErrorWrapper.java`
- `BedrockInvalidPotionDeliveryTypeErrorWrapper.java`
- `BedrockInvalidPotionEffectTypeErrorWrapper.java`
- `BedrockInvalidStructureErrorWrapper.java`
- `BedrockInvalidWaypointErrorWrapper.java`
- `BedrockInvalidWaypointTextureSelectorErrorWrapper.java`
- `BedrockInventoryItemEventOptionsWrapper.java`
- `BedrockIsBabyConditionWrapper.java`
- `BedrockItemBookComponentWrapper.java`
- `BedrockItemCompleteUseAfterEventSignalWrapper.java`
- `BedrockItemCompleteUseAfterEventWrapper.java`
- `BedrockItemCompleteUseEventWrapper.java`
- `BedrockItemComponentBeforeDurabilityDamageEventWrapper.java`
- `BedrockItemComponentCompleteUseEventWrapper.java`
- `BedrockItemComponentConsumeEventWrapper.java`
- `BedrockItemComponentHitEntityEventWrapper.java`
- `BedrockItemComponentMineBlockEventWrapper.java`
- `BedrockItemComponentRegistryWrapper.java`
- `BedrockItemComponentUseEventWrapper.java`
- `BedrockItemComponentUseOnEventWrapper.java`
- `BedrockItemComponentWrapper.java`
- `BedrockItemCompostableComponentWrapper.java`
- `BedrockItemCooldownComponentWrapper.java`
- `BedrockItemCustomComponentAlreadyRegisteredErrorWrapper.java`
- `BedrockItemCustomComponentInstanceWrapper.java`
- `BedrockItemCustomComponentReloadNewComponentErrorWrapper.java`
- `BedrockItemCustomComponentReloadNewEventErrorWrapper.java`
- `BedrockItemCustomComponentReloadVersionErrorWrapper.java`
- `BedrockItemCustomComponentWrapper.java`
- `BedrockItemDurabilityComponentWrapper.java`
- `BedrockItemDyeableComponentWrapper.java`
- `BedrockItemFilterWrapper.java`
- `BedrockItemFoodComponentWrapper.java`
- `BedrockItemInventoryComponentWrapper.java`
- `BedrockItemPotionComponentWrapper.java`
- `BedrockItemReleaseUseAfterEventSignalWrapper.java`
- `BedrockItemReleaseUseAfterEventWrapper.java`
- `BedrockItemStartUseAfterEventSignalWrapper.java`
- `BedrockItemStartUseAfterEventWrapper.java`
- `BedrockItemStartUseOnAfterEventSignalWrapper.java`
- `BedrockItemStartUseOnAfterEventWrapper.java`
- `BedrockItemStopUseAfterEventSignalWrapper.java`
- `BedrockItemStopUseAfterEventWrapper.java`
- `BedrockItemStopUseOnAfterEventSignalWrapper.java`
- `BedrockItemStopUseOnAfterEventWrapper.java`
- `BedrockItemUseAfterEventSignalWrapper.java`
- `BedrockItemUseAfterEventWrapper.java`
- `BedrockItemUseBeforeEventSignalWrapper.java`
- `BedrockItemUseBeforeEventWrapper.java`
- `BedrockItemUseOnEventWrapper.java`
- `BedrockJigsawPlaceOptionsWrapper.java`
- `BedrockJigsawStructurePlaceOptionsWrapper.java`
- `BedrockKilledByEntityConditionWrapper.java`
- `BedrockKilledByPlayerConditionWrapper.java`
- `BedrockKilledByPlayerOrPetsConditionWrapper.java`
- `BedrockLessThanComparisonWrapper.java`
- `BedrockLessThanOrEqualsComparisonWrapper.java`
- `BedrockLeverActionAfterEventSignalWrapper.java`
- `BedrockLeverActionAfterEventWrapper.java`
- `BedrockLinearSplineWrapper.java`
- `BedrockListBlockVolumeWrapper.java`
- `BedrockLocationInUnloadedChunkErrorWrapper.java`
- `BedrockLocationOutOfWorldBoundariesErrorWrapper.java`
- `BedrockLocationWaypointWrapper.java`
- `BedrockLocatorBarErrorWrapper.java`
- `BedrockLocatorBarWrapper.java`
- `BedrockLootItemConditionWrapper.java`
- `BedrockLootItemFunctionWrapper.java`
- `BedrockLootItemWrapper.java`
- `BedrockLootPoolEntryWrapper.java`
- `BedrockLootPoolTiersWrapper.java`
- `BedrockLootPoolWrapper.java`
- `BedrockLootTableEntryWrapper.java`
- `BedrockLootTableManagerWrapper.java`
- `BedrockLootTableReferenceWrapper.java`
- `BedrockLootTableWrapper.java`
- `BedrockLootingEnchantFunctionWrapper.java`
- `BedrockMatchToolConditionWrapper.java`
- `BedrockMolangVariableMapWrapper.java`
- `BedrockMusicOptionsWrapper.java`
- `BedrockNamespaceNameErrorWrapper.java`
- `BedrockNotEqualsComparisonWrapper.java`
- `BedrockPassengerOfEntityConditionWrapper.java`
- `BedrockPistonActivateAfterEventSignalWrapper.java`
- `BedrockPistonActivateAfterEventWrapper.java`
- `BedrockPlaceJigsawErrorWrapper.java`
- `BedrockPlayAnimationOptionsWrapper.java`
- `BedrockPlayerAimAssistSettingsWrapper.java`
- `BedrockPlayerAimAssistWrapper.java`
- `BedrockPlayerBreakBlockAfterEventSignalWrapper.java`
- `BedrockPlayerBreakBlockAfterEventWrapper.java`
- `BedrockPlayerBreakBlockBeforeEventSignalWrapper.java`
- `BedrockPlayerBreakBlockBeforeEventWrapper.java`
- `BedrockPlayerButtonInputAfterEventSignalWrapper.java`
- `BedrockPlayerButtonInputAfterEventWrapper.java`
- `BedrockPlayerCursorInventoryComponentWrapper.java`
- `BedrockPlayerDimensionChangeAfterEventSignalWrapper.java`
- `BedrockPlayerDimensionChangeAfterEventWrapper.java`
- `BedrockPlayerEmoteAfterEventWrapper.java`
- `BedrockPlayerGameModeChangeAfterEventSignalWrapper.java`
- `BedrockPlayerGameModeChangeAfterEventWrapper.java`
- `BedrockPlayerGameModeChangeBeforeEventSignalWrapper.java`
- `BedrockPlayerGameModeChangeBeforeEventWrapper.java`
- `BedrockPlayerHotbarSelectedSlotChangeAfterEventSignalWrapper.java`
- `BedrockPlayerHotbarSelectedSlotChangeAfterEventWrapper.java`
- `BedrockPlayerInputModeChangeAfterEventSignalWrapper.java`
- `BedrockPlayerInputModeChangeAfterEventWrapper.java`
- `BedrockPlayerInputPermissionCategoryChangeAfterEventSignalWrapper.java`
- `BedrockPlayerInputPermissionCategoryChangeAfterEventWrapper.java`
- `BedrockPlayerInputPermissionsWrapper.java`
- `BedrockPlayerInteractWithBlockAfterEventSignalWrapper.java`
- `BedrockPlayerInteractWithBlockAfterEventWrapper.java`
- `BedrockPlayerInteractWithBlockBeforeEventSignalWrapper.java`
- `BedrockPlayerInteractWithBlockBeforeEventWrapper.java`
- `BedrockPlayerInteractWithEntityAfterEventSignalWrapper.java`
- `BedrockPlayerInteractWithEntityAfterEventWrapper.java`
- `BedrockPlayerInteractWithEntityBeforeEventSignalWrapper.java`
- `BedrockPlayerInteractWithEntityBeforeEventWrapper.java`
- `BedrockPlayerInventoryItemChangeAfterEventSignalWrapper.java`
- `BedrockPlayerInventoryItemChangeAfterEventWrapper.java`
- `BedrockPlayerJoinAfterEventSignalWrapper.java`
- `BedrockPlayerJoinAfterEventWrapper.java`
- `BedrockPlayerLeaveAfterEventWrapper.java`
- `BedrockPlayerLeaveBeforeEventSignalWrapper.java`
- `BedrockPlayerLeaveBeforeEventWrapper.java`
- `BedrockPlayerPlaceBlockAfterEventSignalWrapper.java`
- `BedrockPlayerPlaceBlockAfterEventWrapper.java`
- `BedrockPlayerSoundOptionsWrapper.java`
- `BedrockPlayerSpawnAfterEventWrapper.java`
- `BedrockPlayerSwingEventOptionsWrapper.java`
- `BedrockPlayerSwingStartAfterEventSignalWrapper.java`
- `BedrockPlayerSwingStartAfterEventWrapper.java`
- `BedrockPlayerVisibilityRulesWrapper.java`
- `BedrockPlayerWaypointWrapper.java`
- `BedrockPotionDeliveryTypeWrapper.java`
- `BedrockPotionEffectTypeWrapper.java`
- `BedrockPotionsWrapper.java`
- `BedrockPressurePlatePopAfterEventSignalWrapper.java`
- `BedrockPressurePlatePopAfterEventWrapper.java`
- `BedrockPressurePlatePushAfterEventSignalWrapper.java`
- `BedrockPressurePlatePushAfterEventWrapper.java`
- `BedrockPrimitiveShapeErrorWrapper.java`
- `BedrockPrimitiveShapeWrapper.java`
- `BedrockPrimitiveShapesManagerWrapper.java`
- `BedrockProgressKeyFrameWrapper.java`
- `BedrockProjectileHitBlockAfterEventSignalWrapper.java`
- `BedrockProjectileHitBlockAfterEventWrapper.java`
- `BedrockProjectileHitEntityAfterEventSignalWrapper.java`
- `BedrockProjectileHitEntityAfterEventWrapper.java`
- `BedrockProjectileShootOptionsWrapper.java`
- `BedrockRGBAWrapper.java`
- `BedrockRGBWrapper.java`
- `BedrockRandomAuxValueFunctionWrapper.java`
- `BedrockRandomBlockStateFunctionWrapper.java`
- `BedrockRandomChanceConditionWrapper.java`
- `BedrockRandomChanceWithLootingConditionWrapper.java`
- `BedrockRandomDifficultyChanceConditionWrapper.java`
- `BedrockRandomDyeFunctionWrapper.java`
- `BedrockRandomRegionalDifficultyChanceConditionWrapper.java`
- `BedrockRangeComparisonWrapper.java`
- `BedrockRawMessageErrorWrapper.java`
- `BedrockRawMessageScoreWrapper.java`
- `BedrockRawMessageWrapper.java`
- `BedrockRawTextWrapper.java`
- `BedrockRotationKeyFrameWrapper.java`
- `BedrockScoreboardIdentityWrapper.java`
- `BedrockScoreboardObjectiveDisplayOptionsWrapper.java`
- `BedrockScoreboardScoreInfoWrapper.java`
- `BedrockScreenDisplayWrapper.java`
- `BedrockScriptEventCommandMessageAfterEventSignalWrapper.java`
- `BedrockScriptEventCommandMessageAfterEventWrapper.java`
- `BedrockScriptEventMessageFilterOptionsWrapper.java`
- `BedrockSeatWrapper.java`
- `BedrockSetArmorTrimFunctionWrapper.java`
- `BedrockSetBannerDetailsFunctionWrapper.java`
- `BedrockSetBookContentsFunctionWrapper.java`
- `BedrockSetDataFromColorIndexFunctionWrapper.java`
- `BedrockSetItemCountFunctionWrapper.java`
- `BedrockSetItemDamageFunctionWrapper.java`
- `BedrockSetItemDataFunctionWrapper.java`
- `BedrockSetItemLoreFunctionWrapper.java`
- `BedrockSetItemNameFunctionWrapper.java`
- `BedrockSetOminousBottleFunctionWrapper.java`
- `BedrockSetPotionFunctionWrapper.java`
- `BedrockSetSpawnEggFunctionWrapper.java`
- `BedrockSetStewEffectFunctionWrapper.java`
- `BedrockShutdownBeforeEventSignalWrapper.java`
- `BedrockShutdownEventWrapper.java`
- `BedrockSmeltItemFunctionWrapper.java`
- `BedrockSpawnEntityOptionsWrapper.java`
- `BedrockSpecificEnchantFunctionWrapper.java`
- `BedrockSplineAnimationWrapper.java`
- `BedrockStartupBeforeEventSignalWrapper.java`
- `BedrockStartupEventWrapper.java`
- `BedrockStructureCreateOptionsWrapper.java`
- `BedrockStructureManagerWrapper.java`
- `BedrockStructurePlaceOptionsWrapper.java`
- `BedrockStructureWrapper.java`
- `BedrockSystemAfterEventsWrapper.java`
- `BedrockSystemBeforeEventsWrapper.java`
- `BedrockSystemInfoWrapper.java`
- `BedrockSystemStartupBeforeEventWrapper.java`
- `BedrockTargetBlockHitAfterEventSignalWrapper.java`
- `BedrockTargetBlockHitAfterEventWrapper.java`
- `BedrockTeleportOptionsWrapper.java`
- `BedrockTextPrimitiveWrapper.java`
- `BedrockTickingAreaErrorWrapper.java`
- `BedrockTickingAreaManagerWrapper.java`
- `BedrockTickingAreaOptionsWrapper.java`
- `BedrockTickingAreaWrapper.java`
- `BedrockTitleDisplayOptionsWrapper.java`
- `BedrockTriggerWrapper.java`
- `BedrockTripWireTripAfterEventSignalWrapper.java`
- `BedrockTripWireTripAfterEventWrapper.java`
- `BedrockUnloadedChunksErrorWrapper.java`
- `BedrockWaypointTextureBoundsWrapper.java`
- `BedrockWaypointTextureSelectorWrapper.java`
- `BedrockWaypointWrapper.java`
- `BedrockWeatherChangeAfterEventSignalWrapper.java`
- `BedrockWeatherChangeAfterEventWrapper.java`
- `BedrockWeatherChangeBeforeEventSignalWrapper.java`
- `BedrockWeatherChangeBeforeEventWrapper.java`
- `BedrockWorldAfterEventsWrapper.java`
- `BedrockWorldLoadAfterEventWrapper.java`
- `BedrockWorldSoundOptionsWrapper.java`
