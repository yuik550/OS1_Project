package scheduling;

import common.*;
import java.util.*;

public class PriorityP implements Scheduler {

    public String name() { return "Priority (Preemptive)"; }

    public ScheduleResult schedule(List<ProcessInfo> input) {
        ScheduleResult result = new ScheduleResult(name());

        List<ProcessInfo> all = new ArrayList<>();
        for (ProcessInfo p : input) all.add(p.copy());

        int time = 0, done = 0;
        while (done < all.size()) {
            ProcessInfo best = null;
            for (ProcessInfo p : all) {
                if (p.remaining > 0 && p.arrival <= time && (best == null || higherPriority(p, best))) {
                    best = p;
                }
            }

            if (best == null) {                        
                result.addBlock("IDLE", time, time + 1);
                time++;
                continue;
            }

            result.addBlock(best.pid, time, time + 1);  
            best.remaining--;
            time++;

            if (best.remaining == 0) {
                best.completion = time;
                result.processes.add(best);
                done++;
            }
        }
        return result;
    }

    private boolean higherPriority(ProcessInfo a, ProcessInfo b) {
        if (a.priority != b.priority) return a.priority < b.priority;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid.compareTo(b.pid) < 0;
    }
}
