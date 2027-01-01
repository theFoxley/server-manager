package fr.wildya.servermanager.server;

import fr.wildya.servermanager.common.ServerIdentity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerIdentityTest {

    @Test
    void toStringTest() {
        assertEquals("lobby-1", new ServerIdentity("lobby", 1).toString());
    }

    @Test
    void fromStringTest() {
        assertEquals(new ServerIdentity("lobby", 1), ServerIdentity.fromString("lobby-1"));
    }
}
