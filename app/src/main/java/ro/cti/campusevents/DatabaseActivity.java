package ro.cti.campusevents;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DatabaseActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etDbEventName, etDbEventPrice, etDbEventIndoor;
    private EditText etDbPartName, etDbPartSeats, etDbPartDate, etDbPartEventId;
    private TextView tvDbContent;
    private EditText etDbUpdateEventId, etDbUpdateEventPrice;
    private EditText etDbUpdatePartId, etDbUpdatePartSeats;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        dbHelper = new DatabaseHelper(this);

        etDbEventName = findViewById(R.id.etDbEventName);
        etDbEventPrice = findViewById(R.id.etDbEventPrice);
        etDbEventIndoor = findViewById(R.id.etDbEventIndoor);
        etDbPartName = findViewById(R.id.etDbPartName);
        etDbPartSeats = findViewById(R.id.etDbPartSeats);
        etDbPartDate = findViewById(R.id.etDbPartDate);
        etDbPartEventId = findViewById(R.id.etDbPartEventId);
        tvDbContent = findViewById(R.id.tvDbContent);

        etDbUpdateEventId = findViewById(R.id.etDbUpdateEventId);
        etDbUpdateEventPrice = findViewById(R.id.etDbUpdateEventPrice);
        etDbUpdatePartId = findViewById(R.id.etDbUpdatePartId);
        etDbUpdatePartSeats = findViewById(R.id.etDbUpdatePartSeats);

        findViewById(R.id.btnDbUpdateEvent).setOnClickListener(v -> updateEvent());
        findViewById(R.id.btnDbUpdateParticipant).setOnClickListener(v -> updateParticipant());

        findViewById(R.id.btnDbAddEvent).setOnClickListener(v -> addEvent());
        findViewById(R.id.btnDbAddParticipant).setOnClickListener(v -> addParticipant());
        findViewById(R.id.btnDbRead).setOnClickListener(v -> readAll());
        findViewById(R.id.btnDbDeleteAll).setOnClickListener(v -> deleteAll());
        findViewById(R.id.btnDbBack).setOnClickListener(v -> finish());
    }

    private void addEvent() {
        String name = etDbEventName.getText().toString().trim();
        String price = etDbEventPrice.getText().toString().trim();
        String indoor = etDbEventIndoor.getText().toString().trim();

        if (name.isEmpty() || price.isEmpty() || indoor.isEmpty()) {
            etDbEventName.setError("Completează toate câmpurile");
            return;
        }
        if (!isDecimal(price, etDbEventPrice)) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EVENT_NAME, name);
        values.put(DatabaseHelper.COL_EVENT_PRICE, Double.parseDouble(price));
        values.put(DatabaseHelper.COL_EVENT_INDOOR, indoor.equalsIgnoreCase("da") ? 1 : 0);
        long id = db.insert(DatabaseHelper.TABLE_EVENTS, null, values);
        db.close();

        android.widget.Toast.makeText(this, "Eveniment adăugat! ID: " + id, android.widget.Toast.LENGTH_SHORT).show();
        readAll();
    }

    private void addParticipant() {
        String eventId = etDbPartEventId.getText().toString().trim();
        String name = etDbPartName.getText().toString().trim();
        String seats = etDbPartSeats.getText().toString().trim();
        String date = etDbPartDate.getText().toString().trim();

        if (eventId.isEmpty() || name.isEmpty() || seats.isEmpty() || date.isEmpty()) {
            etDbPartName.setError("Completează toate câmpurile");
            return;
        }
        if (!isWholeNumber(eventId, etDbPartEventId) || !isWholeNumber(seats, etDbPartSeats)) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PART_EVENT_ID, Integer.parseInt(eventId));
        values.put(DatabaseHelper.COL_PART_NAME, name);
        values.put(DatabaseHelper.COL_PART_SEATS, Integer.parseInt(seats));
        values.put(DatabaseHelper.COL_PART_DATE, date);
        long id = db.insert(DatabaseHelper.TABLE_PARTICIPANTS, null, values);
        db.close();

        android.widget.Toast.makeText(this, "Participant adăugat! ID: " + id, android.widget.Toast.LENGTH_SHORT).show();
        readAll();
    }

    private void readAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder sb = new StringBuilder();

        // Citește evenimente
        sb.append("=== EVENIMENTE ===\n");
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_EVENTS, null);
        while (cursor.moveToNext()) {
            sb.append("ID: ").append(cursor.getInt(0)).append("\n");
            sb.append("Nume: ").append(cursor.getString(1)).append("\n");
            sb.append("Preț: ").append(cursor.getDouble(2)).append(" lei\n");
            sb.append("Indoor: ").append(cursor.getInt(3) == 1 ? "Da" : "Nu").append("\n\n");
        }
        cursor.close();

        // Citește participanți
        sb.append("=== PARTICIPANȚI ===\n");
        cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_PARTICIPANTS, null);
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            int eventId = cursor.getInt(1);
            String name = cursor.getString(2);
            int seats = cursor.getInt(3);
            String date = cursor.getString(4);
            sb.append("ID: ").append(id).append("\n")
                    .append("Eveniment ID: ").append(eventId).append("\n")
                    .append("Nume: ").append(name).append("\n")
                    .append("Locuri: ").append(seats).append("\n")
                    .append("Data: ").append(date).append("\n\n");
        }
        cursor.close();
        db.close();

        tvDbContent.setText(sb.length() == 0 ? "(gol)" : sb.toString().trim());
    }

    private void deleteAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_PARTICIPANTS, null, null);
        db.delete(DatabaseHelper.TABLE_EVENTS, null, null);
        db.close();
        android.widget.Toast.makeText(this, "Șters tot!", android.widget.Toast.LENGTH_SHORT).show();
        readAll();
    }

    private void updateEvent() {
        String id = etDbUpdateEventId.getText().toString().trim();
        String price = etDbUpdateEventPrice.getText().toString().trim();

        if (id.isEmpty() || price.isEmpty()) {
            etDbUpdateEventId.setError("Completează ID și prețul nou");
            return;
        }
        if (!isDecimal(price, etDbUpdateEventPrice)) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EVENT_PRICE, Double.parseDouble(price));
        int rows = db.update(DatabaseHelper.TABLE_EVENTS, values,
                DatabaseHelper.COL_EVENT_ID + "=?", new String[]{id});
        db.close();

        String msg = rows > 0 ? "Eveniment actualizat!" : "ID negăsit!";
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
        readAll();
    }

    private void updateParticipant() {
        String id = etDbUpdatePartId.getText().toString().trim();
        String seats = etDbUpdatePartSeats.getText().toString().trim();

        if (id.isEmpty() || seats.isEmpty()) {
            etDbUpdatePartId.setError("Completează ID și locurile noi");
            return;
        }
        if (!isWholeNumber(seats, etDbUpdatePartSeats)) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PART_SEATS, Integer.parseInt(seats));
        int rows = db.update(DatabaseHelper.TABLE_PARTICIPANTS, values,
                DatabaseHelper.COL_PART_ID + "=?", new String[]{id});
        db.close();

        String msg = rows > 0 ? "Participant actualizat!" : "ID negăsit!";
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
        readAll();
    }

    // Verifică textul înainte de conversie, ca aplicația să nu se închidă
    private boolean isDecimal(String value, EditText field) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            field.setError("Număr invalid");
            return false;
        }
    }

    private boolean isWholeNumber(String value, EditText field) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            field.setError("Număr invalid");
            return false;
        }
    }
}
