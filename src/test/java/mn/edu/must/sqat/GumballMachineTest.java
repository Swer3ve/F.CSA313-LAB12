package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Шилжилт бүрд нэг тест: бэлтгэл -> event -> assert (төлөв, буцаах утга, үлдэгдэл, dispensed). */
class GumballMachineTest {

    /** READY төлөвт хүргэх бэлтгэл. */
    private static GumballMachine ready(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertTrue(m.insertCoin());
        return m;
    }

    /** SOLD_OUT төлөвт хүргэх бэлтгэл. */
    private static GumballMachine soldOut() {
        return new GumballMachine(0);
    }

    // --- Эхлэлийн шилжилтүүд ---

    @Test
    void init_positive_goesIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zero_goesSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- IDLE ---

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // --- READY ---

    @Test
    void ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_ejectCoin_goesIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_turnCrank_moreThanOne_goesIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_lastOne_goesSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // --- SOLD_OUT ---

    @Test
    void soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // --- refill(n <= 0): дурын төлөвт өөрчлөлтгүй ---

    @Test
    void any_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }
        // --- Регресс: ExplorerTest-ийн сөрөг жишээ (initial=1, [insertCoin, turnCrank]) ---

    @Test
    void regression_lastGumball_coinNotKeptInSoldOut() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin(), "I3: hasCoin must be false when state is SOLD_OUT");
    }
}