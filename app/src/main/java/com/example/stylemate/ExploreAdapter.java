package com.example.stylemate;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ExploreAdapter extends RecyclerView.Adapter<ExploreAdapter.ExploreViewHolder> {

    private final List<ExploreItem> items = new ArrayList<>();

    public ExploreAdapter(List<ExploreItem> initialItems) {
        items.addAll(initialItems);
    }

    public void updateItems(List<ExploreItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExploreViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_explore, parent, false);

        return new ExploreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ExploreViewHolder holder, int position) {

        ExploreItem item = items.get(position);

        holder.title.setText(item.title);
        holder.category.setText(item.category.toUpperCase());
        holder.description.setText(item.description);

        holder.image.setImageResource(item.imageResId);

        // Open complete image preview on image click
        holder.image.setOnClickListener(view ->
                showImagePreview(view, item)
        );

        // Show item details on card click
        holder.card.setOnClickListener(view -> {

            new AlertDialog.Builder(view.getContext())
                    .setTitle(item.title)
                    .setMessage(
                            item.description
                                    + "\n\nCategory: "
                                    + item.category
                    )
                    .setPositiveButton("Close", null)
                    .show();
        });
    }

    private void showImagePreview(View anchor, ExploreItem item) {

        Dialog dialog = new Dialog(anchor.getContext());

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout container = new FrameLayout(anchor.getContext());

        container.setBackgroundColor(Color.rgb(248, 245, 240));

        ImageView previewImage = new ImageView(anchor.getContext());

        FrameLayout.LayoutParams imageParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );

        int margin = (int) (20 *
                anchor.getResources().getDisplayMetrics().density);

        imageParams.setMargins(margin, margin, margin, margin);

        previewImage.setLayoutParams(imageParams);
        previewImage.setImageResource(item.imageResId);
        previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewImage.setAdjustViewBounds(true);

        container.addView(previewImage);

        TextView closeButton = new TextView(anchor.getContext());

        closeButton.setText("×");
        closeButton.setTextSize(30);
        closeButton.setTextColor(Color.rgb(107, 81, 67));
        closeButton.setGravity(Gravity.CENTER);
        closeButton.setBackgroundColor(Color.WHITE);
        closeButton.setElevation(8);

        FrameLayout.LayoutParams closeParams =
                new FrameLayout.LayoutParams(
                        (int) (44 * anchor.getResources()
                                .getDisplayMetrics().density),
                        (int) (44 * anchor.getResources()
                                .getDisplayMetrics().density),
                        Gravity.TOP | Gravity.END
                );

        closeParams.setMargins(12, 12, 12, 12);

        closeButton.setLayoutParams(closeParams);

        closeButton.setOnClickListener(v -> dialog.dismiss());

        container.addView(closeButton);

        dialog.setContentView(container);

        Window window = dialog.getWindow();

        if (window != null) {
            window.setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
        }

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ExploreViewHolder extends RecyclerView.ViewHolder {

        CardView card;
        ImageView image;
        TextView title;
        TextView category;
        TextView description;

        ExploreViewHolder(@NonNull View itemView) {
            super(itemView);

            card = itemView.findViewById(R.id.explore_card);
            image = itemView.findViewById(R.id.iv_explore_image);

            title = itemView.findViewById(
                    R.id.tv_explore_item_title
            );

            category = itemView.findViewById(
                    R.id.tv_explore_item_category
            );

            description = itemView.findViewById(
                    R.id.tv_explore_item_description
            );
        }
    }

    public static class ExploreItem {

        String title;
        String category;
        String description;
        int imageResId;

        public ExploreItem(
                String title,
                String category,
                String description,
                int imageResId) {

            this.title = title;
            this.category = category;
            this.description = description;
            this.imageResId = imageResId;
        }
    }
}
