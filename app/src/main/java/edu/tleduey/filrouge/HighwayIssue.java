package edu.tleduey.filrouge;

import android.os.Parcel;

public class HighwayIssue extends Issue {
    private String safetyProtocol = "AUTOROUTE : Gilet jaune obligatoire, ne restez pas dans le vehicule.";

    public HighwayIssue(String id, String title, String description, String time, Priority priority, Status status) {
        super(id, title, description, time, priority, status);
        this.safetyProtocol = "Baliser a 150m, gilet jaune obligatoire.";
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    protected HighwayIssue(Parcel in) {
        super(in);
    }

    @Override
    public String getSafetyProtocol() {
        return this.safetyProtocol;
    }

    public static final Creator<HighwayIssue> CREATOR = new Creator<HighwayIssue>() {
        @Override
        public HighwayIssue createFromParcel(Parcel in) {
            return new HighwayIssue(in);
        }

        @Override
        public HighwayIssue[] newArray(int size) {
            return new HighwayIssue[size];
        }
    };
}
