
package ru.sfedu.engine;

import org.junit.Test;
import static org.junit.Assert.*;

public class EngineClientTest {
    @Test
    public void testLogBasicSystemInfoPositive() {
        EngineClient client = new EngineClient();
        assertTrue(client.logBasicSystemInfo());
    }

    @Test
    public void testClientInstanceNotNull() {
        EngineClient client = new EngineClient();
        assertNotNull(client);
    }
}
