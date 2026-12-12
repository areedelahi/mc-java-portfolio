package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockMatchToolConditionWrapper {

    public BedrockMatchToolConditionWrapper() {}

    @HostAccess.Export
    public Object count() {
        throw new UnsupportedOperationException("MatchToolCondition.count not implemented");
    }

    @HostAccess.Export
    public Object durability() {
        throw new UnsupportedOperationException("MatchToolCondition.durability not implemented");
    }

    @HostAccess.Export
    public Object enchantments() {
        throw new UnsupportedOperationException("MatchToolCondition.enchantments not implemented");
    }

    @HostAccess.Export
    public String itemName() {
        throw new UnsupportedOperationException("MatchToolCondition.itemName not implemented");
    }

    @HostAccess.Export
    public Object itemTagsAll() {
        throw new UnsupportedOperationException("MatchToolCondition.itemTagsAll not implemented");
    }

    @HostAccess.Export
    public Object itemTagsAny() {
        throw new UnsupportedOperationException("MatchToolCondition.itemTagsAny not implemented");
    }

    @HostAccess.Export
    public Object itemTagsNone() {
        throw new UnsupportedOperationException("MatchToolCondition.itemTagsNone not implemented");
    }
}
