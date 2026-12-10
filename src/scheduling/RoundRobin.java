package scheduling;

import common.*;
import java.util.*;

public class RoundRobin implements Scheduler {

    private final int quantum;

    public RoundRobin(int quantum) { this.quantum = quantum; }

    public String name() { return "Round Robin (q=" + quantum + ")"; }

    public ScheduleResult schedule(List<ProcessInfo> input) {
        ScheduleResult result = new ScheduleResult(name());

        List<ProcessInfo> all = new ArrayList<>();
        for (ProcessInfo p : input) all.add(p.copy());
        all.sort(Comparator.comparingInt((ProcessInfo p) -> p.arrival).thenComparing(p -> p.pid));

        Deque<ProcessInfo> ready = new ArrayDeque<>();
        int time = 0, next = 0, done = 0;

        while (done < all.size()) {
            while (next < all.size() && all.get(next).arrival <= time) ready.add(all.get(next++));

            if (ready.isEmpty()) {                     
                int t = all.get(next).arrival;
                result.addBlock("IDLE", time, t);
                time = t;
                continue;
            }

            ProcessInfo p = ready.poll();
            int run = Math.min(quantum, p.remaining);
            int start = time;
            time += run;
            p.remaining -= run;
            result.addBlock(p.pid, start, time);

            while (next < all.size() && all.get(next).arrival <= time) ready.add(all.get(next++));

            if (p.remaining > 0) {
                ready.add(p);
            } else {
                p.completion = time;
                result.processes.add(p);
                done++;
            }
        }
        return result;
    }
}
