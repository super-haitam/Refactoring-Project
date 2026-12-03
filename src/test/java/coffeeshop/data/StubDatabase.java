package coffeeshop.data;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.mockito.ArgumentCaptor;

/**
 * A fake database for repository tests, made of Mockito stubs: no MySQL is needed.
 *
 * The stubbed ConnectionProvider hands out a stubbed Connection, which prepares a stubbed
 * PreparedStatement, which returns a stubbed ResultSet. A test says what the "database"
 * answers (returnsRows, returnsNumber, changesRows), runs a repository method, then checks
 * the SQL that was sent (sql()) and the values bound to its ? marks (param(i)).
 */
final class StubDatabase {

    final ConnectionProvider provider = mock(ConnectionProvider.class);
    final Connection connection = mock(Connection.class);
    final PreparedStatement statement = mock(PreparedStatement.class);
    final ResultSet resultSet = mock(ResultSet.class);

    StubDatabase() throws SQLException {
        when(provider.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        returnsRows(); // no rows unless a test says otherwise
    }

    /** One row, written as column/value pairs: row("productID", "P1", "productPrice", 250). */
    static Map<String, Object> row(Object... columnsAndValues) {
        Map<String, Object> row = new HashMap<>();
        for (int i = 0; i < columnsAndValues.length; i += 2) {
            row.put(((String) columnsAndValues[i]).toLowerCase(Locale.ROOT), columnsAndValues[i + 1]);
        }
        return row;
    }

    /** The next SELECT returns these rows, in this order. */
    @SafeVarargs
    final void returnsRows(Map<String, Object>... rows) throws SQLException {
        // doAnswer(...).when(...) is used instead of when(...) so that setting a new answer
        // never runs the previous one.
        int[] current = {-1};
        doAnswer(call -> ++current[0] < rows.length).when(resultSet).next();
        doAnswer(call -> value(rows, current[0], call.getArgument(0))).when(resultSet).getString(anyString());
        doAnswer(call -> value(rows, current[0], call.getArgument(0))).when(resultSet).getBytes(anyString());
        doAnswer(call -> {
            Object v = value(rows, current[0], call.getArgument(0));
            return v == null ? 0 : ((Number) v).intValue(); // JDBC gives 0 for SQL NULL
        }).when(resultSet).getInt(anyString());
    }

    /** The next SELECT COUNT/SUM returns one row holding this number. */
    void returnsNumber(int number) throws SQLException {
        doReturn(true, false).when(resultSet).next();
        doReturn(number).when(resultSet).getInt(anyInt());
    }

    /** The next INSERT/UPDATE/DELETE reports that this many rows changed. */
    void changesRows(int count) throws SQLException {
        doReturn(count).when(statement).executeUpdate();
    }

    /** Every call to the database fails, as if MySQL were down. */
    void isDown() throws SQLException {
        doThrow(new SQLException("Communications link failure")).when(provider).getConnection();
    }

    /** The SQL text that the repository prepared. */
    String sql() throws SQLException {
        var sql = ArgumentCaptor.forClass(String.class);
        verify(connection).prepareStatement(sql.capture());
        return sql.getValue();
    }

    /** The value bound to the index-th ? (counted from 1, as in JDBC). */
    Object param(int index) throws SQLException {
        var value = ArgumentCaptor.forClass(Object.class);
        verify(statement).setObject(eq(index), value.capture());
        return value.getValue();
    }

    /** Checks that the connection and statement were closed (try-with-resources in JdbcRepository). */
    void verifyClosed() throws SQLException {
        verify(statement).close();
        verify(connection).close();
    }

    private static Object value(Map<String, Object>[] rows, int index, String column) {
        return rows[index].get(column.toLowerCase(Locale.ROOT));
    }
}