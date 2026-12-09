package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    enum Event {
        insertCoin, ejectCoin, turnCrank, refill
    }

    private int checked = 0;
    private int violations = 0;
    private String shortest = null;

    private void apply(GumballMachine m, Event e) {
        switch (e) {
            case insertCoin -> m.insertCoin();
            case ejectCoin -> m.ejectCoin();
            case turnCrank -> m.turnCrank();
            case refill -> m.refill(2);
        }
    }

    private void explore(int initial, int depth, List<Event> path) {
        if (path.size() == depth) {
            GumballMachine m = new GumballMachine(initial);
            for (Event e : path) apply(m, e);
            checked++;

            List<String> broken = new ArrayList<>();

            if (m.getGumballs() < 0)
                broken.add("I1");

            if ((m.getState() == GumballMachine.State.SOLD_OUT)
                    != (m.getGumballs() == 0))
                broken.add("I2");

            if (m.hasCoin() !=
                    (m.getState() == GumballMachine.State.READY))
                broken.add("I3");

            if (!broken.isEmpty()) {
                violations++;
                if (shortest == null) {
                    shortest = "initial=" + initial
                            + ", sequence=" + path
                            + ", violated=" + broken
                            + ", state=" + m.getState()
                            + ", hasCoin=" + m.hasCoin()
                            + ", gumballs=" + m.getGumballs();
                }
            }
            return;
        }

        for (Event e : Event.values()) {
            path.add(e);
            explore(initial, depth, path);
            path.remove(path.size() - 1);
        }
    }

    @Test
    void checkAllSequencesUpToDepth5() {
        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, depth, new ArrayList<>());
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + shortest);

        assertEquals(4095, checked);
        assertEquals(0, violations, shortest);
    }
}
