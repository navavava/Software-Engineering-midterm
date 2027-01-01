# To-do list

A Java console app for personal lists and tasks. Data stays in memory until the program exits.

## Run

Use JDK 17 or newer and a UTF-8 terminal. From the repository root, run

```sh
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

On Windows, run `chcp 65001` first if Persian messages display incorrectly.

Register with option 1, log in with 2, then create a list with 4. Use the list ID to add a task with 7. Press 0 to exit.

Use Gregorian dates in `YYYY-MM-DD` format. When editing, press Enter to keep a value or enter `-` to clear a deadline.

## Structure

- `src/Main.java` connects the application.
- `src/cli` reads commands and displays results.
- `src/model` contains users, lists, tasks and their values.
- `src/service` checks permissions and performs the user actions.
- `src/repository` defines the storage contracts and in-memory implementations.
- `docs/domain` and `docs/uml` contain the original diagrams.
- [Project report](report.pdf) includes the design and behavior comparison.
