package com.example.rehash.Fragments.HomeFragment.HomeRecyclerView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.rehash.R;

import java.util.List;

public class HomeHistoryRecyclerViewAdapter extends RecyclerView.Adapter<HomeHistoryRecyclerViewAdapter.HomeHistoryRecyclerViewViewHolder> {
    private final Context context;
    private final List<HomeHistoryObject> instance;
    private final HomeHistorySelectListener selectListener;

    public HomeHistoryRecyclerViewAdapter(Context context, List<HomeHistoryObject> instance, HomeHistorySelectListener selectListener) {
        this.context = context;
        this.instance = instance;
        this.selectListener = selectListener;
    }

    @NonNull
    @Override
    public HomeHistoryRecyclerViewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.home_recyclerview_instance,parent,false);
        return new HomeHistoryRecyclerViewViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeHistoryRecyclerViewViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.HRVI_layout.setOnClickListener(v ->
                selectListener.InstanceClicked(instance.get(position).getHomeHistoryRehashKey(),position)
        );
        holder.HRVI_name.setText(String.valueOf(instance.get(position).getHomeHistoryName()));
        if (instance.get(position).getHomeHistoryType().equals("IMG")||instance.get(position).getHomeHistoryType().equals("TXTIMG")){
            Uri DisplayUri = Uri.parse("content://media" + instance.get(position).getHomeHistoryImage());
            holder.HRVI_imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            holder.HRVI_imageView.setImageTintList(null);
            Glide.with(context).load(DisplayUri).thumbnail(0.25f).into(holder.HRVI_imageView);
        }else {
            Uri DisplayUri = Uri.parse("content://media" + instance.get(position).getHomeHistoryImage());
            holder.HRVI_imageView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context,R.color.lighrGray)));
            Glide.with(context).load(R.drawable.txt_document).thumbnail(0.5f).into(holder.HRVI_imageView);
        }
        holder.HRVI_charPerPar.setText(instance.get(position).getHomeHistoryPartitionNumber() +" : "+ instance.get(position).getHomeHistoryCharPerPartition());
    }

    @Override
    public int getItemCount() {
        return instance.size();
    }

    public static class HomeHistoryRecyclerViewViewHolder extends RecyclerView.ViewHolder{
        ConstraintLayout HRVI_layout;
        ImageView HRVI_imageView;
        TextView HRVI_name,HRVI_charPerPar;
        public HomeHistoryRecyclerViewViewHolder(@NonNull View itemView)
        {
            super(itemView);
            HRVI_layout = itemView.findViewById(R.id.homeRV_instance_layout);
            HRVI_imageView = itemView.findViewById(R.id.homeRV_instance_imageView);
            HRVI_name = itemView.findViewById(R.id.homeRV_instance_name);
            HRVI_charPerPar = itemView.findViewById(R.id.homeRV_instance_charsPerPar);
        }
    }
}


