package scheduling;

import common.*;
import java.util.*;

public class PriorityNP implements Scheduler {

    public String name() { return "Priority (Non-Preemptive)"; }

    public ScheduleResult schedule(List<ProcessInfo> input) {
        ScheduleResult result = new ScheduleResult(name());

        List<ProcessInfo> waiting = new ArrayList<>();
        for (ProcessInfo p : input) waiting.add(p.copy());

        int time = 0;
        while (!waiting.isEmpty()) {
            ProcessInfo next = null;
            for (ProcessInfo p : waiting) {
                if (p.arrival <= time && (next == null || higherPriority(p, next))) {
                    next = p;
                }
            }

            if (next == null) {                   
                int earliest = Integer.MAX_VALUE;
                for (ProcessInfo p : waiting) earliest = Math.min(earliest, p.arrival);
                result.addBlock("IDLE", time, earliest);
                time = earliest;
                continue;
            }

            waiting.remove(next);
            result.addBlock(next.pid, time, time + next.burst);
            time += next.burst;
            next.completion = time;
            result.processes.add(next);
        }
        return result;
    }

    private boolean higherPriority(ProcessInfo a, ProcessInfo b) {
        if (a.priority != b.priority) return a.priority < b.priority;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid.compareTo(b.pid) < 0;
    }
}
