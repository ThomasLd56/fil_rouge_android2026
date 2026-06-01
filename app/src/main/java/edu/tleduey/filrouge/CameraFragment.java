package edu.tleduey.filrouge;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.IOException;

public class CameraFragment extends Fragment {
    private static final String PICTURE_TAKEN = "isPictureTaken";
    private static final String FIRST_LAUNCH = "isFirstLaunchChecked";
    private static final String PHOTOFILE_PATH = "photoFilePath";
    private final String TAG = "CameraFragment";
    
    private ImageView picture;
    private boolean isPictureTaken = true;
    private boolean isFirstLaunchChecked = false;

    private File photoFile;
    private String pictureName;
    private Picturable picturable;

    public CameraFragment() {
    }

    public static CameraFragment newInstance(String existingPhotoPath) {
        CameraFragment fragment = new CameraFragment();
        Bundle args = new Bundle();
        args.putString("photo_path", existingPhotoPath);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            isPictureTaken = savedInstanceState.getBoolean(PICTURE_TAKEN, false);
            isFirstLaunchChecked = savedInstanceState.getBoolean(FIRST_LAUNCH, false);
            String filePath = savedInstanceState.getString(PHOTOFILE_PATH);
            if (filePath != null) {
                if (filePath.startsWith("content://")) {
                    pictureName = filePath;
                } else {
                    photoFile = new File(filePath);
                }
            }
        }

        getParentFragmentManager().setFragmentResultListener(getString(R.string.picture_channel), this, (requestKey, result) -> {
            pictureName = result.getString(getString(R.string.PICTURE_PRAM_NAME));
            Log.d(TAG, "pictureName reçu via FragmentResult API : " + pictureName);

            if (pictureName != null && !pictureName.isEmpty() && picture != null) {
                displayPicture(pictureName);
            }
        });
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Picturable) {
            picturable = (Picturable) context;
        } else {
            throw new AssertionError("Classe " + context.getClass().getName() + " ne met pas en œuvre Picturable.");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View layout = inflater.inflate(R.layout.fragment_camera, container, false);
        picture = layout.findViewById(R.id.picture);

        if (savedInstanceState == null && getArguments() != null) {
            String path = getArguments().getString("photo_path");
            if (path != null && !path.isEmpty()) {
                displayPicture(path);
            } else {
                isPictureTaken = false;
            }
        }

        if (savedInstanceState != null && isPictureTaken) {
            if (pictureName != null) {
                displayPicture(pictureName);
            } else if (photoFile != null && photoFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                picture.setImageBitmap(bitmap);
            }
        }

        layout.findViewById(R.id.takePicture).setOnClickListener( click -> {
            isFirstLaunchChecked = false;
            isPictureTaken = false;
            tryToTakePicture();
        } );

        layout.findViewById(R.id.choosePicture).setOnClickListener(click -> {
            tryToChoosePicture();
        });
        return layout;
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    private void tryToTakePicture(){
        if (!isFirstLaunchChecked && !isPictureTaken) {
            isFirstLaunchChecked = true;
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                takePicture();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        }
    }

    private void takePicture() {
        try {
            photoFile = File.createTempFile("IMG_", ".jpg", requireContext().getCacheDir());
            Uri photoUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    photoFile
            );
            takePictureLauncher.launch(photoUri);
        } catch (IOException e) {
            Log.e(TAG, "Erreur lors de la création du fichier photo", e);
        }
    }

    private void tryToChoosePicture() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            choosePictureLauncher.launch("image/*");
        } else {
            requestGalleryPermissionLauncher.launch(permission);
        }
    }

    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), success -> {
                if (success && photoFile != null && photoFile.exists()) {
                    isPictureTaken = true;
                    Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                    picture.setImageBitmap(bitmap);
                    picturable.onPictureTaken(photoFile.getAbsolutePath());

                    Bundle result = new Bundle();
                    result.putString("path", photoFile.getAbsolutePath());
                    getParentFragmentManager().setFragmentResult("photo_result", result);
                }
            });

    private final ActivityResultLauncher<String> choosePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String uriString = uri.toString();
                    isPictureTaken = true;
                    pictureName = uriString;
                    Picasso.get().load(uri).into(picture);
                    picturable.onPictureTaken(uriString);

                    Bundle result = new Bundle();
                    result.putString("path", uriString);
                    getParentFragmentManager().setFragmentResult("photo_result", result);
                }
            });

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(PICTURE_TAKEN, isPictureTaken);
        outState.putBoolean(FIRST_LAUNCH, isFirstLaunchChecked);
        if (photoFile != null) {
            outState.putString(PHOTOFILE_PATH, photoFile.getAbsolutePath());
        } else if (pictureName != null) {
            outState.putString(PHOTOFILE_PATH, pictureName);
        }
    }

    private ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    takePicture();
                } else {
                    explainPermission();
                }
            });

    private ActivityResultLauncher<String> requestGalleryPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    choosePictureLauncher.launch("image/*");
                }
            });

    private void explainPermission(){
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Permissions");
        builder.setMessage("L'accès à la caméra est nécessaire pour prendre des photos.");
        builder.setPositiveButton("OK", (dialog, which) -> {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void displayPicture(String path) {
        if (path.startsWith("android.resource://")) {
            Picasso.get().load(Uri.parse(path)).into(picture);
            isPictureTaken = true;
            pictureName = path;
            return;
        }

        if (path.startsWith("content://")) {
            Picasso.get().load(Uri.parse(path)).into(picture);
            isPictureTaken = true;
            pictureName = path;
            return;
        }

        File file = new File(path);
        if (file.exists()) {
            Picasso.get().load(file).into(picture);
            isPictureTaken = true;
            photoFile = file;
        } else {
            isPictureTaken = false;
        }
    }
}
