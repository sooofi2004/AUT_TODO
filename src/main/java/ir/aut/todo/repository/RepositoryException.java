package ir.aut.todo.repository;

/** A storage failure, never a signal for a missing search result. */
public final class RepositoryException extends RuntimeException {
    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
