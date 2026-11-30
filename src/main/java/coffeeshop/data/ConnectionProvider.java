package coffeeshop.data;

/**
 * Singleton: the one place that knows how to open a database connection.
 * Replaces the ~30 copies of DriverManager.getConnection(...) and the
 * hard-coded credentials in the old controllers. Settings will come from
 * {@code db.properties} on the classpath (see {@code db.properties.example}).
 */
public final class ConnectionProvider {

    private static final ConnectionProvider INSTANCE = new ConnectionProvider();

    private ConnectionProvider() {
    }

    public static ConnectionProvider getInstance() {
        return INSTANCE;
    }

    // TODO: getConnection() reading db.properties, implemented in the data layer step.
}
