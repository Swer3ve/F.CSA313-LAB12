package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

/** Мини bounded model checker: гүн 0..5 хүртэлх БҮХ event дарааллыг 3 эхлэл дээр шалгана. */
class ExplorerTest {

    static final String[] NAMES = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final List<Consumer<GumballMachine>> EVENTS = List.of(
            GumballMachine::insertCoin,
            GumballMachine::ejectCoin,
            GumballMachine::turnCrank,
            m -> m.refill(2));
    static final int MAX_DEPTH = 5;
    static final int[] INITIAL = {0, 1, 3};

    /** Зөрчигдсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1: gumballs >= 0";
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0))
            return "I2: state == SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY))
            return "I3: hasCoin == true <=> state == READY";
        return null;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        int checked = 0, nonEmpty = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int count = (int) Math.pow(EVENTS.size(), depth);
            for (int init : INITIAL) {
                for (int code = 0; code < count; code++) {           // code-ийн 4-тийн цифрүүд = дараалал
                    GumballMachine m = new GumballMachine(init);
                    List<String> seq = new ArrayList<>();
                    for (int i = 0, c = code; i < depth; i++, c /= EVENTS.size()) {
                        EVENTS.get(c % EVENTS.size()).accept(m);
                        seq.add(NAMES[c % EVENTS.size()]);
                    }
                    checked++;
                    if (depth > 0) nonEmpty++;
                    String bad = violated(m);
                    if (bad != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial=" + init + ", sequence=" + seq + ", violated=" + bad
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (depth 0.." + MAX_DEPTH + ", initial 0/1/3) ===");
        System.out.println("Checked sequences (total):          " + checked);
        System.out.println("Checked sequences (non-empty):      " + nonEmpty);
        System.out.println("Violating sequences:                " + violations);
        System.out.println("Shortest counterexample:            " + (shortest == null ? "none" : shortest));

        assertEquals(4095, checked, "not all sequences were checked");
        assertEquals(0, violations, "invariant violated: " + shortest);
    }
}