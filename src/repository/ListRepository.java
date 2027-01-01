package repository;

import model.TodoList;
import java.util.List;
import java.util.Optional;

/**
 * A list owns its tasks. Changes to returned lists and tasks are retained
 * by the repository. Storage failures throw RepositoryException.
 */
public interface ListRepository {
    /** Return all lists of this owner in creation order, or an empty list. */
    List<TodoList> findByOwner(int ownerId);

    /** Return the owned list, or empty for missing and other users' IDs. */
    Optional<TodoList> findList(int ownerId, int listId);

    /** Return the owner's list containing this task, or empty if none matches. */
    Optional<TodoList> findByTask(int ownerId, int taskId);

    /** Return an unused list ID. */
    int nextListId();

    /** Return a task ID unique across lists. */
    int nextTaskId();

    /** Store a new list after the service checks its name and owner. */
    void add(TodoList list);

    /** Remove the specified empty list. A missing ID has no effect. */
    void remove(int listId);
}
