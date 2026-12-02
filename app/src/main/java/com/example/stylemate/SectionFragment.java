package com.example.stylemate;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

public class SectionFragment extends Fragment {

    private static final int IMAGE_SIZE = 96;

    private final int CREAM = Color.rgb(248, 245, 240);
    private final int BEIGE = Color.rgb(233, 223, 210);
    private final int DARK_BROWN = Color.rgb(107, 81, 67);
    private final int SOFT_BROWN = Color.rgb(165, 139, 120);
    private final int TEXT_BLACK = Color.rgb(36, 33, 31);
    private final int WHITE = Color.WHITE;

    private ActivityResultLauncher<Void> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;

    private ImageView imagePreview;
    private TextView imagePlaceholder;
    private TextView resultText;
    private TextView confidenceText;
    private TextView statusText;

    private ProgressBar progressBar;
    private Button scanButton;

    private Bitmap selectedBitmap;

    private Interpreter interpreter;
    private JSONArray classNames;

    public static SectionFragment newInstance(String title) {

        SectionFragment fragment = new SectionFragment();

        Bundle args = new Bundle();
        args.putString("title", title);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {

                    if (bitmap != null) {
                        displaySelectedImage(bitmap);
                    }

                }
        );

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {

                    if (uri != null) {
                        loadGalleryImage(uri);
                    }

                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        String title = getArguments() != null
                ? getArguments().getString("title")
                : "StyleMate";

        if ("AI Clothing Scanner".equals(title)) {
            return createScannerScreen();
        }

        TextView textView = new TextView(requireContext());

        textView.setText(title);
        textView.setTextSize(24);
        textView.setTextColor(TEXT_BLACK);
        textView.setGravity(Gravity.CENTER);

        return textView;
    }

    private View createScannerScreen() {

        ScrollView scrollView = new ScrollView(requireContext());

        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(CREAM);
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout mainLayout = new LinearLayout(requireContext());

        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(25), dp(20), dp(30));
        mainLayout.setBackgroundColor(CREAM);

        scrollView.addView(mainLayout);

        // HEADER

        TextView eyebrow = new TextView(requireContext());

        eyebrow.setText("STYLEMATE  /  AI STUDIO");
        eyebrow.setTextSize(11);
        eyebrow.setTextColor(SOFT_BROWN);
        eyebrow.setLetterSpacing(0.15f);
        eyebrow.setTypeface(null, Typeface.BOLD);

        mainLayout.addView(eyebrow);

        TextView heading = new TextView(requireContext());

        heading.setText("AI Outfit Scanner");
        heading.setTextSize(29);
        heading.setTextColor(TEXT_BLACK);
        heading.setTypeface(Typeface.SERIF, Typeface.BOLD);

        LinearLayout.LayoutParams headingParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        headingParams.setMargins(0, dp(8), 0, 0);

        mainLayout.addView(heading, headingParams);

        TextView subtitle = new TextView(requireContext());

        subtitle.setText(
                "Discover your clothing categories with intelligent image recognition."
        );

        subtitle.setTextSize(13);
        subtitle.setTextColor(DARK_BROWN);
        subtitle.setLineSpacing(dp(3), 1f);

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        subtitleParams.setMargins(0, dp(7), 0, dp(23));

        mainLayout.addView(subtitle, subtitleParams);

        // IMAGE SECTION

        TextView imageLabel = createLabel("YOUR OUTFIT IMAGE");

        mainLayout.addView(imageLabel);

        FrameLayout imageCard = new FrameLayout(requireContext());

        imageCard.setBackground(createCardBackground(WHITE));
        imageCard.setClipToOutline(true);

        LinearLayout.LayoutParams imageCardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(260)
                );

        imageCardParams.setMargins(0, dp(10), 0, 0);

        imagePreview = new ImageView(requireContext());

        imagePreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagePreview.setBackgroundColor(WHITE);

        FrameLayout.LayoutParams previewParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );

        previewParams.setMargins(dp(10), dp(10), dp(10), dp(10));

        imageCard.addView(imagePreview, previewParams);

        imagePlaceholder = new TextView(requireContext());

        imagePlaceholder.setText(
                "＋\n\nUpload your outfit photo\n\nChoose a clear image of one clothing item"
        );

        imagePlaceholder.setTextSize(14);
        imagePlaceholder.setTextColor(DARK_BROWN);
        imagePlaceholder.setGravity(Gravity.CENTER);
        imagePlaceholder.setLineSpacing(dp(4), 1f);

        FrameLayout.LayoutParams placeholderParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );

        placeholderParams.setMargins(dp(20), dp(15), dp(20), dp(15));

        imageCard.addView(imagePlaceholder, placeholderParams);

        mainLayout.addView(imageCard, imageCardParams);

        // INSTRUCTIONS

        TextView instruction = new TextView(requireContext());

        instruction.setText(
                "For better recognition, upload one clothing item against a clear background."
        );

        instruction.setTextSize(12);
        instruction.setTextColor(SOFT_BROWN);
        instruction.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams instructionParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        instructionParams.setMargins(0, dp(10), 0, dp(18));

        mainLayout.addView(instruction, instructionParams);

        // CAMERA AND GALLERY

        Button cameraButton = createButton(
                "Take Photo with Camera",
                false
        );

        Button galleryButton = createButton(
                "Choose from Gallery",
                false
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(50)
                );

        buttonParams.setMargins(0, 0, 0, dp(10));

        mainLayout.addView(cameraButton, buttonParams);
        mainLayout.addView(galleryButton, buttonParams);

        // ANALYZE BUTTON

        scanButton = createButton(
                "Analyze with AI",
                true
        );

        LinearLayout.LayoutParams scanParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        scanParams.setMargins(0, dp(7), 0, dp(20));

        mainLayout.addView(scanButton, scanParams);

        // PROGRESS INDICATOR

        progressBar = new ProgressBar(requireContext());

        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.GONE);

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(
                        dp(35),
                        dp(35)
                );

        progressParams.gravity = Gravity.CENTER;
        progressParams.setMargins(0, 0, 0, dp(12));

        mainLayout.addView(progressBar, progressParams);

        // AI RESULT CARD

        LinearLayout resultCard = new LinearLayout(requireContext());

        resultCard.setOrientation(LinearLayout.VERTICAL);
        resultCard.setPadding(dp(20), dp(20), dp(20), dp(20));

        GradientDrawable resultBackground = new GradientDrawable();

        resultBackground.setColor(BEIGE);
        resultBackground.setCornerRadius(dp(22));
        resultBackground.setStroke(dp(1), SOFT_BROWN);

        resultCard.setBackground(resultBackground);
        resultCard.setElevation(dp(3));

        TextView resultHeading = new TextView(requireContext());

        resultHeading.setText("✦  AI ANALYSIS RESULT");
        resultHeading.setTextSize(12);
        resultHeading.setTextColor(DARK_BROWN);
        resultHeading.setTypeface(null, Typeface.BOLD);
        resultHeading.setLetterSpacing(0.12f);

        resultCard.addView(resultHeading);

        TextView categoryLabel = new TextView(requireContext());

        categoryLabel.setText("Detected Category");
        categoryLabel.setTextSize(13);
        categoryLabel.setTextColor(SOFT_BROWN);

        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        labelParams.setMargins(0, dp(20), 0, dp(5));

        resultCard.addView(categoryLabel, labelParams);

        resultText = new TextView(requireContext());

        resultText.setText("Waiting for analysis");
        resultText.setTextSize(25);
        resultText.setTextColor(TEXT_BLACK);
        resultText.setTypeface(Typeface.SERIF, Typeface.BOLD);

        resultCard.addView(resultText);

        View divider = new View(requireContext());

        divider.setBackgroundColor(SOFT_BROWN);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        dividerParams.setMargins(0, dp(17), 0, dp(14));

        resultCard.addView(divider, dividerParams);

        confidenceText = new TextView(requireContext());

        confidenceText.setText("AI Confidence will appear here");
        confidenceText.setTextSize(14);
        confidenceText.setTextColor(DARK_BROWN);

        resultCard.addView(confidenceText);

        statusText = new TextView(requireContext());

        statusText.setText("");
        statusText.setTextSize(12);
        statusText.setTextColor(SOFT_BROWN);

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        statusParams.setMargins(0, dp(12), 0, 0);

        resultCard.addView(statusText, statusParams);

        mainLayout.addView(resultCard);

        // BUTTON ACTIONS

        cameraButton.setOnClickListener(v ->
                cameraLauncher.launch(null)
        );

        galleryButton.setOnClickListener(v ->
                galleryLauncher.launch("image/*")
        );

        scanButton.setOnClickListener(v -> {

            if (selectedBitmap == null) {

                resultText.setText("No image selected");

                confidenceText.setText(
                        "Please capture or upload an image first."
                );

                return;
            }

            classifyImage(selectedBitmap);
        });

        return scrollView;
    }

    private TextView createLabel(String text) {

        TextView label = new TextView(requireContext());

        label.setText(text);
        label.setTextSize(11);
        label.setTextColor(DARK_BROWN);
        label.setTypeface(null, Typeface.BOLD);
        label.setLetterSpacing(0.12f);

        return label;
    }

    private Button createButton(String text, boolean primary) {

        Button button = new Button(requireContext());

        button.setText(text);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);

        button.setTextColor(primary ? WHITE : DARK_BROWN);

        button.setBackground(createButtonBackground(
                primary ? DARK_BROWN : WHITE,
                primary ? DARK_BROWN : BEIGE
        ));

        button.setElevation(dp(2));

        return button;
    }

    private GradientDrawable createCardBackground(int color) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(19));
        drawable.setStroke(dp(1), BEIGE);

        return drawable;
    }

    private GradientDrawable createButtonBackground(
            int color,
            int strokeColor) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(15));

        if (strokeColor != color) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    // DISPLAY SELECTED IMAGE

    private void displaySelectedImage(Bitmap bitmap) {

        selectedBitmap = bitmap;

        imagePreview.setImageBitmap(bitmap);

        imagePlaceholder.setVisibility(View.GONE);

        resultText.setText("Image ready for analysis");

        confidenceText.setText(
                "Press Analyze with AI to identify the clothing category."
        );

        statusText.setText("");

        progressBar.setVisibility(View.GONE);

        scanButton.setEnabled(true);
        scanButton.setText("Analyze with AI");
        scanButton.setAlpha(1f);
    }

    // LOAD GALLERY IMAGE

    private void loadGalleryImage(Uri uri) {

        try {

            InputStream inputStream =
                    requireContext()
                            .getContentResolver()
                            .openInputStream(uri);

            if (inputStream == null) {
                throw new Exception("Unable to open image.");
            }

            Bitmap bitmap;

            try {

                bitmap = BitmapFactory.decodeStream(inputStream);

            } finally {

                inputStream.close();
            }

            if (bitmap != null) {

                displaySelectedImage(bitmap);

            } else {

                resultText.setText("Unable to read image");

                confidenceText.setText(
                        "Please select another image."
                );
            }

        } catch (Exception e) {

            resultText.setText("Image loading failed");

            confidenceText.setText(e.getMessage());
        }
    }

    // AI CLASSIFICATION

    private void classifyImage(Bitmap bitmap) {

        try {

            scanButton.setEnabled(false);
            scanButton.setText("Analyzing...");
            scanButton.setAlpha(0.7f);

            progressBar.setVisibility(View.VISIBLE);

            resultText.setText("Analyzing your outfit...");

            confidenceText.setText(
                    "StyleMate AI is processing your image."
            );

            statusText.setText("");

            // LOAD MODEL AND CLASS NAMES

            if (interpreter == null) {

                interpreter = new Interpreter(loadModelFile());

                InputStream inputStream =
                        requireContext().getAssets()
                                .open("class_names.json");

                byte[] data = new byte[inputStream.available()];

                try {

                    inputStream.read(data);

                } finally {

                    inputStream.close();
                }

                classNames = new JSONArray(new String(data));
            }

            // RESIZE IMAGE

            Bitmap resizedBitmap = Bitmap.createScaledBitmap(
                    bitmap,
                    IMAGE_SIZE,
                    IMAGE_SIZE,
                    true
            );

            // PREPARE INPUT BUFFER

            ByteBuffer inputBuffer = ByteBuffer.allocateDirect(
                    4 * IMAGE_SIZE * IMAGE_SIZE * 3
            );

            inputBuffer.order(ByteOrder.nativeOrder());

            for (int y = 0; y < IMAGE_SIZE; y++) {

                for (int x = 0; x < IMAGE_SIZE; x++) {

                    int pixel = resizedBitmap.getPixel(x, y);

                    inputBuffer.putFloat(Color.red(pixel));
                    inputBuffer.putFloat(Color.green(pixel));
                    inputBuffer.putFloat(Color.blue(pixel));
                }
            }

            // RUN MODEL

            float[][] output = new float[1][classNames.length()];

            inputBuffer.rewind();

            interpreter.run(inputBuffer, output);

            // LOG ALL 13 PREDICTIONS

            Log.d("STYLEMATE_AI", "----- PREDICTION SCORES -----");

            for (int i = 0; i < output[0].length; i++) {

                String className = classNames.getString(i);

                float score = output[0][i];

                Log.d(
                        "STYLEMATE_AI",
                        className + " = " + score
                );
            }

            // FIND HIGHEST PREDICTION

            int bestIndex = 0;

            for (int i = 1; i < output[0].length; i++) {

                if (output[0][i] > output[0][bestIndex]) {

                    bestIndex = i;
                }
            }

            String category = classNames.getString(bestIndex);

            float confidence = output[0][bestIndex] * 100;

            // DISPLAY RESULT

            resultText.setText(category);

            confidenceText.setText(
                    String.format(
                            Locale.US,
                            "AI Confidence: %.2f%%",
                            confidence
                    )
            );

            statusText.setText(
                    "Analysis completed successfully."
            );

            Log.d(
                    "STYLEMATE_AI",
                    "FINAL PREDICTION: " + category
            );

        } catch (Exception e) {

            Log.e(
                    "STYLEMATE_AI",
                    "Classification failed",
                    e
            );

            resultText.setText("Analysis unsuccessful");

            confidenceText.setText(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Please try again."
            );

        } finally {

            progressBar.setVisibility(View.GONE);

            scanButton.setEnabled(true);
            scanButton.setText("Analyze with AI");
            scanButton.setAlpha(1f);
        }
    }

    // LOAD TFLITE MODEL

    private MappedByteBuffer loadModelFile() throws Exception {

        android.content.res.AssetFileDescriptor fileDescriptor =
                requireContext().getAssets().openFd(
                        "stylemate_clothing_classifier.tflite"
                );

        FileInputStream inputStream =
                new FileInputStream(
                        fileDescriptor.getFileDescriptor()
                );

        FileChannel fileChannel = inputStream.getChannel();

        MappedByteBuffer buffer = fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                fileDescriptor.getStartOffset(),
                fileDescriptor.getDeclaredLength()
        );

        inputStream.close();
        fileDescriptor.close();

        return buffer;
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    @Override
    public void onDestroy() {

        if (interpreter != null) {

            interpreter.close();
            interpreter = null;
        }

        super.onDestroy();
    }
}