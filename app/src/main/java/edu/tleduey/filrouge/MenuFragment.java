package edu.tleduey.filrouge;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class MenuFragment extends Fragment {

    private static final String ARG_ACTIVE = "activeIndex";
    private int currentActivatedIndex = 0;
    private Menuable menuable;

    private ImageButton[] buttons = new ImageButton[4];
    private String[] normalImages = {"menu0", "menu1", "menu2", "menu3"};
    private String[] selectedImages = {"menu0_s", "menu1_s", "menu2_s", "menu3_s"};

    public static MenuFragment newInstance(int activeIndex) {
        MenuFragment fragment = new MenuFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ACTIVE, activeIndex);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            currentActivatedIndex = getArguments().getInt(ARG_ACTIVE);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Menuable) {
            menuable = (Menuable) context;
        } else {
            throw new AssertionError("Classe " + context.getClass().getName() + " ne met pas en oeuvre Menuable.");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);

        buttons[0] = view.findViewById(R.id.button1);
        buttons[1] = view.findViewById(R.id.button2);
        buttons[2] = view.findViewById(R.id.button3);
        buttons[3] = view.findViewById(R.id.button4);

        updateMenuImages();

        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            buttons[i].setOnClickListener(v -> {
                if (currentActivatedIndex != index) {
                    currentActivatedIndex = index;
                    updateMenuImages();
                    menuable.onMenuChange(index);
                }
            });
        }

        return view;
    }

    private void updateMenuImages() {
        for (int i = 0; i < buttons.length; i++) {
            String imageName = (i == currentActivatedIndex) ? selectedImages[i] : normalImages[i];
            int resId = getResources().getIdentifier(imageName, "drawable", requireContext().getPackageName());
            buttons[i].setImageResource(resId);
        }
    }

    public void setCurrentActivatedIndex(int index) {
        if (index >= 0 && index < buttons.length) {
            currentActivatedIndex = index;
            updateMenuImages();
        }
    }
}
