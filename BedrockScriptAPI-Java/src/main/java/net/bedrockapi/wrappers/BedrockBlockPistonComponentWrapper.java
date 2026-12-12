package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockPistonComponentWrapper {

    public BedrockBlockPistonComponentWrapper() {}

    @HostAccess.Export
    public boolean isMoving() {
        throw new UnsupportedOperationException("BlockPistonComponent.isMoving not implemented");
    }

    @HostAccess.Export
    public Object state() {
        throw new UnsupportedOperationException("BlockPistonComponent.state not implemented");
    }

    @HostAccess.Export
    public Object getAttachedBlocks() {
        throw new UnsupportedOperationException("BlockPistonComponent.getAttachedBlocks not implemented");
    }

    @HostAccess.Export
    public Object getAttachedBlocksLocations() {
        throw new UnsupportedOperationException("BlockPistonComponent.getAttachedBlocksLocations not implemented");
    }
}
