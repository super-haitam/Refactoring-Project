package coffeeshop.data;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.lang.reflect.Modifier;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class ConnectionProviderTest {

    @Test
    void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(ConnectionProvider.getInstance(), ConnectionProvider.getInstance());
    }

    @Test
    void constructorIsPrivate() throws NoSuchMethodException {
        int modifiers = ConnectionProvider.class.getDeclaredConstructor().getModifiers();
        assertTrue(Modifier.isPrivate(modifiers));
    }

    @Test
    void getConnectionExplainsAMissingConfiguration() {
        assumeFalse(ConnectionProvider.getInstance().isConfigured(), "db.properties is present");
        assertThrows(SQLException.class, () -> ConnectionProvider.getInstance().getConnection());
    }
}