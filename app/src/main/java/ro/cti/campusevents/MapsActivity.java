package ro.cti.campusevents;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String EXTRA_NAMES = "map_names";
    public static final String EXTRA_LATITUDES = "map_latitudes";
    public static final String EXTRA_LONGITUDES = "map_longitudes";

    private static final LatLng GALATI = new LatLng(45.4353, 28.0480);

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Câte un marker pentru fiecare eveniment primit de la ecranul principal
        String[] names = getIntent().getStringArrayExtra(EXTRA_NAMES);
        double[] latitudes = getIntent().getDoubleArrayExtra(EXTRA_LATITUDES);
        double[] longitudes = getIntent().getDoubleArrayExtra(EXTRA_LONGITUDES);

        if (names != null && latitudes != null && longitudes != null) {
            for (int i = 0; i < names.length; i++) {
                mMap.addMarker(new MarkerOptions()
                        .position(new LatLng(latitudes[i], longitudes[i]))
                        .title(names[i]));
            }
        }

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(GALATI, 13));
    }
}