import repository.*;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import cli.TodoCli;
import service.AuthService;
import service.ListService;
import service.TaskService;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        AuthService auth = new AuthService(new InMemoryUserRepository());
        ListRepository storage = new InMemoryListRepository();
        ListService lists = new ListService(auth, storage);
        TaskService tasks = new TaskService(auth, storage);
        new TodoCli(auth, lists, tasks).run();
    }
}
