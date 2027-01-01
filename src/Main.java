import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import cli.TodoCli;
import service.AuthService;
import service.ListService;
import service.TaskService;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        AuthService auth = new AuthService();
        ListService lists = new ListService(auth);
        TaskService tasks = new TaskService(lists);
        new TodoCli(auth, lists, tasks).run();
    }
}
