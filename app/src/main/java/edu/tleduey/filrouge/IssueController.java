package edu.tleduey.filrouge;

import android.util.Log;

public class IssueController implements ViewObserver {
    private IssueManager model;

    public IssueController(IssueManager model) {
        this.model = model;
    }

    @Override
    public void onMarkerMoved(Issue issue, double lat, double lon) {
        Log.d("IssueController", "Marker déplacé pour " + issue.getTitle() + " vers " + lat + ", " + lon);
        model.setLocation(issue, lat, lon);
    }

    @Override
    public void onMarkerClicked(Issue issue) {
        Log.d("IssueController", "Marker cliqué : " + issue.getTitle());
    }
}
