package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Лаб 12, Хэсэг B: FSM диаграмын шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: (1) хүссэн төлөвт хүргэх богино бэлтгэл, (2) нэг event-ийн дуудалт,
 * (3) assert: буцаах утга, очих төлөв, үлдэгдэл бохь, гаргасан бохь.
 * Тестийн нэр нь README-ийн шилжилтийн хүснэгтийн мөртэй тохирно.
 */
class GumballMachineTest {

    // ---- Туслах функцүүд: машиныг хүссэн төлөвт хүргэнэ ----

    /** IDLE төлөв: n бохьтой, зоосгүй. */
    private GumballMachine idle(int n) {
        return new GumballMachine(n);
    }

    /** READY төлөв: n бохьтой, зоос оруулсан. */
    private GumballMachine ready(int n) {
        GumballMachine m = new GumballMachine(n);
        m.insertCoin();
        return m;
    }

    /** SOLD_OUT төлөв: бохьгүй эхэлсэн. */
    private GumballMachine soldOut() {
        return new GumballMachine(0);
    }

    // ---- Эхлэлийн шилжилтүүд (2) ----

    @Test
    void new_positiveGumballs_startsIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void new_zeroGumballs_startsSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---- IDLE төлөвийн шилжилтүүд (4) ----

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_addsGumballsStaysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---- READY төлөвийн шилжилтүүд (5) ----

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
    void ready_turnCrank_manyLeft_dispensesAndGoesIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_lastGumball_dispensesAndGoesSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_addsGumballsStaysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---- SOLD_OUT төлөвийн шилжилтүүд (4) ----

    @Test
    void soldOut_insertCoin_ignored() {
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
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(3));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---- Нэмэлт: refill(n <= 0) нь юу ч өөрчлөхгүй ----

    @Test
    void refill_nonPositive_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---- Part D1: Regression test for I3 ----

    @Test
    void regression_lastGumball_clearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin(),
                "I3: SOLD_OUT must not retain a coin");
    }
}
