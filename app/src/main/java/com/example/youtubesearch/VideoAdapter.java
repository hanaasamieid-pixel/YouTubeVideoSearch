package com.example.youtubesearch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoHolder> {
    private final List<Video> videos = new ArrayList<>();

    public void setVideos(List<Video> newVideos) {
        videos.clear();
        videos.addAll(newVideos);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VideoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
        return new VideoHolder(view);
    }

    @Override public void onBindViewHolder(@NonNull VideoHolder h, int position) {
        Video v = videos.get(position);
        h.title.setText(v.title);
        h.description.setText(v.description.isEmpty() ? "No description available" : v.description);
        h.channel.setText("Channel: " + v.channelTitle);
        h.published.setText("Published: " + v.publishedAt);
        Glide.with(h.thumbnail.getContext()).load(v.thumbnailUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image).into(h.thumbnail);
    }

    @Override public int getItemCount() { return videos.size(); }

    static class VideoHolder extends RecyclerView.ViewHolder {
        ImageView thumbnail;
        TextView title, description, channel, published;
        VideoHolder(@NonNull View item) {
            super(item);
            thumbnail = item.findViewById(R.id.videoThumbnail);
            title = item.findViewById(R.id.videoTitle);
            description = item.findViewById(R.id.videoDescription);
            channel = item.findViewById(R.id.channelTitle);
            published = item.findViewById(R.id.publishTime);
        }
    }
}
