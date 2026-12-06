package app.threedollars.manager.sign.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class SingleFlightGateTest {

    @Test
    fun `TH1476_TC1_요청중에_다시_진입하면_거절한다`() {
        val gate = SingleFlightGate()
        gate.tryEnter()

        val secondEnter = gate.tryEnter()

        assertFalse(secondEnter)
        assertTrue(gate.isRunning.value)
    }

    @Test
    fun `TH1476_TC2_요청이_끝나면_다시_진입할_수_있다`() {
        val gate = SingleFlightGate()
        gate.tryEnter()

        gate.exit()
        val reEnter = gate.tryEnter()

        assertTrue(reEnter)
    }

    @Test
    fun `TH1476_TC3_동시에_여러번_진입해도_한번만_통과한다`() {
        val gate = SingleFlightGate()
        val passed = AtomicInteger(0)
        val threads = List(16) { Thread { if (gate.tryEnter()) passed.incrementAndGet() } }

        threads.forEach { it.start() }
        threads.forEach { it.join() }

        assertEquals(1, passed.get())
    }
}
