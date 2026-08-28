package com.teilenit.teilenit;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class UploadFragment extends Fragment {

    private Spinner contentSpinner;
    private Spinner topicSpinner;
    private EditText subtopicEditText;
    private MaterialButton uploadButton;
    private LinearLayout dropArea;
    private TextView selectedFileTextView;

    private Uri selectedFileUri;

    private FirebaseFirestore firestore;
    private FirebaseStorage firebaseStorage;
    private StorageReference storageReference;

    // ---------------------------------------------------------
    // Fragment creation
    // ---------------------------------------------------------

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View rootView = inflater.inflate(
                R.layout.fragment_upload,
                container,
                false
        );

        // -----------------------------------------------------
        // Firebase
        // -----------------------------------------------------

        firestore = FirebaseFirestore.getInstance();
        firebaseStorage = FirebaseStorage.getInstance();
        storageReference = firebaseStorage.getReference();

        // -----------------------------------------------------
        // Views
        // -----------------------------------------------------

        contentSpinner = rootView.findViewById(R.id.contentspinner);
        topicSpinner = rootView.findViewById(R.id.topicspinner);
        subtopicEditText = rootView.findViewById(R.id.multilineinput);
        uploadButton = rootView.findViewById(R.id.uploadbutton);
        selectedFileTextView = rootView.findViewById(R.id.selectedFiletextView);
        dropArea = rootView.findViewById(R.id.droparea);

        // -----------------------------------------------------
        // Spinner data
        // -----------------------------------------------------

        String[] contentArray = {
                "",
                "AI",
                "Algorithms",
                "AngularJS",
                "C",
                "CSharp",
                "Cpp",
                "CSS3",
                "DataStructures",
                "Fortran",
                "HTML5",
                "Java",
                "Javascript",
                "Kotlin",
                "ML",
                "MobileComputing",
                "NodeJS",
                "OperatingSystems",
                "Perl",
                "PHP",
                "Python",
                "R",
                "ReactJS",
                "Ruby",
                "Scala",
                "SoftwareEngineering",
                "SQL",
                "Swift",
                "Wolfram",
                "XML"
        };

        String[] topicArray = {
                "",
                "Books",
                "Notes",
                "Projects"
        };

        ArrayAdapter<String> contentAdapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        contentArray
                );

        ArrayAdapter<String> topicAdapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        topicArray
                );

        contentAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        topicAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        contentSpinner.setAdapter(contentAdapter);
        topicSpinner.setAdapter(topicAdapter);

        // -----------------------------------------------------
        // File selection
        // -----------------------------------------------------

        dropArea.setOnClickListener(v -> openFilePicker());

        // -----------------------------------------------------
        // Upload button
        // -----------------------------------------------------

        uploadButton.setOnClickListener(v -> {

            // Check content
            if (!isContentSelected()) {
                showError("Please select content");
                return;
            }

            // Check topic
            if (!isTopicSelected()) {
                showError("Please select topic");
                return;
            }

            // Check subtopic
            if (!isSubtopicEntered()) {
                showError("Please write subtopic");
                return;
            }

            // Check file
            if (selectedFileUri == null) {
                showError("Please choose a file");
                return;
            }

            // Everything is okay
            uploadFile(selectedFileUri);
        });

        return rootView;
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private boolean isContentSelected() {

        if (contentSpinner.getSelectedItem() == null) {
            return false;
        }

        return !contentSpinner
                .getSelectedItem()
                .toString()
                .trim()
                .isEmpty();
    }

    private boolean isTopicSelected() {

        if (topicSpinner.getSelectedItem() == null) {
            return false;
        }

        return !topicSpinner
                .getSelectedItem()
                .toString()
                .trim()
                .isEmpty();
    }

    private boolean isSubtopicEntered() {

        return !subtopicEditText
                .getText()
                .toString()
                .trim()
                .isEmpty();
    }

    // =========================================================
    // FILE PICKER
    // =========================================================

    private void openFilePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);

        // Allow all document/file types.
        // Firebase Storage can store them.
        intent.setType("*/*");

        filePickerLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == Activity.RESULT_OK
                                && result.getData() != null) {

                            Uri uri = result.getData().getData();

                            if (uri != null) {

                                selectedFileUri = uri;

                                // Keep permission for this URI
                                try {

                                    requireContext()
                                            .getContentResolver()
                                            .takePersistableUriPermission(
                                                    uri,
                                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            );

                                } catch (Exception ignored) {
                                    // Some document providers do not support
                                    // persistable permissions.
                                }

                                String fileName = getFileName(uri);

                                selectedFileTextView.setText(
                                        "Selected File: " + fileName
                                );

                                Toast.makeText(
                                        requireContext(),
                                        "File selected",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                showError("Unable to get selected file");
                            }

                        } else {

                            showError("File selection was cancelled");
                        }
                    }
            );

    // =========================================================
    // GET FILE NAME
    // =========================================================

    private String getFileName(Uri uri) {

        String result = null;

        if (uri == null) {
            return "unknown_file";
        }

        if ("content".equals(uri.getScheme())) {

            Cursor cursor = null;

            try {

                cursor = requireActivity()
                        .getContentResolver()
                        .query(
                                uri,
                                null,
                                null,
                                null,
                                null
                        );

                if (cursor != null && cursor.moveToFirst()) {

                    int nameIndex =
                            cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

                    if (nameIndex >= 0) {

                        result = cursor.getString(nameIndex);
                    }
                }

            } catch (Exception e) {

                e.printStackTrace();

            } finally {

                if (cursor != null) {
                    cursor.close();
                }
            }
        }

        if (result == null || result.trim().isEmpty()) {

            result = uri.getLastPathSegment();
        }

        if (result == null || result.trim().isEmpty()) {

            result = "uploaded_file";
        }

        return result;
    }

    // =========================================================
    // UPLOAD FILE
    // =========================================================

    private void uploadFile(Uri fileUri) {

        if (fileUri == null) {

            showError("No file selected");
            return;
        }

        String content =
                contentSpinner
                        .getSelectedItem()
                        .toString()
                        .trim();

        String topic =
                topicSpinner
                        .getSelectedItem()
                        .toString()
                        .trim();

        String subtopic =
                subtopicEditText
                        .getText()
                        .toString()
                        .trim();

        String originalFileName = getFileName(fileUri);

        // -----------------------------------------------------
        // Create a unique file name
        // -----------------------------------------------------

        String uniqueFileName =
                System.currentTimeMillis()
                        + "_"
                        + originalFileName;

        // -----------------------------------------------------
        // Firebase Storage path
        // -----------------------------------------------------

        String filePath =
                topic
                        + "/"
                        + content
                        + "/"
                        + uniqueFileName;

        StorageReference fileRef =
                storageReference.child(filePath);

        // -----------------------------------------------------
        // Disable button while uploading
        // -----------------------------------------------------

        uploadButton.setEnabled(false);
        uploadButton.setText("Uploading...");

        Toast.makeText(
                requireContext(),
                "Uploading file...",
                Toast.LENGTH_SHORT
        ).show();

        // -----------------------------------------------------
        // Start upload
        // -----------------------------------------------------

        UploadTask uploadTask =
                fileRef.putFile(fileUri);

        // -----------------------------------------------------
        // Upload progress
        // -----------------------------------------------------

        uploadTask.addOnProgressListener(snapshot -> {

            long bytesTransferred =
                    snapshot.getBytesTransferred();

            long totalBytes =
                    snapshot.getTotalByteCount();

            if (totalBytes > 0) {

                int progress =
                        (int) ((bytesTransferred * 100) / totalBytes);

                uploadButton.setText(
                        "Uploading " + progress + "%"
                );
            }
        });

        // -----------------------------------------------------
        // Upload successful
        // -----------------------------------------------------

        uploadTask.addOnSuccessListener(taskSnapshot -> {

            Toast.makeText(
                    requireContext(),
                    "File uploaded to Storage",
                    Toast.LENGTH_SHORT
            ).show();

            // Get download URL
            fileRef.getDownloadUrl()
                    .addOnSuccessListener(downloadUri -> {

                        String downloadUrl =
                                downloadUri.toString();

                        // Save metadata
                        storeFileMetadata(
                                downloadUrl,
                                content,
                                topic,
                                subtopic,
                                originalFileName,
                                filePath
                        );

                    })
                    .addOnFailureListener(e -> {

                        resetUploadButton();

                        showError(
                                "Could not get download URL: "
                                        + e.getMessage()
                        );
                    });

        });

        // -----------------------------------------------------
        // Upload failed
        // -----------------------------------------------------

        uploadTask.addOnFailureListener(e -> {

            resetUploadButton();

            e.printStackTrace();

            showError(
                    "Upload failed: "
                            + e.getMessage()
            );
        });

        // -----------------------------------------------------
        // Upload cancelled
        // -----------------------------------------------------

        uploadTask.addOnCanceledListener(() -> {

            resetUploadButton();

            showError("Upload cancelled");
        });
    }

    // =========================================================
    // STORE FILE METADATA IN FIRESTORE
    // =========================================================

    private void storeFileMetadata(
            String downloadUrl,
            String content,
            String topic,
            String subtopic,
            String fileName,
            String filePath) {

        Map<String, Object> fileData =
                new HashMap<>();

        fileData.put("content", content);
        fileData.put("topic", topic);
        fileData.put("subtopic", subtopic);
        fileData.put("fileName", fileName);
        fileData.put("filePath", filePath);
        fileData.put("downloadUrl", downloadUrl);
        fileData.put(
                "uploadedAt",
                System.currentTimeMillis()
        );

        firestore
                .collection("upload_files")
                .add(fileData)
                .addOnSuccessListener(documentReference -> {

                    resetUploadButton();

                    Toast.makeText(
                            requireContext(),
                            "File uploaded successfully!",
                            Toast.LENGTH_LONG
                    ).show();

                    // Clear selected file
                    selectedFileUri = null;

                    selectedFileTextView.setText(
                            "No file selected"
                    );

                    // Clear subtopic
                    subtopicEditText.setText("");

                })
                .addOnFailureListener(e -> {

                    resetUploadButton();

                    showError(
                            "File uploaded, but metadata could not be saved: "
                                    + e.getMessage()
                    );
                });
    }

    // =========================================================
    // RESET BUTTON
    // =========================================================

    private void resetUploadButton() {

        if (uploadButton != null) {

            uploadButton.setEnabled(true);

            uploadButton.setText("Upload");
        }
    }

    // =========================================================
    // ERROR MESSAGE
    // =========================================================

    private void showError(String message) {

        if (!isAdded()) {
            return;
        }

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}

