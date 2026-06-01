package edu.tleduey.filrouge;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class Screen4Fragment extends Fragment {

    private static final String TAG = "Screen4Fragment";
    private static final int FRAGMENT_ID = 4;
    private Notifiable notifiable;

    public Screen4Fragment() {
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) {
            notifiable = (Notifiable) context;
        } else {
            throw new AssertionError("L'activite doit implementer Notifiable");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_screen4, container, false);
        view.setOnClickListener(v -> {
            if (notifiable != null) {
                notifiable.onClick(FRAGMENT_ID);
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView txtTitle = view.findViewById(R.id.titleText);
        TextView txtDetail = view.findViewById(R.id.textViewDetail);
        TextView txtProtocol = view.findViewById(R.id.detail_protocol);
        Button myButton = view.findViewById(R.id.myButton);

        if (getArguments() != null) {
            Issue issue = getArguments().getParcelable("MA_DONNEE");

            if (issue != null) {
                String statusName = issue.getStatus().name();
                String heure = (issue.getTime() != null && !issue.getTime().isEmpty()) ? issue.getTime() : "--h--";

                txtTitle.setText(issue.getTitle());

                String fullInfo = "Heure : " + heure +
                        "\nStatut de l'accident : " + statusName +
                        "\n\nDescription : \n" + issue.getDescription();

                txtDetail.setText(fullInfo);
                txtProtocol.setText(issue.getSafetyProtocol());

                getChildFragmentManager().beginTransaction()
                        .replace(R.id.camera_container_detail, CameraFragment.newInstance(issue.getPicture()))
                        .commit();

                if (issue.getPicture() != null) {
                    Bundle result = new Bundle();
                    result.putString(getString(R.string.PICTURE_PRAM_NAME), issue.getPicture());
                    getChildFragmentManager().setFragmentResult(getString(R.string.picture_channel), result);
                }
            }
        }

        myButton.setOnClickListener(v -> {
            Log.d(TAG, "Bouton clique");
            if (notifiable != null) {
                notifiable.onClick(FRAGMENT_ID);
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) {
            notifiable.onFragmentDisplayed(FRAGMENT_ID);
        }
    }
}
