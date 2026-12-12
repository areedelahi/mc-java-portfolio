package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootTableManagerWrapper {

    public BedrockLootTableManagerWrapper() {}

    @HostAccess.Export
    public Object generateLootFromBlock(Object block, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromBlock not implemented");
    }

    @HostAccess.Export
    public Object generateLootFromBlockPermutation(Object blockPermutation, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromBlockPermutation not implemented");
    }

    @HostAccess.Export
    public Object generateLootFromBlockType(Object scriptBlockType, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromBlockType not implemented");
    }

    @HostAccess.Export
    public Object generateLootFromEntity(Object entity, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromEntity not implemented");
    }

    @HostAccess.Export
    public Object generateLootFromEntityType(Object entityType, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromEntityType not implemented");
    }

    @HostAccess.Export
    public Object generateLootFromTable(Object lootTable, Object tool) {
        throw new UnsupportedOperationException("LootTableManager.generateLootFromTable not implemented");
    }

    @HostAccess.Export
    public Object getLootTable(String path) {
        throw new UnsupportedOperationException("LootTableManager.getLootTable not implemented");
    }
}
