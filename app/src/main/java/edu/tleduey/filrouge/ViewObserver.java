package edu.tleduey.filrouge;

public interface ViewObserver {
    void onMarkerMoved(Issue issue, double lat, double lon);
    void onMarkerClicked(Issue issue);
}
