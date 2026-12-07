package ro.cti.campusevents;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EventDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        String eventName = getIntent().getStringExtra("event_name");
        String eventPrice = getIntent().getStringExtra("event_price");
        int eventSeats = getIntent().getIntExtra("event_seats", 0);
        String eventType = getIntent().getStringExtra("event_type");
        String eventDate = getIntent().getStringExtra("event_date");
        String eventLocation = getIntent().getStringExtra("event_location");
        double eventLat = getIntent().getDoubleExtra("event_lat", 0.0);
        double eventLng = getIntent().getDoubleExtra("event_lng", 0.0);

        EventDetailFragment fragment = EventDetailFragment.newInstance(
                eventName, eventPrice, eventSeats, eventType, eventDate,
                eventLocation, eventLat, eventLng);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainerDetail, fragment)
                .commit();
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}