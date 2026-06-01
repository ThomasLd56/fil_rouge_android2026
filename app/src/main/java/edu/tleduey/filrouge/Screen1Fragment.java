package edu.tleduey.filrouge;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.List;

public class Screen1Fragment extends Fragment implements IssueObserver {

    private static final int FRAGMENT_ID = 1;
    private MapView map = null;
    private ListView listView;
    private IssueAdapter adapter;
    private MyLocationNewOverlay locationOverlay;
    
    private IssueController controller;
    private IssueManager model;
    private Notifiable notifiable;

    public Screen1Fragment() {
    }

    public void setMVC(IssueController controller, IssueManager model) {
        this.controller = controller;
        this.model = model;
        if (this.model != null) {
            this.model.addObserver(this);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) {
            notifiable = (Notifiable) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context ctx = requireContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_map_mvc, container, false);
        map = root.findViewById(R.id.mapview);
        listView = root.findViewById(R.id.listView);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(12.0);
        map.getController().setCenter(new GeoPoint(48.8583, 2.2944));

        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(requireContext()), map);
        if (hasLocationPermission()) {
            locationOverlay.enableMyLocation();
            locationOverlay.enableFollowLocation();
        }

        view.findViewById(R.id.fab_locate).setOnClickListener(v -> {
            if (!hasLocationPermission()) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return;
            }

            locationOverlay.enableMyLocation();
            GeoPoint myLocation = locationOverlay.getMyLocation();
            if (myLocation != null) {
                map.getController().animateTo(myLocation);
                map.getController().setZoom(15.0);
            } else {
                Toast.makeText(getContext(), "Localisation en cours...", Toast.LENGTH_SHORT).show();
            }
        });

        view.findViewById(R.id.btn_zoom_in).setOnClickListener(v -> {
            if (map != null) map.getController().zoomIn();
        });

        view.findViewById(R.id.btn_zoom_out).setOnClickListener(v -> {
            if (map != null) map.getController().zoomOut();
        });

        refreshView();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void refreshView() {
        if (model == null || map == null || getView() == null) return;

        List<Issue> issues = model.getIssues();
        
        if (adapter == null) {
            adapter = new IssueAdapter(getContext(), R.layout.item_issue, issues, new ClickableIssue<Issue>() {
                @Override
                public void onClickItem(List<Issue> items, int itemIndex) {
                    controller.onMarkerClicked(items.get(itemIndex));
                    if (notifiable != null) {
                        notifiable.onDataChange(FRAGMENT_ID, items.get(itemIndex), 1, null);
                    }
                }

                @Override
                public void onRatingBarChange(int itemIndex, float value, IssueAdapter adapter, List<Issue> items) {
                    Status newStatus = Status.fromRating(value);
                    items.get(itemIndex).setStatus(newStatus);
                    model.notifyObservers();
                }

                @Override
                public Context getContext() {
                    return Screen1Fragment.this.getContext();
                }
            });
            listView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }

        map.getOverlays().clear();

        if (locationOverlay != null) {
            map.getOverlays().add(locationOverlay);
        }

        MapEventsOverlay eventsOverlay = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (notifiable != null) {
                    Bundle coords = new Bundle();
                    coords.putDouble("lat", p.getLatitude());
                    coords.putDouble("lon", p.getLongitude());
                    notifiable.onDataChange(FRAGMENT_ID, null, 10, coords);
                }
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        });
        map.getOverlays().add(eventsOverlay);

        for (Issue issue : issues) {
            Marker marker = new Marker(map);
            marker.setPosition(new GeoPoint(issue.getLatitude(), issue.getLongitude()));
            marker.setTitle(issue.getTitle());
            marker.setDraggable(true);
            
            marker.setOnMarkerDragListener(new Marker.OnMarkerDragListener() {
                @Override
                public void onMarkerDrag(Marker marker) {}
                @Override
                public void onMarkerDragStart(Marker marker) {}
                @Override
                public void onMarkerDragEnd(Marker marker) {
                    controller.onMarkerMoved(issue, marker.getPosition().getLatitude(), marker.getPosition().getLongitude());
                }
            });

            marker.setOnMarkerClickListener((m, mv) -> {
                controller.onMarkerClicked(issue);
                if (notifiable != null) {
                    notifiable.onDataChange(FRAGMENT_ID, issue, 1, null);
                }
                return true;
            });

            map.getOverlays().add(marker);
        }
        map.invalidate();
    }

    @Override
    public void onStatusChanged(Issue issue) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(this::refreshView);
        }
    }

    @Override
    public void onPriorityChanged(Issue issue) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(this::refreshView);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (map != null) map.onResume();
        if (locationOverlay != null && hasLocationPermission()) locationOverlay.enableMyLocation();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (map != null) map.onPause();
        if (locationOverlay != null) locationOverlay.disableMyLocation();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        map = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) {
            notifiable.onFragmentDisplayed(FRAGMENT_ID);
        }
    }
}
