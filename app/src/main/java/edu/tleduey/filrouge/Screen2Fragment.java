package edu.tleduey.filrouge;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.List;

public class Screen2Fragment extends Fragment implements ClickableIssue<Issue> {

    private Notifiable notifiable;
    private static final int FRAGMENT_ID = 2;
    private List<Issue> issueList;
    private IssueAdapter adapter;

    public Screen2Fragment() {
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) {
            notifiable = (Notifiable) context;
        } else {
            throw new AssertionError("Classe " + context.getClass().getName() + " ne met pas en oeuvre Notifiable.");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_screen2, container, false);
        view.setOnClickListener(v -> {
            if (notifiable != null) {
                notifiable.onClick(FRAGMENT_ID);
            }
        });

        if (getActivity() instanceof ControlActivity) {
            issueList = ((ControlActivity) getActivity()).getListGlobale();
        }

        ListView listView = view.findViewById(R.id.listView);
        adapter = new IssueAdapter(getContext(), R.layout.item_issue, issueList, this);
        listView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) {
            notifiable.onFragmentDisplayed(FRAGMENT_ID);
        }
    }

    @Override
    public void onClickItem(List<Issue> items, int itemIndex) {
        if (items != null) {
            Issue selected = items.get(itemIndex);
            ((Notifiable) getActivity()).onDataChange(2, selected, 1, null);
        } else {
            Issue selected = issueList.get(itemIndex);
            ((Notifiable) getActivity()).onDataChange(2, selected, 1, null);
        }
    }

    @Override
    public void onRatingBarChange(int itemIndex, float value, IssueAdapter adapter, List<Issue> items) {
        if (issueList != null && itemIndex < issueList.size()) {
            Issue issue = issueList.get(itemIndex);
            Status nouveauStatus = Status.fromRating(value);
            issue.setStatus(nouveauStatus);

            if (notifiable != null) {
                notifiable.onDataChange(2, issue, 2, (int) value);
            }
            adapter.notifyDataSetChanged();
        } else {
            Log.e("Screen2Fragment", "La liste est nulle ou la position est fausse !");
        }
    }
}
