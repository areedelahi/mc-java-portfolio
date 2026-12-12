package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockRecordPlayerComponentWrapper {

    public BedrockBlockRecordPlayerComponentWrapper() {}

    @HostAccess.Export
    public void ejectRecord() {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.ejectRecord not implemented");
    }

    @HostAccess.Export
    public Object getRecord() {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.getRecord not implemented");
    }

    @HostAccess.Export
    public boolean isPlaying() {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.isPlaying not implemented");
    }

    @HostAccess.Export
    public void pauseRecord() {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.pauseRecord not implemented");
    }

    @HostAccess.Export
    public void playRecord() {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.playRecord not implemented");
    }

    @HostAccess.Export
    public void setRecord(String recordItemType, boolean startPlaying) {
        throw new UnsupportedOperationException("BlockRecordPlayerComponent.setRecord not implemented");
    }
}
