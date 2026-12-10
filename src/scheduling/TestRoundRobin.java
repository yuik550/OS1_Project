import common.*;
import scheduling.*;
import java.util.*;

public class TestRoundRobin {
    static int failures = 0;

    public static void main(String[] args) {
        check(new RoundRobin(2), "D1", d1(),
              "P1:0-2 P2:2-4 P3:4-6 P1:6-8 P4:8-10 P2:10-11 P3:11-13 P1:13-14 P4:14-16 P3:16-18 P4:18-20 P3:20-22",
              15.25, 9.75);
        check(new RoundRobin(4), "D1", d1(),
              "P1:0-4 P2:4-7 P3:7-11 P4:11-15 P1:15-16 P3:16-20 P4:20-22",
              14.75, 9.25);
        check(new RoundRobin(2), "D2 (idle gap)", d2(),
              "P1:0-3 IDLE:3-6 P2:6-8 P3:8-10 P2:10-12", 4.00, 1.00);
        check(new RoundRobin(3), "D3 (ties)", d3(),
              "P1:0-3 P2:3-6 P3:6-9 P4:9-10 P1:10-11 P2:11-12 P3:12-13", 10.50, 7.25);
        check(new RoundRobin(2), "D4 (one process)", d4(),
              "IDLE:0-2 P1:2-7", 5.00, 0.00);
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
