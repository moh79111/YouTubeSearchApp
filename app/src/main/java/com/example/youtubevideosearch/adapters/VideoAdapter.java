package com.example.youtubevideosearch.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.youtubevideosearch.R;
import com.example.youtubevideosearch.models.VideoItem;
import com.example.youtubevideosearch.utils.DateFormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter that binds one {@link VideoItem} to one CardView row.
 * Thumbnails are loaded and cached with Glide, with a placeholder when loading
 * or when the image cannot be fetched.
 */
public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    /** Callback used when the user taps a video card. */
    public interface OnVideoClickListener {
        void onVideoClick(VideoItem video);
    }

    private final List<VideoItem> videos = new ArrayList<>();
    private final OnVideoClickListener clickListener;

    public VideoAdapter(OnVideoClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setVideos(List<VideoItem> newVideos) {
        int oldSize = videos.size();
        videos.clear();
        if (oldSize > 0) {
            notifyItemRangeRemoved(0, oldSize);
        }
        if (newVideos != null && !newVideos.isEmpty()) {
            videos.addAll(newVideos);
            notifyItemRangeInserted(0, videos.size());
        }
    }

    public void clearVideos() {
        int oldSize = videos.size();
        if (oldSize > 0) {
            videos.clear();
            notifyItemRangeRemoved(0, oldSize);
        }
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem video = videos.get(position);
        holder.bind(video, clickListener);
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView thumbnailImage;
        private final TextView titleText;
        private final TextView channelAndDateText;
        private final TextView descriptionText;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnailImage = itemView.findViewById(R.id.imageThumbnail);
            titleText = itemView.findViewById(R.id.textVideoTitle);
            channelAndDateText = itemView.findViewById(R.id.textChannelAndDate);
            descriptionText = itemView.findViewById(R.id.textVideoDescription);
        }

        void bind(final VideoItem video, final OnVideoClickListener clickListener) {
            // YouTube sometimes returns HTML entities such as &amp; or &#39; in titles.
            String rawTitle = video.getTitle();
            String cleanTitle = rawTitle == null ? "" : HtmlCompat.fromHtml(rawTitle, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim();
            titleText.setText(cleanTitle.isEmpty()
                    ? itemView.getContext().getString(R.string.untitled_video)
                    : cleanTitle);

            String channel = video.getChannelTitle();
            if (channel == null || channel.trim().isEmpty()) {
                channel = itemView.getContext().getString(R.string.unknown_channel);
            }
            String published = DateFormatUtils.formatPublishTime(video.getPublishTime());
            if (published == null) {
                published = itemView.getContext().getString(R.string.unknown_date);
            }
            channelAndDateText.setText(itemView.getContext().getString(
                    R.string.channel_date_format, channel, published));

            // Descriptions often contain newlines; flatten them for a neat 3-line preview.
            String rawDescription = video.getDescription();
            String cleanDescription = rawDescription == null
                    ? ""
                    : HtmlCompat.fromHtml(rawDescription, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                            .replaceAll("\\s+", " ").trim();
            if (cleanDescription.isEmpty()) {
                descriptionText.setText(itemView.getContext().getString(R.string.no_description));
            } else {
                descriptionText.setText(cleanDescription);
            }

            // Glide caches thumbnails in memory and on disk and shows a placeholder on error.
            String thumbnailUrl = video.getThumbnailUrl();
            if (TextUtils.isEmpty(thumbnailUrl)) {
                Glide.with(thumbnailImage.getContext())
                        .clear(thumbnailImage);
                thumbnailImage.setImageResource(R.drawable.thumbnail_placeholder);
            } else {
                Glide.with(thumbnailImage.getContext())
                        .load(thumbnailUrl)
                        .placeholder(R.drawable.thumbnail_placeholder)
                        .error(R.drawable.thumbnail_placeholder)
                        .fallback(R.drawable.thumbnail_placeholder)
                        .centerCrop()
                        .into(thumbnailImage);
            }

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (clickListener != null) {
                        clickListener.onVideoClick(video);
                    }
                }
            });
        }
    }
}
