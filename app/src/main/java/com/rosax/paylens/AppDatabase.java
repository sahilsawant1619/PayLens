package com.rosax.paylens; // ****** REPLACE THIS WITH YOUR ACTUAL PACKAGE NAME ******

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
// You might not need Migration or SupportSQLiteDatabase imports if only using destructive migration
// import androidx.room.migration.Migration;
// import androidx.sqlite.db.SupportSQLiteDatabase;

// Import your Entities and DAOs here
// Example:
import com.rosax.paylens.Transaction;
import com.rosax.paylens.TransactionDao;

@Database(
        entities = {Transaction.class /*, Add other entities here if you have them */},
        version = 2,  // <--- STEP 1: INCREMENT THE VERSION NUMBER (e.g., from 1 to 2, or 2 to 3, etc.)
        exportSchema = false // Set to true if you want to export schema for testing migrations later
)
public abstract class AppDatabase extends RoomDatabase {

    // Define your abstract DAOs here
    public abstract TransactionDao transactionDao();
    // public abstract OtherDao otherDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // Get application context to avoid memory leaks from Activity context
                    Context appContext = context.getApplicationContext();

                    INSTANCE = Room.databaseBuilder(appContext,
                                    AppDatabase.class, "paylens_database") // Replace "paylens_database" with your desired DB name
                            // STEP 2: ADD THIS LINE FOR DESTRUCTIVE MIGRATION
                            .fallbackToDestructiveMigration()
                            // You can add other options here if needed, like .allowMainThreadQueries() (NOT recommended for production)
                            // or .addCallback(...)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // If you had any Migration objects defined here (like MIGRATION_1_2),
    // you can comment them out or remove them if you are ONLY using fallbackToDestructiveMigration
    // for this version increment.
    /*
    static final Migration MIGRATION_X_Y = new Migration(startVersion, endVersion) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Migration SQL statements would go here
        }
    };
    */
}