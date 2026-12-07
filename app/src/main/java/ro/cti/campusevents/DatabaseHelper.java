package ro.cti.campusevents;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "campusevents.db";
    private static final int DB_VERSION = 1;

    // Tabela 1 — evenimente
    public static final String TABLE_EVENTS = "evenimente";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_NAME = "nume";
    public static final String COL_EVENT_PRICE = "pret";
    public static final String COL_EVENT_INDOOR = "indoor";

    // Tabela 2 — participanti
    public static final String TABLE_PARTICIPANTS = "participanti";
    public static final String COL_PART_ID = "id";
    public static final String COL_PART_EVENT_ID = "eveniment_id";
    public static final String COL_PART_NAME = "nume";
    public static final String COL_PART_SEATS = "locuri";
    public static final String COL_PART_DATE = "data";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creează tabela evenimente
        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " (" +
                COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EVENT_NAME + " TEXT NOT NULL, " +
                COL_EVENT_PRICE + " REAL, " +
                COL_EVENT_INDOOR + " INTEGER)");

        // Creează tabela participanti
        db.execSQL("CREATE TABLE " + TABLE_PARTICIPANTS + " (" +
                COL_PART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PART_EVENT_ID + " INTEGER, " +
                COL_PART_NAME + " TEXT NOT NULL, " +
                COL_PART_SEATS + " INTEGER, " +
                COL_PART_DATE + " TEXT, " +
                "FOREIGN KEY(" + COL_PART_EVENT_ID + ") REFERENCES " +
                TABLE_EVENTS + "(" + COL_EVENT_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARTICIPANTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }
}