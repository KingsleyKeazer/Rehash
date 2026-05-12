package com.example.rehash.Fragments.HistoryFragment.HistoryRecyclerView;

import android.content.Context;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.rehash.R;

import java.net.URI;
import java.util.List;

public class HistoryRecyclerViewAdapter extends RecyclerView.Adapter<HistoryRecyclerViewAdapter.HistoryViewHolder> {
    private Context context;
    private List<HistoryObject> HistoryInstances;
    private HistorySelectListener historySelectListener;
    private boolean layoutManager = true;
    private Uri DisplayUri;

    public HistoryRecyclerViewAdapter(Context context, List<HistoryObject> historyInstances, HistorySelectListener historySelectListener, boolean layoutManager) {
        this.context = context;
        HistoryInstances = historyInstances;
        this.historySelectListener = historySelectListener;
        this.layoutManager = layoutManager;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = null;
        if (layoutManager){
             v = LayoutInflater.from(context).inflate(R.layout.history_recyclerview_instance,parent,false);
        }else {
             v = LayoutInflater.from(context).inflate(R.layout.home_recyclerview_instance,parent,false);
        }
        return new HistoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.historyInstanceLayout.setOnClickListener(v->{
            historySelectListener.InstanceCicked(HistoryInstances.get(position).getHistoryRehashKey());
        });
        Log.d("IMG", "onBindViewHolder: "+HistoryInstances.get(position).getHistoryType());
        if (layoutManager){
            if (HistoryInstances.get(position).getHistoryType().equals("IMG")||HistoryInstances.get(position).getHistoryType().equals("TXTIMG")){
                DisplayUri = Uri.parse("content://media" + HistoryInstances.get(position).getHistoryImage().toString());
                holder.historyDisplayImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
                holder.historyDisplayImage.setImageTintList(null);
                Glide.with(context).load(DisplayUri).thumbnail(0.25f).into(holder.historyDisplayImage);
            }else {
                holder.historyDisplayImage.setScaleType(ImageView.ScaleType.CENTER);
                holder.historyDisplayImage.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context,R.color.lighrGray)));
                Glide.with(context).load(R.drawable.txt_document).thumbnail(0.25f).into(holder.historyDisplayImage);
            }
            holder.historyFileName.setText(HistoryInstances.get(position).getHistoryName());
            holder.historyRehashKey.setText(HistoryInstances.get(position).getHistoryRehashKey());
            holder.historyCharPerPar.setText(HistoryInstances.get(position).getHistoryCharPerPartition());
            holder.historyTimestamp.setText(HistoryInstances.get(position).getHistoryTimestamp().toString());
        }else {
            if (HistoryInstances.get(position).getHistoryType().equals("IMG")||HistoryInstances.get(position).getHistoryType().equals("TXTIMG")){
                DisplayUri = Uri.parse("content://media" + HistoryInstances.get(position).getHistoryImage().toString());
                holder.historyDisplayImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
                holder.historyDisplayImage.setImageTintList(null);
                Glide.with(context).load(DisplayUri).thumbnail(0.25f).into(holder.historyDisplayImage);
            }else {
                holder.historyDisplayImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
                holder.historyDisplayImage.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context,R.color.lighrGray)));
                Glide.with(context).load(R.drawable.txt_document).thumbnail(0.25f).into(holder.historyDisplayImage);
            }
            holder.historyInstanceLayout.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
            holder.historyInstanceLayout.requestLayout();
            holder.historyInstanceLayout.setBackground(ContextCompat.getDrawable(context,R.color.darkGray));
            holder.historyFileName.setText(HistoryInstances.get(position).getHistoryName());
            holder.historyCharPerPar.setText(HistoryInstances.get(position).getHistoryCharPerPartition());
        }
    }

    @Override
    public int getItemCount() {
        return HistoryInstances.size();
    }

    public class HistoryViewHolder extends RecyclerView.ViewHolder {
        CardView historyInstanceLayout;
        ImageView historyDisplayImage;
        TextView historyFileName,historyRehashKey,historyCharPerPar,historyTimestamp;
        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            if(layoutManager){
                historyInstanceLayout = itemView.findViewById(R.id.historyInstanceLayout);
                historyDisplayImage = itemView.findViewById(R.id.historyDisplayImg);
                historyFileName = itemView.findViewById(R.id.historyFileName);
                historyRehashKey = itemView.findViewById(R.id.historyRehashKey);
                historyCharPerPar = itemView.findViewById(R.id.historyCharPerPar);
                historyTimestamp = itemView.findViewById(R.id.historyTimestamp);
            }else {
                historyInstanceLayout = itemView.findViewById(R.id.homeInstanceLayout);
                historyDisplayImage = itemView.findViewById(R.id.homeRV_instance_imageView);
                historyFileName = itemView.findViewById(R.id.homeRV_instance_name);
                historyCharPerPar = itemView.findViewById(R.id.homeRV_instance_charsPerPar);
            }

        }
    }

    ;
}
