package edu.tleduey.filrouge;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

public abstract class Issue implements IssueObservable, Parcelable {
    private final String id;
    private final String title;
    private final String description;
    private final String time;
    private Priority priority;
    private Status status;
    private String picture;
    private double latitude = 48.8583;
    private double longitude = 2.2944;

    private transient List<IssueObserver> observers = new ArrayList<>();

    public Issue(String id, String title, String description, String time, Priority priority, Status status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.time = time;
        this.priority = priority;
        this.status = status;
    }

    protected Issue(Parcel in) {
        id = in.readString();
        title = in.readString();
        description = in.readString();
        time = in.readString();
        priority = Priority.valueOf(in.readString());
        status = Status.valueOf(in.readString());
        picture = in.readString();
        latitude = in.readDouble();
        longitude = in.readDouble();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(time);
        dest.writeString(priority.name());
        dest.writeString(status.name());
        dest.writeString(picture);
        dest.writeDouble(latitude);
        dest.writeDouble(longitude);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    @Override
    public void addObserver(IssueObserver observer) {
        if (observers == null) observers = new ArrayList<>();
        observers.add(observer);
    }

    @Override
    public void removeObserver(IssueObserver observer) {
        if (observers != null) observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        if (observers != null) {
            for (IssueObserver obs : observers) {
                obs.onStatusChanged(this);
                obs.onPriorityChanged(this);
            }
        }
    }

    public String getTitle() { return title; }
    public Status getStatus() { return status; }
    public Priority getPriority() { return priority; }

    public String getDescription() {
        return description;
    }

    public String getTime() {
        return time;
    }

    public String getSafetyProtocol() {
        return "";
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
        notifyObservers();
    }

    public void setStatus(Status status) {
        this.status = status;
        notifyObservers();
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
        notifyObservers();
    }
}
