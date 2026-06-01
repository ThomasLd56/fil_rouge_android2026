package edu.tleduey.filrouge;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class IssueAdapter extends ArrayAdapter<Issue> {
    private int resource;
    private ClickableIssue<Issue> callback;
    private List<Issue> objects;

    public IssueAdapter(Context context, int resource, List<Issue> objects, ClickableIssue<Issue> callback) {
        super(context, resource, objects);
        this.resource = resource;
        this.callback = callback;
        this.objects = objects;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resource, parent, false);
        }

        Issue issue = getItem(position);

        TextView title = convertView.findViewById(R.id.item_title);
        TextView desc = convertView.findViewById(R.id.item_description);
        TextView status = convertView.findViewById(R.id.item_status);
        TextView txtTime = convertView.findViewById(R.id.item_time);

        title.setText(issue.getTitle());
        desc.setText(issue.getDescription());
        status.setText(issue.getStatus().name());
        txtTime.setText(issue.getTime());

        convertView.setOnClickListener(v -> callback.onClickItem(this.objects, position));

        status.setOnClickListener(v -> {
            Status currentStatus = issue.getStatus();
            Status[] statuses = Status.values();
            int nextIndex = (currentStatus.ordinal() + 1) % statuses.length;
            Status nextStatus = statuses[nextIndex];
            callback.onRatingBarChange(position, nextStatus.getRating(), this, this.objects);
        });

        return convertView;
    }
}
