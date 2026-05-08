import logic.AccountManager;
import model.ExerciseMap;
import model.ExerciseTracker;
import model.Grid;
import persistence.UserPersistence;
import ui.REPL;

public class Main {
    public static void main(String[] args) {
        Grid grid                     = new Grid(20, 20);
        ExerciseMap map               = new ExerciseMap(grid);
        AccountManager accountManager = new AccountManager();
        ExerciseTracker tracker       = new ExerciseTracker(accountManager, map);
        UserPersistence persistence   = new UserPersistence("data.json");

        persistence.load(accountManager);

        new REPL(tracker, persistence).run();
    }
}