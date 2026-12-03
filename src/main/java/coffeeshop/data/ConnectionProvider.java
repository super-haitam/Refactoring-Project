package coffeeshop.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton: the one place that knows how to open a database connection.
 * Replaces the ~30 copies of DriverManager.getConnection(...) and the
 * hard-coded credentials in the old controllers. Settings will come from
 * {@code db.properties} on the classpath (see {@code db.properties.example}).
 */
public final class ConnectionProvider {
    //  The only representative instance of the class
    private static final ConnectionProvider INSTANCE = new ConnectionProvider();
    // Initialising db.properties
    static final String SETTINGS_FILE = "/db.properties";
    private final String url;
    private final String user;
    private final String password;
    private ConnectionProvider() {
        Properties settings = loadSettings();
        this.url = settings.getProperty("db.url");
        this.user = settings.getProperty("db.user");
        this.password = settings.getProperty("db.password", "");
    }

    public static ConnectionProvider getInstance() {
        return INSTANCE;
    }
    // Checks whether db.properties are valid
    public boolean isConfigured() {
        return url != null && !url.isBlank() && user != null && !user.isBlank();
    }
    // Open connection with database throws error if it cannot be reached
    public Connection getConnection() throws SQLException {
        if (!isConfigured()) {
            throw new SQLException("Database is not configured: create " + SETTINGS_FILE + " from db.properties.example and set db.url and db.user");
        }
        return DriverManager.getConnection(url, user, password);
    }

    // Reads db.properties from the path
    private static Properties loadSettings(){
        Properties settings = new Properties();
        try(InputStream in = ConnectionProvider.class.getResourceAsStream(SETTINGS_FILE)){
            if(in != null){
                settings.load(in);
            }
        }catch(IOException e){
            throw new UncheckedIOException("Cannot read " + SETTINGS_FILE, e);
        }
        return settings;
    }
}
