package edu.tleduey.filrouge;

import java.util.ArrayList;
import java.util.List;

public class IssueManager implements ModelObservable {
    private List<Issue> issues = new ArrayList<>();
    private List<IssueObserver> observers = new ArrayList<>();

    public IssueManager() {
        AccidentFactory urbanFactory = new UrbanFactory();
        AccidentFactory highwayFactory = new HighwayFactory();

        Issue i1 = urbanFactory.createIssue("Accident Urbain", "Vehicule en panne", Status.REPORTED, "10:30");
        Issue i2 = highwayFactory.createIssue("Gros carton", "Collision multiple", Status.CONFIRMED, "11:45");
        Issue i3 = urbanFactory.createIssue("accident", "accident sur le bord du rond point", Status.ON_SITE, "20h06");
        i3.setLatitude(43.611918);
        i3.setLongitude(7.078054);
        i3.setPicture("android.resource://edu.tleduey.filrouge/drawable/accident_toto");

        issues.add(i1);
        issues.add(i2);
        issues.add(i3);
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public void addIssue(Issue issue) {
        issues.add(issue);
        notifyObservers();
    }

    public void setLocation(Issue issue, double lat, double lon) {
        issue.setLatitude(lat);
        issue.setLongitude(lon);
        notifyObservers();
        issue.notifyObservers();
    }

    @Override
    public void addObserver(IssueObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(IssueObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IssueObserver observer : observers) {
            observer.onStatusChanged(null);
        }
    }
}
