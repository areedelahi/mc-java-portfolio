package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSystemWrapper {

    public final java.lang.Object dummy;
    
    @HostAccess.Export
    public final BedrockSystemAfterEventsWrapper afterEvents = new BedrockSystemAfterEventsWrapper();
    
    @HostAccess.Export
    public final BedrockSystemBeforeEventsWrapper beforeEvents = new BedrockSystemBeforeEventsWrapper();
    
    private final java.util.Map<Double, ScheduledTask> tasks = new java.util.concurrent.ConcurrentHashMap<>();
    private double nextTaskId = 1;
    private double currentTick = 0;

    public BedrockSystemWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    private static class ScheduledTask {
        org.graalvm.polyglot.Value callback;
        double interval;
        double nextExecutionTick;
        boolean repeat;
    }

    public void tick() {
        this.currentTick++;
        for (java.util.Map.Entry<Double, ScheduledTask> entry : tasks.entrySet()) {
            ScheduledTask task = entry.getValue();
            if (this.currentTick >= task.nextExecutionTick) {
                try {
                    task.callback.execute();
                } catch (Exception e) {
                    System.err.println("[BedrockJS] Error executing scheduled task: " + e.getMessage());
                    e.printStackTrace();
                }
                if (task.repeat) {
                    task.nextExecutionTick = this.currentTick + task.interval;
                } else {
                    tasks.remove(entry.getKey());
                }
            }
        }
    }



    @HostAccess.Export
    public double currentTick() {
        return this.currentTick;
    }

    @HostAccess.Export
    public boolean isEditorWorld() {
        throw new UnsupportedOperationException("System.isEditorWorld not implemented");
    }

    @HostAccess.Export
    public Object serverSystemInfo() {
        throw new UnsupportedOperationException("System.serverSystemInfo not implemented");
    }

    @HostAccess.Export
    public void clearJob(double jobId) {
        throw new UnsupportedOperationException("System.clearJob not implemented");
    }

    @HostAccess.Export
    public void clearRun(double runId) {
        if (tasks.remove(runId) == null) {
            System.err.println("[BedrockJS] Warning: Attempted to clear non-existent run ID: " + runId);
        }
    }

    @HostAccess.Export
    public double run(org.graalvm.polyglot.Value callback) {
        return runTimeout(callback, 0);
    }

    @HostAccess.Export
    public double runInterval(org.graalvm.polyglot.Value callback, double tickInterval) {
        if (!callback.canExecute()) {
            System.err.println("[BedrockJS] Error: runInterval callback is not executable");
            return -1;
        }
        ScheduledTask task = new ScheduledTask();
        task.callback = callback;
        task.interval = Math.max(1, tickInterval);
        task.nextExecutionTick = this.currentTick + task.interval;
        task.repeat = true;
        
        double id = this.nextTaskId++;
        tasks.put(id, task);
        return id;
    }

    @HostAccess.Export
    public double runJob(Object generator) {
        throw new UnsupportedOperationException("System.runJob not implemented");
    }

    @HostAccess.Export
    public double runTimeout(org.graalvm.polyglot.Value callback, double tickDelay) {
        if (!callback.canExecute()) {
            System.err.println("[BedrockJS] Error: runTimeout callback is not executable. Type: " + callback.getClass());
            return -1;
        }
        ScheduledTask task = new ScheduledTask();
        task.callback = callback;
        task.interval = tickDelay;
        task.nextExecutionTick = this.currentTick + tickDelay;
        task.repeat = false;
        
        double id = this.nextTaskId++;
        tasks.put(id, task);
        return id;
    }

    @HostAccess.Export
    public void sendScriptEvent(String id, String message) {
        throw new UnsupportedOperationException("System.sendScriptEvent not implemented");
    }

    @HostAccess.Export
    public Object waitTicks(double ticks) {
        throw new UnsupportedOperationException("System.waitTicks not implemented");
    }
}
