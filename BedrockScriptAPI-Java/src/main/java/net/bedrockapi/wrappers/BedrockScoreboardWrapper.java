package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScoreboardWrapper {

    public final net.minecraft.world.scores.Scoreboard scoreboard;

    public BedrockScoreboardWrapper(net.minecraft.world.scores.Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @HostAccess.Export
    public Object addObjective(String objectiveId, String displayName) {
        net.minecraft.world.scores.Objective obj = this.scoreboard.getObjective(objectiveId);
        if (obj == null) {
            obj = this.scoreboard.addObjective(
                objectiveId,
                net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY,
                net.minecraft.network.chat.Component.literal(displayName),
                net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER,
                false,
                null
            );
        }
        return new BedrockScoreboardObjectiveWrapper(obj);
    }

    @HostAccess.Export
    public Object clearObjectiveAtDisplaySlot(Object displaySlotId) {
        throw new UnsupportedOperationException("Scoreboard.clearObjectiveAtDisplaySlot not implemented");
    }

    @HostAccess.Export
    public Object getObjective(String objectiveId) {
        net.minecraft.world.scores.Objective obj = this.scoreboard.getObjective(objectiveId);
        if (obj == null) {
            System.err.println("[BedrockJS] Warning: Objective not found: " + objectiveId);
            return null;
        }
        return new BedrockScoreboardObjectiveWrapper(obj);
    }

    @HostAccess.Export
    public Object getObjectiveAtDisplaySlot(Object displaySlotId) {
        throw new UnsupportedOperationException("Scoreboard.getObjectiveAtDisplaySlot not implemented");
    }

    @HostAccess.Export
    public Object getObjectives() {
        return this.scoreboard.getObjectives().stream().map(o -> new BedrockScoreboardObjectiveWrapper(o)).toList();
    }

    @HostAccess.Export
    public Object getParticipants() {
        throw new UnsupportedOperationException("Scoreboard.getParticipants not implemented");
    }

    @HostAccess.Export
    public boolean removeObjective(String objectiveId) {
        net.minecraft.world.scores.Objective obj = this.scoreboard.getObjective(objectiveId);
        if (obj != null) { 
            this.scoreboard.removeObjective(obj); 
            return true; 
        } else {
            System.err.println("[BedrockJS] Warning: Failed to remove objective, not found: " + objectiveId);
        }
        return false;
    }

    @HostAccess.Export
    public Object displaySlotId() {
        throw new UnsupportedOperationException("Scoreboard.displaySlotId not implemented");
    }

    @HostAccess.Export
    public Object objectiveDisplaySetting() {
        throw new UnsupportedOperationException("Scoreboard.objectiveDisplaySetting not implemented");
    }
}
