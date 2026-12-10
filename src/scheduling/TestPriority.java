import common.*;
import scheduling.*;
import java.util.*;

public class TestPriorityP {
    static int failures = 0;

    public static void main(String[] args) {
        Scheduler s = new PriorityP();
        check(s, "D1 (preemption)", d1(), "P1:0-1 P2:1-4 P1:4-8 P4:8-14 P3:14-22", 10.50, 5.00);
        check(s, "D2 (idle gap)", d2(), "P1:0-3 IDLE:3-6 P2:6-10 P3:10-12", 4.00, 1.00);
        check(s, "D3 (ties + preemption)", d3(), "P1:0-2 P3:2-6 P4:6-7 P1:7-9 P2:9-13", 7.75, 4.50);
        check(s, "D4 (one process)", d4(), "IDLE:0-2 P1:2-7", 5.00, 0.00);
        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
    }

    static void check(Scheduler s, String name, List<ProcessInfo> input,
                      String expectedGantt, double expTat, double expWt) {
        String before = snapshot(input);
        ScheduleResult r = s.schedule(input);
        String gantt = gantt(r);
        boolean ok = true;

        if (!gantt.equals(expectedGantt)) {
            ok = false;
            System.out.println("   Gantt expected: " + expectedGantt);
            System.out.println("   Gantt got:      " + gantt);
        }
        if (Math.abs(r.avgTurnaround() - expTat) > 0.01) {
            ok = false;
            System.out.printf("   Avg TAT expected %.2f, got %.2f%n", expTat, r.avgTurnaround());
        }
        if (Math.abs(r.avgWaiting() - expWt) > 0.01) {
            ok = false;
            System.out.printf("   Avg WT expected %.2f, got %.2f%n", expWt, r.avgWaiting());
        }
        if (!snapshot(input).equals(before)) {
            ok = false;
            System.out.println("   Input list was changed!");
        }

        System.out.println((ok ? "PASS " : "FAIL ") + s.name() + " " + name);
        if (!ok) failures++;
    }

    static String gantt(ScheduleResult r) {
        StringBuilder sb = new StringBuilder();
        for (GanttBlock b : r.gantt) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(b.pid).append(':').append(b.start).append('-').append(b.end);
        }
        return sb.toString();
    }

    static String snapshot(List<ProcessInfo> list) {
        StringBuilder sb = new StringBuilder();
        for (ProcessInfo p : list)
            sb.append(p.pid).append(p.arrival).append(p.burst).append(p.priority).append(p.remaining).append(';');
        return sb.toString();
    }

    static List<ProcessInfo> d1() {
        return List.of(new ProcessInfo("P1", 0, 5, 2), new ProcessInfo("P2", 1, 3, 1),
                       new ProcessInfo("P3", 2, 8, 4), new ProcessInfo("P4", 3, 6, 3));
    }
    static List<ProcessInfo> d2() {
        return List.of(new ProcessInfo("P1", 0, 3, 2), new ProcessInfo("P2", 6, 4, 1),
                       new ProcessInfo("P3", 7, 2, 3));
    }
    static List<ProcessInfo> d3() {
        return List.of(new ProcessInfo("P1", 0, 4, 2), new ProcessInfo("P2", 0, 4, 2),
                       new ProcessInfo("P3", 2, 4, 1), new ProcessInfo("P4", 2, 1, 1));
    }
    static List<ProcessInfo> d4() {
        return List.of(new ProcessInfo("P1", 2, 5, 1));
    }
}
