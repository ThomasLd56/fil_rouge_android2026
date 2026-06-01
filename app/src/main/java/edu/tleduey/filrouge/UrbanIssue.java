package edu.tleduey.filrouge;

import android.os.Parcel;

public class UrbanIssue extends Issue {
    private String safetyProtocol = "URBAIN : Allumez vos warnings et securisez la zone.";

    public UrbanIssue(String id, String title, String description, String time, Priority priority, Status status) {
        super(id, title, description, time, priority, status);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    protected UrbanIssue(Parcel in) {
        super(in);
    }

    @Override
    public String getSafetyProtocol() {
        return safetyProtocol;
    }

    public static final Creator<UrbanIssue> CREATOR = new Creator<UrbanIssue>() {
        @Override
        public UrbanIssue createFromParcel(Parcel in) {
            return new UrbanIssue(in);
        }

        @Override
        public UrbanIssue[] newArray(int size) {
            return new UrbanIssue[size];
        }
    };
}
