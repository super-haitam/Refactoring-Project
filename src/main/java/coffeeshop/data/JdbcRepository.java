package coffeeshop.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Template Method: fixes the steps of every query (open connection, prepare, bind, execute, map rows, close) and leaves binding and row mapping to subclasses.
 */
public abstract class JdbcRepository<T> {
    // Dependency injection db connection
    private final ConnectionProvider db;
    protected JdbcRepository(ConnectionProvider db){
        this.db=db;
    }
    //A template method for SELECT queries returning multiple rows
    protected final List<T> query(String sql, Object... params) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Query failed [" + sql + "]", e);
        }
    }
    //A template method for SELECT queries returning a number COUNT,SUM
    protected final int queryInt(String sql, Object... params) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Query failed [" + sql + "]", e);
        }
    }
    //A template method for queries returning at most one row
    protected final Optional<T> queryOne(String sql, Object... params) {
        return query(sql, params).stream().findFirst();
    }
    //A template method for INSERT,UPDATE,DELETE
    protected final int update(String sql, Object... params) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Update failed [" + sql + "]", e);
        }
    }
    protected abstract T mapRow(ResultSet rs) throws SQLException;
    //Binds ? in prepared statements to params
    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}

