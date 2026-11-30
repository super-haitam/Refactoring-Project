package coffeeshop.data;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ConnectionProviderTest {

    @Test
    void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(ConnectionProvider.getInstance(), ConnectionProvider.getInstance());
    }
}
