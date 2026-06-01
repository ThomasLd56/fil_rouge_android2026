package edu.tleduey.filrouge;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Screen3Fragment extends Fragment {

    private Notifiable notifiable;
    private static final int FRAGMENT_ID = 3;
    private static final String TAG = "Screen3Fragment";

    private EditText editTitle, editDesc, currentTargetEditText;
    private Spinner spinnerStatus;
    private String lastCapturedPhotoPath;

    private final ActivityResultLauncher<Intent> voiceLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty() && currentTargetEditText != null) {
                        currentTargetEditText.setText(matches.get(0));
                    }
                }
            }
    );

    public Screen3Fragment() { }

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
        View view = inflater.inflate(R.layout.fragment_screen3, container, false);
        view.setOnClickListener(v -> {
            if (notifiable != null) {
                notifiable.onClick(FRAGMENT_ID);
            }
        });

        if (savedInstanceState != null) {
            lastCapturedPhotoPath = savedInstanceState.getString("last_photo");
        }

        getChildFragmentManager().beginTransaction()
                .replace(R.id.camera_container, CameraFragment.newInstance(lastCapturedPhotoPath))
                .commit();

        getChildFragmentManager().setFragmentResultListener("photo_result", this, (requestKey, bundle) -> {
            lastCapturedPhotoPath = bundle.getString("path");
        });

        editTitle = view.findViewById(R.id.edit_title);
        editDesc = view.findViewById(R.id.edit_description);
        Button btnValidate = view.findViewById(R.id.btn_validate);
        ImageButton btnVoiceTitle = view.findViewById(R.id.btn_voice_title);
        ImageButton btnVoiceDescription = view.findViewById(R.id.btn_voice_description);
        spinnerStatus = view.findViewById(R.id.spinner_status);
        Switch switchHighway = view.findViewById(R.id.switch_highway);
        TimePicker timePicker = view.findViewById(R.id.time_picker);
        timePicker.setIs24HourView(true);

        ArrayAdapter<Status> statusAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, Status.values());
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        btnVoiceTitle.setOnClickListener(v -> startVoiceRecognition(editTitle));
        btnVoiceDescription.setOnClickListener(v -> startVoiceRecognition(editDesc));

        btnValidate.setOnClickListener(v -> {
            String title = editTitle.getText().toString();
            String desc = editDesc.getText().toString();
            Status selectedStatus = (Status) spinnerStatus.getSelectedItem();

            int hour = timePicker.getHour();
            int minute = timePicker.getMinute();
            String timeString = String.format(Locale.FRANCE, "%02dh%02d", hour, minute);

            if (!title.isEmpty() && !desc.isEmpty()) {
                AccidentFactory factory;
                if (switchHighway.isChecked()) {
                    factory = new HighwayFactory();
                } else {
                    factory = new UrbanFactory();
                }

                Issue newIssue = factory.createIssue(title, desc, selectedStatus, timeString);
                newIssue.setPicture(lastCapturedPhotoPath);

                if (getArguments() != null && getArguments().containsKey("lat")) {
                    newIssue.setLatitude(getArguments().getDouble("lat"));
                    newIssue.setLongitude(getArguments().getDouble("lon"));
                }

                if (notifiable != null) {
                    notifiable.onDataChange(FRAGMENT_ID, newIssue, 3, newIssue.getSafetyProtocol());
                    resetForm(editTitle, editDesc, spinnerStatus, timePicker);
                    lastCapturedPhotoPath = null;
                    Toast.makeText(getContext(), "Incident ajoute !", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("last_photo", lastCapturedPhotoPath);
    }

    private void startVoiceRecognition(EditText target) {
        currentTargetEditText = target;
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Parlez pour remplir le champ...");

        try {
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            Log.e(TAG, "Reconnaissance vocale non supportee.");
            Toast.makeText(getContext(), "Micro non supporte sur cet appareil.", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm(EditText title, EditText desc, Spinner spinner, TimePicker time) {
        title.setText("");
        desc.setText("");
        spinner.setSelection(0);
        Calendar c = Calendar.getInstance();
        time.setHour(c.get(Calendar.HOUR_OF_DAY));
        time.setMinute(c.get(Calendar.MINUTE));
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) {
            notifiable.onFragmentDisplayed(FRAGMENT_ID);
        }
    }
}
