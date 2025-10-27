package com.example.ac_usomapstreetmap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;

public class FormFragment extends Fragment {

    public interface FormListener {
        void onSearchPlace(String place, String city, String country);
        void onSaveMarker();
        void onToggleMarkerMode();
    }

    private FormListener listener;
    private EditText inputPlace;
    private EditText inputCity;
    private EditText inputCountry;
    private MaterialButton btnAddMarker;
    private MaterialButton btnSaveMarker;
    private TextView txtStatus;
    private TextView txtCurrentMarker;
    private boolean markerModeActive = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_form, container, false);
        inputPlace = v.findViewById(R.id.input_place);
        inputCity = v.findViewById(R.id.input_city);
        inputCountry = v.findViewById(R.id.input_country);
        txtStatus = v.findViewById(R.id.txt_status);
        txtCurrentMarker = v.findViewById(R.id.txt_current_marker);
        MaterialButton btnSearch = (MaterialButton) v.findViewById(R.id.btn_search);
        btnAddMarker = v.findViewById(R.id.btn_add_marker);
        btnSaveMarker = v.findViewById(R.id.btn_save_marker);

        if (getActivity() instanceof FormListener) {
            listener = (FormListener) getActivity();
        }

        btnSearch.setOnClickListener(view -> {
            if (listener != null) {
                listener.onSearchPlace(
                    inputPlace.getText().toString(),
                    inputCity.getText().toString(),
                    inputCountry.getText().toString()
                );
            }
        });

        btnAddMarker.setOnClickListener(view -> {
            if (listener != null) {
                listener.onToggleMarkerMode();
            }
        });

        btnSaveMarker.setOnClickListener(view -> {
            if (listener != null) {
                listener.onSaveMarker();
            }
        });

        inputPlace.setOnEditorActionListener((tv, actionId, event) -> {
            inputCity.requestFocus();
            return true;
        });

        inputCity.setOnEditorActionListener((tv, actionId, event) -> {
            inputCountry.requestFocus();
            return true;
        });

        inputCountry.setOnEditorActionListener((tv, actionId, event) -> {
            if (listener != null) {
                listener.onSearchPlace(
                    inputPlace.getText().toString(),
                    inputCity.getText().toString(),
                    inputCountry.getText().toString()
                );
            }
            return true;
        });

        return v;
    }

    public void setStatus(String s) {
        if (txtStatus != null) txtStatus.setText(s);
    }

    public void updateCurrentMarker(double lat, double lon, String name) {
        if (txtCurrentMarker != null) {
            // Solo mostrar latitud y longitud
            txtCurrentMarker.setText(String.format("Lat: %.6f | Lon: %.6f", lat, lon));
        }
        if (btnSaveMarker != null) {
            btnSaveMarker.setEnabled(true);
        }
    }

    public void autoFillFields(String place, String city, String country) {
        if (inputPlace != null && place != null && !place.isEmpty()) {
            inputPlace.setText(place);
        }
        if (inputCity != null && city != null && !city.isEmpty()) {
            inputCity.setText(city);
        }
        if (inputCountry != null && country != null && !country.isEmpty()) {
            inputCountry.setText(country);
        }
    }

    public void clearCurrentMarker() {
        if (txtCurrentMarker != null) {
            txtCurrentMarker.setText("Lat: -- | Lon: --");
        }
        if (btnSaveMarker != null) {
            btnSaveMarker.setEnabled(false);
        }
    }

    public void setMarkerMode(boolean active) {
        markerModeActive = active;
        if (btnAddMarker != null) {
            if (active) {
                btnAddMarker.setText("📍 Colocar [ACTIVO]");
                btnAddMarker.setBackgroundColor(0xFF4CAF50);
                btnAddMarker.setTextColor(0xFFFFFFFF);
            } else {
                btnAddMarker.setText("📍 Colocar");
                btnAddMarker.setBackgroundColor(0xFFE0E0E0);
                btnAddMarker.setTextColor(0xFF4CAF50);
            }
        }
        if (txtStatus != null) {
            txtStatus.setText(active ? "✨ Modo marcador activo: Haz clic en el mapa" : "");
        }
    }
}

