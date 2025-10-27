package com.example.ac_usomapstreetmap;

import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity implements FormFragment.FormListener, MapFragment.MapClickListener {

    private RequestQueue queue;
    private MapFragment mapFragment;
    private FormFragment formFragment;
    private List<MarkerData> savedMarkers = new ArrayList<>();
    private MarkerData currentMarker = null;
    private boolean markerModeActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        queue = Volley.newRequestQueue(this);

        FragmentManager fm = getSupportFragmentManager();
        formFragment = (FormFragment) fm.findFragmentById(R.id.fragment_form);
        mapFragment = (MapFragment) fm.findFragmentById(R.id.fragment_map);
    }

    @Override
    public void onSearchPlace(String place, String city, String country) {
        String fullQuery = place != null ? place.trim() : "";
        
        if (fullQuery.isEmpty()) {
            if (formFragment != null) formFragment.setStatus("Ingresa al menos un lugar");
            return;
        }
        
        // Verificar si es una búsqueda por coordenadas
        double[] coords = parseCoordinates(fullQuery);
        if (coords != null) {
            // Es una búsqueda directa por coordenadas
            handleCoordinateSearch(coords[0], coords[1]);
            return;
        }
        
        try {
            // Construir query más específico combinando todos los campos
            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append(fullQuery);
            
            if (city != null && !city.trim().isEmpty()) {
                queryBuilder.append(", ").append(city.trim());
            }
            
            if (country != null && !country.trim().isEmpty()) {
                queryBuilder.append(", ").append(country.trim());
            }
            
            String q = URLEncoder.encode(queryBuilder.toString(), StandardCharsets.UTF_8.name());
            
            Uri.Builder uriBuilder = Uri.parse("https://nominatim.openstreetmap.org/search")
                    .buildUpon()
                    .appendQueryParameter("format", "json")
                    .appendQueryParameter("q", q)
                    .appendQueryParameter("limit", "3")
                    .appendQueryParameter("addressdetails", "1");
            
            if (city != null && !city.trim().isEmpty()) {
                uriBuilder.appendQueryParameter("city", city.trim());
            }
            if (country != null && !country.trim().isEmpty()) {
                uriBuilder.appendQueryParameter("country", country.trim());
            }
            
            Uri uri = uriBuilder.build();

            if (formFragment != null) formFragment.setStatus("Buscando: " + queryBuilder.toString());

            JsonArrayRequest req = new JsonArrayRequest(
                    Request.Method.GET,
                    uri.toString(),
                    null,
                    this::handleGeocodeResponse,
                    error -> {
                        if (formFragment != null) formFragment.setStatus("Error de red");
                    }
            ) {
                @Override
                public java.util.Map<String, String> getHeaders() {
                    java.util.Map<String, String> h = new java.util.HashMap<>();
                    h.put("User-Agent", "com.example.ac_usomapstreetmap/1.0 (contacto@ejemplo.com)");
                    h.put("Accept", "application/json");
                    return h;
                }
            };

            queue.add(req);
        } catch (Exception e) {
            if (formFragment != null) formFragment.setStatus("Error: " + e.getMessage());
        }
    }

    @Override
    public void onSaveMarker() {
        if (currentMarker != null) {
            savedMarkers.add(new MarkerData(
                currentMarker.getName(),
                currentMarker.getLatitude(),
                currentMarker.getLongitude(),
                currentMarker.getAddress()
            ));
            
            if (mapFragment != null) {
                mapFragment.addSavedMarker(currentMarker);
            }
            
            if (formFragment != null) formFragment.setStatus("Marcador guardado: " + currentMarker.getName());
        }
    }

    @Override
    public void onToggleMarkerMode() {
        markerModeActive = !markerModeActive;
        if (formFragment != null) {
            formFragment.setMarkerMode(markerModeActive);
        }
        if (mapFragment != null) {
            mapFragment.setMarkerModeActive(markerModeActive);
        }
    }

    @Override
    public void onMapLongClick(double lat, double lon) {
        // Solo colocar marcador si el modo está activo
        if (!markerModeActive) {
            return;
        }
        
        // Desactivar modo marcador automáticamente después de usarlo
        markerModeActive = false;
        if (formFragment != null) {
            formFragment.setMarkerMode(false);
        }
        if (mapFragment != null) {
            mapFragment.setMarkerModeActive(false);
        }
        
        if (formFragment != null) {
            formFragment.setStatus("Obteniendo información del lugar...");
        }
        // Usar reverse geocoding para obtener el nombre del lugar
        handleCoordinateSearch(lat, lon);
    }

    private double[] parseCoordinates(String input) {
        // Patrones para detectar coordenadas: -16.4958, -68.1336 o -16.4958,-68.1336
        Pattern coordPattern = Pattern.compile("^(-?\\d+\\.?\\d*),\\s*(-?\\d+\\.?\\d*)$");
        java.util.regex.Matcher matcher = coordPattern.matcher(input.trim());
        
        if (matcher.matches()) {
            try {
                double lat = Double.parseDouble(matcher.group(1));
                double lon = Double.parseDouble(matcher.group(2));
                
                // Validar rangos
                if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                    return new double[]{lat, lon};
                }
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private String[] extractAddressDetails(JSONObject addressObj) {
        String place = "";
        String city = "";
        String country = "";
        
        if (addressObj != null) {
            // Extraer nombre del lugar
            place = addressObj.optString("road", "");
            if (place.isEmpty()) {
                place = addressObj.optString("suburb", "");
            }
            if (place.isEmpty()) {
                place = addressObj.optString("village", "");
            }
            if (place.isEmpty()) {
                place = addressObj.optString("town", "");
            }
            
            // Extraer ciudad
            city = addressObj.optString("city", "");
            if (city.isEmpty()) {
                city = addressObj.optString("town", "");
            }
            if (city.isEmpty()) {
                city = addressObj.optString("municipality", "");
            }
            
            // Extraer país
            country = addressObj.optString("country", "");
        }
        
        return new String[]{place, city, country};
    }

    private void handleCoordinateSearch(double lat, double lon) {
        // Usar reverse geocoding para obtener el nombre del lugar
        try {
            String url = String.format(
                "https://nominatim.openstreetmap.org/reverse?format=json&lat=%f&lon=%f&addressdetails=1",
                lat, lon
            );

            StringRequest req = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        String displayName = obj.optString("display_name", String.format("%.6f, %.6f", lat, lon));
                        
                        // Extraer detalles de la dirección
                        JSONObject addressObj = obj.optJSONObject("address");
                        String[] details = extractAddressDetails(addressObj);
                        String place = details[0];
                        String city = details[1];
                        String country = details[2];
                        
                        currentMarker = new MarkerData(displayName, lat, lon, displayName);
                        
                        if (mapFragment != null) {
                            mapFragment.centerOn(lat, lon, displayName);
                        }
                        if (formFragment != null) {
                            formFragment.setStatus("Ubicación encontrada");
                            formFragment.updateCurrentMarker(lat, lon, displayName);
                            // Auto-rellenar campos
                            formFragment.autoFillFields(place, city, country);
                        }
                    } catch (Exception e) {
                        // Si falla, simplemente centrar en las coordenadas
                        centerOnCoordinates(lat, lon, String.format("%.6f, %.6f", lat, lon));
                    }
                },
                error -> {
                    // Si falla el reverse geocoding, usar las coordenadas directamente
                    centerOnCoordinates(lat, lon, String.format("%.6f, %.6f", lat, lon));
                }
            ) {
                @Override
                public java.util.Map<String, String> getHeaders() {
                    java.util.Map<String, String> h = new java.util.HashMap<>();
                    h.put("User-Agent", "com.example.ac_usomapstreetmap/1.0 (contacto@ejemplo.com)");
                    h.put("Accept", "application/json");
                    return h;
                }
            };

            queue.add(req);
        } catch (Exception e) {
            if (formFragment != null) formFragment.setStatus("Error procesando coordenadas");
        }
    }

    private void centerOnCoordinates(double lat, double lon, String label) {
        currentMarker = new MarkerData(label, lat, lon, label);
        
        if (mapFragment != null) {
            mapFragment.centerOn(lat, lon, label);
        }
        if (formFragment != null) {
            formFragment.updateCurrentMarker(lat, lon, label);
            formFragment.setStatus("Ubicación: " + label);
        }
    }

    private void handleGeocodeResponse(JSONArray arr) {
        try {
            if (arr.length() == 0) {
                if (formFragment != null) formFragment.setStatus("No se encontró el lugar");
                currentMarker = null;
                if (formFragment != null) formFragment.clearCurrentMarker();
                return;
            }
            JSONObject obj = arr.getJSONObject(0);
            double lat = Double.parseDouble(obj.getString("lat"));
            double lon = Double.parseDouble(obj.getString("lon"));
            String display = obj.optString("display_name", "Destino");

            // Extraer detalles de la dirección
            JSONObject addressObj = obj.optJSONObject("address");
            String[] details = extractAddressDetails(addressObj);
            String place = details[0];
            String city = details[1];
            String country = details[2];

            currentMarker = new MarkerData(display, lat, lon, display);

            if (mapFragment != null) {
                mapFragment.centerOn(lat, lon, display);
            }
            
            if (formFragment != null) {
                formFragment.setStatus("Listo");
                formFragment.updateCurrentMarker(lat, lon, display);
                // Auto-rellenar campos
                formFragment.autoFillFields(place, city, country);
            }
        } catch (Exception e) {
            if (formFragment != null) formFragment.setStatus("Respuesta inválida");
            currentMarker = null;
            if (formFragment != null) formFragment.clearCurrentMarker();
        }
    }
}
