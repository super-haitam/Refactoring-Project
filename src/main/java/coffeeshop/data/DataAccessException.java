package coffeeshop.data;

import java.sql.SQLException;

//Thrown when db call fails it wraps a SQLException
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, SQLException cause) {
        super(message + ": " + cause.getMessage(), cause);
    }
}
