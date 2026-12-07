package ro.cti.campusevents;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class EventDetailFragment extends Fragment {

    private static final String ARG_NAME = "event_name";
    private static final String ARG_PRICE = "event_price";
    private static final String ARG_SEATS = "event_seats";
    private static final String ARG_TYPE = "event_type";
    private static final String ARG_DATE = "event_date";
    private static final String ARG_LOCATION = "event_location";
    private static final String ARG_LAT = "event_lat";
    private static final String ARG_LNG = "event_lng";

    public interface OnEventActionListener {
        void onOpenDetails(String name, String price, int seats, String type, String date, String location, double lat, double lng);

        void onRegister(String name);
    }

    private OnEventActionListener listener;

    public static EventDetailFragment newInstance(String name, String price, int seats, String type, String date, String location, double lat, double lng) {
        EventDetailFragment fragment = new EventDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putString(ARG_PRICE, price);
        args.putInt(ARG_SEATS, seats);
        args.putString(ARG_TYPE, type);
        args.putString(ARG_DATE, date);
        args.putString(ARG_LOCATION, location);
        args.putDouble(ARG_LAT, lat);
        args.putDouble(ARG_LNG, lng);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnEventActionListener) {
            listener = (OnEventActionListener) context;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_detail, container, false);

        TextView tvName = view.findViewById(R.id.tvFragmentName);
        TextView tvPrice = view.findViewById(R.id.tvFragmentPrice);
        TextView tvSeats = view.findViewById(R.id.tvFragmentSeats);
        TextView tvType = view.findViewById(R.id.tvFragmentType);
        TextView tvDate = view.findViewById(R.id.tvFragmentDate);
        TextView tvLocation = view.findViewById(R.id.tvFragmentLocation);
        Button btnRegister = view.findViewById(R.id.btnRegister);
        Button btnOpenMaps = view.findViewById(R.id.btnOpenMaps);

        if (getArguments() != null) {
            String name = getArguments().getString(ARG_NAME);
            String price = getArguments().getString(ARG_PRICE);
            int seats = getArguments().getInt(ARG_SEATS);
            String type = getArguments().getString(ARG_TYPE);
            String date = getArguments().getString(ARG_DATE);
            String location = getArguments().getString(ARG_LOCATION);
            double lat = getArguments().getDouble(ARG_LAT);
            double lng = getArguments().getDouble(ARG_LNG);

            tvName.setText(name);
            tvPrice.setText(price);
            tvSeats.setText(String.valueOf(seats));
            tvType.setText(type);
            tvDate.setText(date);
            if (tvLocation != null) tvLocation.setText(location);

            if (btnRegister != null && listener != null) {
                btnRegister.setOnClickListener(v -> listener.onRegister(name));
            }
            if (btnRegister != null && listener == null) {
                btnRegister.setVisibility(View.GONE);
            }

            if (btnOpenMaps != null) {
                btnOpenMaps.setOnClickListener(v -> {
                    Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + lat + "," + lng);
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.setPackage("com.google.android.apps.maps");
                    if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    }


                });

            }


        }
        return view;
    }
}