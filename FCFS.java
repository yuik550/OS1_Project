package scheduling;

import common.*;
import java.util.*;

public class FCFS implements Scheduler {

    public String name() { return "FCFS"; }

    public ScheduleResult schedule(List<ProcessInfo> input) {
        ScheduleResult result = new ScheduleResult(name());

        List<ProcessInfo> queue = new ArrayList<>();
        for (ProcessInfo p : input) queue.add(p.copy());
        queue.sort(Comparator.comparingInt((ProcessInfo p) -> p.arrival)
                             .thenComparing(p -> p.pid));

        int time = 0;
        for (ProcessInfo p : queue) {
            if (time < p.arrival) {               
                result.addBlock("IDLE", time, p.arrival);
                time = p.arrival;
            }
            result.addBlock(p.pid, time, time + p.burst);
            time += p.burst;
            p.completion = time;
            result.processes.add(p);
        }
        return result;
    }
}
