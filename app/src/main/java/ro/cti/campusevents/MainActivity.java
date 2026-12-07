package ro.cti.campusevents;

import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.os.Bundle;
import android.os.LocaleList;
import android.content.res.Configuration;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.text.HtmlCompat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import ro.cti.campusevents.model.Event;

public class MainActivity extends AppCompatActivity implements EventDetailFragment.OnEventActionListener {

    private android.widget.ListView lvEvents;    private TextView tvFilteredEvents;
    private EditText etMinPrice;
    private EditText etMaxPrice;
    private CheckBox cbIndoorOnly;
    private Button btnFilter;
    private Spinner spinnerLanguage;
    private ImageView ivFlag;
    private androidx.fragment.app.FragmentContainerView fragmentContainerMain;
    private StringBuilder externalContent = new StringBuilder();

    private android.widget.ListView lvFileContent;
    private static final String FILE_NAME = "favorite.txt";
    private final List<Event> eventList = new ArrayList<>();
    private EditText etDeleteName;
    private Button btnDelete;
    private TextView tvExternalContent;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Cerere permisiune storage extern
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            }
        }

        setContentView(R.layout.activity_main);

        lvEvents = findViewById(R.id.lvEvents);
        fragmentContainerMain = findViewById(R.id.fragmentContainerMain);
        tvFilteredEvents = findViewById(R.id.tvFilteredEvents);
        etMinPrice = findViewById(R.id.etMinPrice);
        etMaxPrice = findViewById(R.id.etMaxPrice);
        cbIndoorOnly = findViewById(R.id.cbIndoorOnly);
        btnFilter = findViewById(R.id.btnFilter);
        ivFlag = findViewById(R.id.ivFlag);
        tvExternalContent = findViewById(R.id.tvExternalContent);
        String currentLang = getCurrentAppLanguage();
        updateFlag(currentLang);


        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        String[] languages = {"Română", "English", "Français", "Deutsch", "Español"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                languages
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);
        spinnerLanguage.setSelection(getLanguagePosition(currentLang));

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                // Aceeași ordine ca în lista "languages"
                String[] codes = {"ro", "en", "fr", "de", "es"};
                if (!codes[position].equals(getCurrentAppLanguage())) {
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(codes[position]));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        initEvents();

        ArrayAdapter<Event> eventsAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventList
        );
        lvEvents.setAdapter(eventsAdapter);
        lvEvents.post(() -> {
            int totalHeight = 0;
            for (int i = 0; i < eventsAdapter.getCount(); i++) {
                android.view.View item = eventsAdapter.getView(i, null, lvEvents);
                item.measure(0, 0);
                totalHeight += item.getMeasuredHeight();
            }
            android.view.ViewGroup.LayoutParams params = lvEvents.getLayoutParams();
            params.height = totalHeight + (lvEvents.getDividerHeight() * (eventsAdapter.getCount() - 1));
            lvEvents.setLayoutParams(params);
            lvEvents.requestLayout();
        });
        tvFilteredEvents.setText(getString(R.string.no_results));

        btnFilter.setOnClickListener(v -> filterEvents());
        lvEvents.setOnItemClickListener((parent, view, position, id) -> {
            Event selectedEvent = eventList.get(position);

            // Afișează fragmentul cu detaliile evenimentului
            String price = selectedEvent.getPrice() == 0 ? "Gratuit" : selectedEvent.getPrice() + " lei";
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            EventDetailFragment fragment = EventDetailFragment.newInstance(
                    selectedEvent.getName(),
                    price,
                    selectedEvent.getAvailableSeats(),
                    selectedEvent.isIndoor() ? getString(R.string.type_indoor) : getString(R.string.type_outdoor),
                    sdf.format(new Date(selectedEvent.getDateMillis())),
                    selectedEvent.getLocation(),
                    selectedEvent.getLatitude(),
                    selectedEvent.getLongitude()
            );          getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerMain, fragment)
                    .commit();
            fragmentContainerMain.setVisibility(android.view.View.VISIBLE);

        });

        lvFileContent = findViewById(R.id.lvFileContent);
        etDeleteName = findViewById(R.id.etDeleteName);
        btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> deleteFromFile());

        refreshFileContent();

        Button btnOpenJson = findViewById(R.id.btnOpenJson);
        btnOpenJson.setOnClickListener(v -> {
            Intent intent = new Intent(this, JsonActivity.class);
            startActivity(intent);
        });


        Button btnOpenMap = findViewById(R.id.btnOpenMap);
        btnOpenMap.setOnClickListener(v -> openMap());

        Button btnOpenDatabase = findViewById(R.id.btnOpenDatabase);
        btnOpenDatabase.setOnClickListener(v -> {
            Intent intent = new Intent(this, DatabaseActivity.class);
            startActivity(intent);
        });

    }


    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }

    private void updateFlag(String languageCode) {
        switch (languageCode) {
            case "en": ivFlag.setImageResource(R.drawable.flag_en); break;
            case "fr": ivFlag.setImageResource(R.drawable.flag_fr); break;
            case "de": ivFlag.setImageResource(R.drawable.flag_de); break;
            case "es": ivFlag.setImageResource(R.drawable.flag_es); break;
            default:   ivFlag.setImageResource(R.drawable.flag_ro); break;
        }
    }

    private String getCurrentAppLanguage() {
        LocaleListCompat appLocales = AppCompatDelegate.getApplicationLocales();
        if (!appLocales.isEmpty()) {
            Locale appLocale = appLocales.get(0);
            if (appLocale != null) {
                String lang = appLocale.getLanguage();
                if ("en".equals(lang)) return "en";
                if ("fr".equals(lang)) return "fr";
                if ("de".equals(lang)) return "de";
                if ("es".equals(lang)) return "es";
                if ("ro".equals(lang)) return "ro";
            }
        }

        Configuration config = getResources().getConfiguration();
        LocaleList localeList = config.getLocales();
        if (!localeList.isEmpty()) {
            Locale locale = localeList.get(0);
            String lang = locale.getLanguage();
            if ("en".equals(lang)) return "en";
            if ("fr".equals(lang)) return "fr";
            if ("de".equals(lang)) return "de";
            if ("es".equals(lang)) return "es";
        }

        return "ro";
    }

    private int getLanguagePosition(String languageCode) {
        switch (languageCode) {
            case "en": return 1;
            case "fr": return 2;
            case "de": return 3;
            case "es": return 4;
            default:   return 0;
        }
    }


    private void initEvents() {
        long now = System.currentTimeMillis();
        long day = 24L * 60L * 60L * 1000L;
        eventList.add(new Event(getString(R.string.event_workshop), 30, 0.0, true, now + day,
                45.43882, 28.05611, "Universitatea Dunărea de Jos"));
        eventList.add(new Event(getString(R.string.event_party), 120, 25.5, false, now + 2 * day,
                45.42473, 28.04644, "Faleza Dunării"));
        eventList.add(new Event(getString(R.string.event_hackathon), 60, 10.0, true, now + 3 * day,
                45.44611, 28.05208, "Facultatea de Calculatoare"));
        eventList.add(new Event(getString(R.string.event_basketball), 40, 15.0, false, now + 4 * day,
                45.41903, 28.02183, "Sala Sporturilor"));
        eventList.add(new Event(getString(R.string.event_cv), 25, 0.0, true, now + 5 * day,
                45.44335, 28.05101, "Amfiteatrul FEAA"));
        eventList.add(new Event(getString(R.string.event_ngo), 80, 5.0, true, now + 6 * day,
                45.44118, 28.05587, "Centrul Cultural Dunărea de Jos"));
    }
    // Trimite evenimentele către hartă, ca să nu fie definite în două locuri
    private void openMap() {
        String[] names = new String[eventList.size()];
        double[] latitudes = new double[eventList.size()];
        double[] longitudes = new double[eventList.size()];
        for (int i = 0; i < eventList.size(); i++) {
            Event event = eventList.get(i);
            names[i] = event.getName();
            latitudes[i] = event.getLatitude();
            longitudes[i] = event.getLongitude();
        }
        Intent intent = new Intent(this, MapsActivity.class);
        intent.putExtra(MapsActivity.EXTRA_NAMES, names);
        intent.putExtra(MapsActivity.EXTRA_LATITUDES, latitudes);
        intent.putExtra(MapsActivity.EXTRA_LONGITUDES, longitudes);
        startActivity(intent);
    }

    private void filterEvents() {
        String minText = etMinPrice.getText().toString().trim().replace(",", ".");
        String maxText = etMaxPrice.getText().toString().trim().replace(",", ".");

        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;

        if (!minText.isEmpty()) {
            try {
                minPrice = Double.parseDouble(minText);
            } catch (NumberFormatException e) {
                etMinPrice.setError(getString(R.string.error_min_price));
                return;
            }
        }
        if (!maxText.isEmpty()) {
            try {
                maxPrice = Double.parseDouble(maxText);
            } catch (NumberFormatException e) {
                etMaxPrice.setError(getString(R.string.error_max_price));
                return;
            }
        }
        if (minPrice > maxPrice) {
            etMinPrice.setError(getString(R.string.error_price_range));
            return;
        }

        boolean indoorOnly = cbIndoorOnly.isChecked();
        List<Event> filteredList = new ArrayList<>();
        for (Event event : eventList) {
            if (event.getPrice() >= minPrice && event.getPrice() <= maxPrice
                    && (!indoorOnly || event.isIndoor())) {
                filteredList.add(event);
            }
        }
        tvFilteredEvents.setText(
                HtmlCompat.fromHtml(listToString(filteredList), HtmlCompat.FROM_HTML_MODE_LEGACY)
        );
    }

    private String listToString(List<Event> list) {
        if (list.isEmpty()) return getString(R.string.no_results);

        StringBuilder builder = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        for (int i = 0; i < list.size(); i++) {
            Event event = list.get(i);

            String priceText = event.getPrice() == 0
                    ? getString(R.string.price_free)
                    : event.getPrice() + " " + getString(R.string.price_lei);
            String typeText = event.isIndoor()
                    ? getString(R.string.type_indoor)
                    : getString(R.string.type_outdoor);
            String dateText = sdf.format(new Date(event.getDateMillis()));

            builder.append("<font color='#1D4ED8'><b>")
                    .append(i + 1).append(". ").append(event.getName())
                    .append("</b></font><br>")
                    .append("<b>").append(getString(R.string.label_seats)).append(":</b> ")
                    .append(event.getAvailableSeats()).append("<br>")
                    .append("<b>").append(getString(R.string.label_price)).append(":</b> ")
                    .append(priceText).append("<br>")
                    .append("<b>").append(getString(R.string.label_type)).append(":</b> ")
                    .append(typeText).append("<br>")
                    .append("<b>").append(getString(R.string.label_date)).append(":</b> ")
                    .append(dateText);

            if (i < list.size() - 1) {
                builder.append("<br><br>");
            }
        }
        return builder.toString();
    }

    private void deleteLineFromFile(String lineToDelete) {
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(openFileInput(FILE_NAME)));
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.equals(lineToDelete)) {
                    lines.add(line);
                }
            }
            br.close();

            java.io.FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            for (String l : lines) {
                fos.write((l + "\n").getBytes());
            }
            fos.close();

            android.widget.Toast.makeText(this, "Notiță ștearsă!", android.widget.Toast.LENGTH_SHORT).show();
            refreshFileContent();
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Eroare", android.widget.Toast.LENGTH_SHORT).show();
        }
    }



    private void refreshFileContent() {
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(openFileInput(FILE_NAME)));
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line);
            }
            br.close();

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    lines
            );
            lvFileContent.setAdapter(adapter);
            lvFileContent.post(() -> {
                int totalHeight = 0;
                for (int i = 0; i < adapter.getCount(); i++) {
                    android.view.View item = adapter.getView(i, null, lvFileContent);
                    item.measure(0, 0);
                    totalHeight += item.getMeasuredHeight();
                }
                android.view.ViewGroup.LayoutParams params = lvFileContent.getLayoutParams();
                params.height = totalHeight + (lvFileContent.getDividerHeight() * (adapter.getCount() - 1));
                lvFileContent.setLayoutParams(params);
                lvFileContent.requestLayout();
            });
            lvFileContent.setOnItemClickListener((parent, view, position, id) -> {
                String selectedLine = lines.get(position);
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Șterge notiță?")
                        .setMessage(selectedLine)
                        .setPositiveButton("Șterge", (dialog, which) -> {
                            deleteLineFromFile(selectedLine);
                        })
                        .setNegativeButton("Anulează", null)
                        .show();
            });

        } catch (Exception e) {
            lvFileContent.setAdapter(null);
        }
    }


    private void showRegisterDialog(String eventName) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Înscrie-te la " + eventName);

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        android.widget.EditText etName = new android.widget.EditText(this);
        etName.setHint("Numele tău");
        etName.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        layout.addView(etName);

        android.widget.EditText etSeats = new android.widget.EditText(this);
        etSeats.setHint("Număr de locuri");
        etSeats.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etSeats);

        builder.setView(layout);

        builder.setPositiveButton("Salvează intern", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String seats = etSeats.getText().toString().trim();
            if (name.isEmpty() || seats.isEmpty()) {
                android.widget.Toast.makeText(this, "Completează ambele câmpuri", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                java.io.FileOutputStream fos = openFileOutput(FILE_NAME, MODE_APPEND);
                fos.write((eventName + " | " + name + " | " + seats + " locuri\n").getBytes());
                fos.close();
                android.widget.Toast.makeText(this, "Salvat intern!", android.widget.Toast.LENGTH_SHORT).show();
                refreshFileContent();
            } catch (Exception e) {
                android.widget.Toast.makeText(this, "Eroare", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNeutralButton("Salvează extern", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String seats = etSeats.getText().toString().trim();
            if (name.isEmpty() || seats.isEmpty()) {
                android.widget.Toast.makeText(this, "Completează ambele câmpuri", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                String content = eventName + " | " + name + " | " + seats + " locuri\n";
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    android.content.ContentValues values = new android.content.ContentValues();
                    values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, FILE_NAME);
                    values.put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/plain");
                    values.put(android.provider.MediaStore.Downloads.IS_PENDING, 1);
                    android.net.Uri uri = getContentResolver().insert(
                            android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (uri != null) {
                        try (java.io.OutputStream os = getContentResolver().openOutputStream(uri, "wa")) {
                            if (os != null) {
                                os.write(content.getBytes());
                            }
                        }
                        values.clear();
                        values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0);
                        getContentResolver().update(uri, values, null, null);
                    }
                } else {
                    java.io.File file = new java.io.File(
                            android.os.Environment.getExternalStoragePublicDirectory(
                                    android.os.Environment.DIRECTORY_DOWNLOADS), FILE_NAME);
                    java.io.FileWriter fw = new java.io.FileWriter(file, true);
                    fw.write(content);
                    fw.close();
                }
                android.widget.Toast.makeText(this, "Salvat extern în Downloads!", android.widget.Toast.LENGTH_SHORT).show();
                externalContent.append(content);
                tvExternalContent.setText(externalContent.toString().trim());
                refreshFileContent();
            } catch (Exception e) {
                android.widget.Toast.makeText(this, "Eroare: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            }
        });

        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    private void deleteFromFile() {
        String nameToDelete = etDeleteName.getText().toString().trim();
        if (nameToDelete.isEmpty()) {
            etDeleteName.setError("Introdu numele de șters");
            return;
        }
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(openFileInput(FILE_NAME)));
            List<String> lines = new ArrayList<>();
            String line;
            boolean found = false;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.startsWith(nameToDelete)) {
                    lines.add(line);
                } else if (line.startsWith(nameToDelete)) {
                    found = true;
                }
            }
            br.close();

            java.io.FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            for (String l : lines) {
                fos.write((l + "\n").getBytes());
            }
            fos.close();

            if (found) {
                android.widget.Toast.makeText(this, "Șters!", android.widget.Toast.LENGTH_SHORT).show();
            } else {
                android.widget.Toast.makeText(this, "Nu a fost găsit", android.widget.Toast.LENGTH_SHORT).show();
            }
            refreshFileContent();
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Fișierul e gol", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onOpenDetails(String name, String price, int seats, String type, String date, String location, double lat, double lng) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra("event_name", name);
        intent.putExtra("event_price", price);
        intent.putExtra("event_seats", seats);
        intent.putExtra("event_type", type);
        intent.putExtra("event_date", date);
        intent.putExtra("event_location", location);
        intent.putExtra("event_lat", lat);
        intent.putExtra("event_lng", lng);
        startActivity(intent);
    }

    @Override
    public void onRegister(String eventName) {
        showRegisterDialog(eventName);
    }

}
