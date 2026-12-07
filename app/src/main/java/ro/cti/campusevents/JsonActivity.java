package ro.cti.campusevents;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class JsonActivity extends AppCompatActivity {

    private EditText etJsonEvent, etJsonName, etJsonSeats, etJsonIndoor;
    private Button btnJsonAdd, btnJsonRead, btnJsonDelete;
    private TextView tvJsonContent;

    private static final String JSON_FILE = "rezervari.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_json);

        etJsonEvent = findViewById(R.id.etJsonEvent);
        etJsonName = findViewById(R.id.etJsonName);
        etJsonSeats = findViewById(R.id.etJsonSeats);
        etJsonIndoor = findViewById(R.id.etJsonIndoor);
        btnJsonAdd = findViewById(R.id.btnJsonAdd);
        btnJsonRead = findViewById(R.id.btnJsonRead);
        btnJsonDelete = findViewById(R.id.btnJsonDelete);
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        tvJsonContent = findViewById(R.id.tvJsonContent);
        btnJsonAdd.setOnClickListener(v -> addToJson());
        btnJsonRead.setOnClickListener(v -> readJson());
        btnJsonDelete.setOnClickListener(v -> deleteJson());

    }

    private void addToJson() {
        String event = etJsonEvent.getText().toString().trim();
        String name = etJsonName.getText().toString().trim();
        String seats = etJsonSeats.getText().toString().trim();
        String indoor = etJsonIndoor.getText().toString().trim();

        if (event.isEmpty() || name.isEmpty() || seats.isEmpty() || indoor.isEmpty()) {
            etJsonEvent.setError("Completează toate câmpurile");
            return;
        }

        try {
            // Citește JSON existent
            org.json.JSONObject root = readJsonFile();
            org.json.JSONArray list = root.getJSONArray("rezervari");

            // Adaugă element nou
            org.json.JSONObject item = new org.json.JSONObject();
            item.put("eveniment", event);
            item.put("nume", name);
            item.put("locuri", Integer.parseInt(seats));
            item.put("indoor", indoor.equalsIgnoreCase("da"));
            list.put(item);
            root.put("rezervari", list);

            // Scrie înapoi în fișier
            writeJsonFile(root);
            android.widget.Toast.makeText(this, "Adăugat!", android.widget.Toast.LENGTH_SHORT).show();
            readJson();
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Eroare: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void readJson() {
        try {
            org.json.JSONObject root = readJsonFile();
            org.json.JSONArray list = root.getJSONArray("rezervari");

            if (list.length() == 0) {
                tvJsonContent.setText("(gol)");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.length(); i++) {
                org.json.JSONObject item = list.getJSONObject(i);
                sb.append(i + 1).append(". ")
                        .append(item.getString("eveniment")).append("\n")
                        .append("   Nume: ").append(item.getString("nume")).append("\n")
                        .append("   Locuri: ").append(item.getInt("locuri")).append("\n")
                        .append("   Indoor: ").append(item.getBoolean("indoor") ? "Da" : "Nu").append("\n\n");
            }
            tvJsonContent.setText(sb.toString().trim());
        } catch (Exception e) {
            tvJsonContent.setText("(gol)");
        }
    }

    private void deleteJson() {
        try {
            // Ștergere completă — recreează fișierul gol
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("rezervari", new org.json.JSONArray());
            writeJsonFile(root);
            android.widget.Toast.makeText(this, "Șters tot!", android.widget.Toast.LENGTH_SHORT).show();
            readJson();
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Eroare", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private org.json.JSONObject readJsonFile() throws Exception {
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(openFileInput(JSON_FILE)));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return new org.json.JSONObject(sb.toString());
        } catch (Exception e) {
            // Fișierul nu există — creăm unul nou
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("rezervari", new org.json.JSONArray());
            return root;
        }
    }

    private void writeJsonFile(org.json.JSONObject root) throws Exception {
        java.io.FileOutputStream fos = openFileOutput(JSON_FILE, MODE_PRIVATE);
        fos.write(root.toString(2).getBytes());
        fos.close();
    }
}