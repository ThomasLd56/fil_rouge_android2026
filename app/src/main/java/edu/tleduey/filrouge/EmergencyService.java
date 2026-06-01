package edu.tleduey.filrouge;

import android.util.Log;

public class EmergencyService implements IssueObserver {
    private static EmergencyService instance;

    private EmergencyService() {}

    public static synchronized EmergencyService getInstance() {
        if (instance == null) {
            instance = new EmergencyService();
        }
        return instance;
    }

    @Override
    public void onStatusChanged(Issue issue) {
        Log.d("EmergencyService", "Réaction au statut : " + issue.getTitle() + " est " + issue.getStatus());

        if (issue.getStatus() == Status.CONFIRMED) {
            Log.e("EmergencyService", "DÉPLOIEMENT : Incident confirmé !");
        }
    }

    @Override
    public void onPriorityChanged(Issue issue) {
        Log.d("EmergencyService", "Réaction à la priorité : " + issue.getPriority());
    }
}
