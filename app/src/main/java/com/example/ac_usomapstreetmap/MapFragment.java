package com.example.ac_usomapstreetmap;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;

import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment {

    public interface MapClickListener {
        void onMapLongClick(double lat, double lon);
    }

    private MapView map;
    private Marker lastMarker;
    private List<Marker> savedMarkers = new ArrayList<>();
    private MapClickListener mapClickListener;
    private boolean markerModeActive = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_map, container, false);
        map = v.findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(4.0);
        map.getController().setCenter(new GeoPoint(-16.5, -68.15));

        // Agregar listener de toque largo
        if (getActivity() instanceof MapClickListener) {
            mapClickListener = (MapClickListener) getActivity();
        }

        // Configurar listener de eventos del mapa para detectar clic derecho (toque largo)
        MapEventsReceiver mapEventsReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                return false; // No hacer nada con clic simple
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                // Solo responder si el modo marcador está activo
                if (markerModeActive && mapClickListener != null) {
                    mapClickListener.onMapLongClick(p.getLatitude(), p.getLongitude());
                    return true;
                }
                return false;
            }
        };

        MapEventsOverlay mapEventsOverlay = new MapEventsOverlay(getContext(), mapEventsReceiver);
        map.getOverlays().add(0, mapEventsOverlay);

        return v;
    }

    public void centerOn(double lat, double lon, String label) {
        if (map == null) return;
        GeoPoint p = new GeoPoint(lat, lon);
        map.getController().animateTo(p, 16.0, 1000L);

        // Remover el marcador de búsqueda anterior
        if (lastMarker != null) {
            map.getOverlays().remove(lastMarker);
            lastMarker = null;
        }
        
        // Crear nuevo marcador de búsqueda actual (verde)
        Marker m = new Marker(map);
        m.setPosition(p);
        m.setTitle(label);
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(m);
        lastMarker = m;
        map.invalidate();
    }

    public void setMarkerModeActive(boolean active) {
        markerModeActive = active;
    }

    public void addSavedMarker(MarkerData markerData) {
        if (map == null || markerData == null) return;
        
        GeoPoint p = new GeoPoint(markerData.getLatitude(), markerData.getLongitude());
        Marker m = new Marker(map);
        m.setPosition(p);
        m.setTitle(markerData.getName());
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        
        map.getOverlays().add(m);
        savedMarkers.add(m);
        map.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }
}

