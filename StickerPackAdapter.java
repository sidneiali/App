package com.stickerrestore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.List;

public class StickerPackAdapter extends RecyclerView.Adapter<StickerPackAdapter.ViewHolder> {

    private final Context context;
    private final List<StickerPack> packs;

    public StickerPackAdapter(Context context, List<StickerPack> packs) {
        this.context = context;
        this.packs = packs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sticker_pack, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StickerPack pack = packs.get(position);
        holder.tvName.setText(pack.name);
        holder.tvCount.setText(pack.getSize() + " figurinha(s)");

        if (pack.trayImagePath != null) {
            Glide.with(context)
                    .load(new File(pack.trayImagePath))
                    .into(holder.ivPreview);
        }

        holder.btnInstall.setOnClickListener(v -> {
            StickerInstaller.install(context, pack);
        });
    }

    @Override
    public int getItemCount() { return packs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPreview;
        TextView tvName, tvCount;
        Button btnInstall;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPreview = itemView.findViewById(R.id.ivPreview);
            tvName = itemView.findViewById(R.id.tvName);
            tvCount = itemView.findViewById(R.id.tvCount);
            btnInstall = itemView.findViewById(R.id.btnInstall);
        }
    }
}
