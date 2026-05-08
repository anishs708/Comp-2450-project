package model;

import com.google.common.base.Preconditions;
import logic.AccountManager;

public class ExerciseTracker {
    private final AccountManager accountManager;
    private final ExerciseMap map;

    public ExerciseTracker(AccountManager accountManager,ExerciseMap map) {
        this.accountManager = accountManager;
        this.map  = map;
        checkInvariant();
    }

    private void checkInvariant() {
        Preconditions.checkNotNull(accountManager, "accountManager must not be null");
        Preconditions.checkNotNull(map,"map must not be null");
    }

    public AccountManager getAccountManager() {
        return accountManager;
    }
    public ExerciseMap getMap(){
        return map;
    }
}