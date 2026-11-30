package coffeeshop.data;

/**
 * Template Method: fixes the steps of every query (open connection, prepare, bind, execute, map rows, close) and leaves binding and row mapping to subclasses.
 */
public abstract class JdbcRepository<T> {
    // TODO: implemented in a later refactoring step.
}
