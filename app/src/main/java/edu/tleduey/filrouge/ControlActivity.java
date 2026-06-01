package edu.tleduey.filrouge;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class ControlActivity extends AppCompatActivity implements Menuable, Notifiable, Picturable {

    private static final String CHANNEL_ID = "incident_local_channel";
    private static final int NOTIFICATION_ID = 100;

    private ArrayList<Issue> listGlobale = new ArrayList<>();
    private int currentFragmentIndex = 0;
    private Issue lastSelectedIssue;

    private IssueManager issueManager;
    private IssueController issueController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control);

        issueManager = new IssueManager();
        issueController = new IssueController(issueManager);
        listGlobale = (ArrayList<Issue>) issueManager.getIssues();

        Screen1Fragment backgroundMap = new Screen1Fragment();
        backgroundMap.setMVC(issueController, issueManager);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.backgroundMapContainer, backgroundMap)
                .commit();

        int startMenu = getIntent().getIntExtra("startMenu", 0);
        loadMenuFragment(startMenu);
        loadMainFragment(startMenu);
    }

    private void loadMenuFragment(int activeIndex) {
        MenuFragment menuFragment = MenuFragment.newInstance(activeIndex);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.menuFragmentContainer, menuFragment)
                .commit();
    }

    private void loadMainFragment(int fragmentIndex) {
        currentFragmentIndex = fragmentIndex;
        Fragment fragmentToDisplay = null;

        if (fragmentIndex == 0) {
            Fragment overlay = getSupportFragmentManager().findFragmentById(R.id.mainFragmentContainer);
            if (overlay != null) {
                getSupportFragmentManager().beginTransaction().remove(overlay).commit();
            }
            return;
        }

        switch (fragmentIndex) {
            case 1:
                fragmentToDisplay = new Screen2Fragment();
                break;
            case 2:
                fragmentToDisplay = new Screen3Fragment();
                break;
            case 3:
                fragmentToDisplay = new Screen4Fragment();
                if (lastSelectedIssue != null) {
                    Bundle bundle = new Bundle();
                    bundle.putParcelable("MA_DONNEE", lastSelectedIssue);
                    fragmentToDisplay.setArguments(bundle);
                }
                break;
        }

        if (fragmentToDisplay != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.mainFragmentContainer, fragmentToDisplay)
                    .commit();
        }
    }

    @Override
    public void onMenuChange(int index) {
        Log.d("ControlActivity", "Menu selectionne: " + index);
        loadMainFragment(index);
    }

    @Override
    public void onClick(int numFragment) {
        Log.d("ControlActivity", "Click recu depuis fragment: " + numFragment);
        loadMainFragment(0);
        loadMenuFragment(0);
    }

    @Override
    public void onDataChange(int numFragment, Object object, int actionCode, Object argsAction) {
        if (object instanceof Issue) {
            Issue issue = (Issue) object;

            if (actionCode == 1) {
                this.lastSelectedIssue = issue;
                currentFragmentIndex = 3;

                Screen4Fragment detailFrag = new Screen4Fragment();
                Bundle bundle = new Bundle();
                bundle.putParcelable("MA_DONNEE", issue);
                detailFrag.setArguments(bundle);

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.mainFragmentContainer, detailFrag)
                        .commit();
                loadMenuFragment(3);
            } else if (actionCode == 2) {
                int nouvelleNote = (int) argsAction;
                Log.d("TP", "Note mise a jour pour " + issue.getTitle() + " : " + nouvelleNote);
                issueManager.notifyObservers();
            } else if (actionCode == 3) {
                Issue newIssue = (Issue) object;
                Log.d("TP", "Nouvel incident recu : " + newIssue.getTitle());
                issueManager.addIssue(newIssue);
                sendLocalNotification(newIssue);
                this.onDataChange(numFragment, newIssue, 1, null);
            }
        }

        if (actionCode == 10) {
            Bundle coords = (Bundle) argsAction;
            Screen3Fragment formFrag = new Screen3Fragment();
            formFrag.setArguments(coords);

            currentFragmentIndex = 2;
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.mainFragmentContainer, formFrag)
                    .commit();
            loadMenuFragment(2);
        }
    }

    public ArrayList<Issue> getListGlobale() {
        return listGlobale;
    }

    @Override
    public void onFragmentDisplayed(int fragmentId) {
        Log.d("ControlActivity", "Fragment affiche: " + fragmentId);
    }

    @Override
    public void onPictureTaken(String photopath) {
        Log.d("ControlActivity", "Photo capturee: " + photopath);
        if (lastSelectedIssue != null && currentFragmentIndex == 3) {
            lastSelectedIssue.setPicture(photopath);
            issueManager.notifyObservers();
        }
    }

    private void sendLocalNotification(Issue issue) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Incidents",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, ControlActivity.class);
        intent.putExtra("startMenu", 1);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Nouvel accident signale")
                .setContentText(issue.getTitle())
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }
}
