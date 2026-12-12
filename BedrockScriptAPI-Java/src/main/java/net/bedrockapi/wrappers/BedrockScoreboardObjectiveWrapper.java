package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScoreboardObjectiveWrapper {

    public final net.minecraft.world.scores.Objective objective;

    public BedrockScoreboardObjectiveWrapper(net.minecraft.world.scores.Objective objective) {
        this.objective = objective;
    }

    @HostAccess.Export
    public String displayName() {
        return this.objective.getDisplayName().getString();
    }

    @HostAccess.Export
    public String id() {
        return this.objective.getName();
    }

    @HostAccess.Export
    public boolean isValid() {
        return this.objective.getScoreboard().getObjective(this.objective.getName()) != null;
    }

    @HostAccess.Export
    public double addScore(Object participant, double scoreToAdd) {
        net.minecraft.world.scores.ScoreHolder holder = getScoreHolder(participant);
        if (holder != null) {
            net.minecraft.world.scores.ScoreAccess access = this.objective.getScoreboard().getOrCreatePlayerScore(holder, this.objective);
            access.add((int)scoreToAdd);
            return access.get();
        }
        return 0;
    }

    @HostAccess.Export
    public Object getParticipants() {
        return this.objective.getScoreboard().getTrackedPlayers().stream()
            .map(net.minecraft.world.scores.ScoreHolder::getScoreboardName)
            .toList();
    }

    @HostAccess.Export
    public Object getScore(Object participant) {
        net.minecraft.world.scores.ScoreHolder holder = getScoreHolder(participant);
        if (holder != null) {
            net.minecraft.world.scores.ReadOnlyScoreInfo info = this.objective.getScoreboard().getPlayerScoreInfo(holder, this.objective);
            if (info != null) {
                return info.value();
            }
        }
        return null;
    }

    @HostAccess.Export
    public Object getScores() {
        java.util.List<Object> scores = new java.util.ArrayList<>();
        for (net.minecraft.world.scores.ScoreHolder holder : this.objective.getScoreboard().getTrackedPlayers()) {
            net.minecraft.world.scores.ReadOnlyScoreInfo info = this.objective.getScoreboard().getPlayerScoreInfo(holder, this.objective);
            if (info != null) {
                scores.add(new Object() {
                    @HostAccess.Export public String participant = holder.getScoreboardName();
                    @HostAccess.Export public int score = info.value();
                });
            }
        }
        return scores;
    }

    @HostAccess.Export
    public boolean hasParticipant(Object participant) {
        net.minecraft.world.scores.ScoreHolder holder = getScoreHolder(participant);
        return holder != null && this.objective.getScoreboard().getPlayerScoreInfo(holder, this.objective) != null;
    }

    @HostAccess.Export
    public boolean removeParticipant(Object participant) {
        net.minecraft.world.scores.ScoreHolder holder = getScoreHolder(participant);
        if (holder != null) {
            this.objective.getScoreboard().resetSinglePlayerScore(holder, this.objective);
            return true;
        }
        return false;
    }

    @HostAccess.Export
    public void setScore(Object participant, double score) {
        net.minecraft.world.scores.ScoreHolder holder = getScoreHolder(participant);
        if (holder != null) {
            net.minecraft.world.scores.ScoreAccess access = this.objective.getScoreboard().getOrCreatePlayerScore(holder, this.objective);
            access.set((int)score);
        }
    }

    private net.minecraft.world.scores.ScoreHolder getScoreHolder(Object participant) {
        if (participant instanceof String s) {
            return net.minecraft.world.scores.ScoreHolder.forNameOnly(s);
        } else if (participant instanceof BedrockEntityWrapper e) {
            return e.minecraftEntity;
        } else if (participant instanceof BedrockPlayerWrapper p) {
            return p.minecraftPlayer;
        }
        return null;
    }
}
