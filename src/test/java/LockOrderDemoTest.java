import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class LockOrderDemoTest {

    @Test
    void oppositeLockOrderDeadlocksAndShowsWaitForGraph() throws InterruptedException {
        List<String> waitFor = LockOrderDemo.run(false);
        assertEquals(2, waitFor.size());
        assertTrue(waitFor.stream().anyMatch(line -> line.startsWith("worker-1 chờ") && line.endsWith("do worker-2 giữ")));
        assertTrue(waitFor.stream().anyMatch(line -> line.startsWith("worker-2 chờ") && line.endsWith("do worker-1 giữ")));
    }

    @Test
    void sameLockOrderHasNoDeadlock() throws InterruptedException {
        assertEquals(List.of(), LockOrderDemo.run(true));
    }
}
