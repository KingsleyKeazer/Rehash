package com.example.rehash.Fragments.HistoryFragment.HistoryDialog;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rehash.R;

import java.util.List;

public class HistoryDialogRecyclerViewAdapter extends RecyclerView.Adapter<HistoryDialogRecyclerViewAdapter.HistoryViewHolder> {
    private Context context;
    private HistoryDialogSelectListener historyDialogSelectListener;

    private List<HistoryDialogInstanceObject> instanceState;

    public HistoryDialogRecyclerViewAdapter(Context context, HistoryDialogSelectListener historyDialogSelectListener, List<HistoryDialogInstanceObject> instanceState) {
        this.context = context;
        this.historyDialogSelectListener = historyDialogSelectListener;
        this.instanceState = instanceState;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.history_dialog_recyclerview_instance,parent,false);
        return new HistoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        int label = position+1;
        HistoryDialogInstanceObject instance = instanceState.get(position);
        if (instance.isClicked()){
            holder.rehashLayoutInstance.setBackgroundResource(R.drawable.outline_drawable_4);
        }else {
            holder.rehashLayoutInstance.setBackgroundResource(R.drawable.outline_drawable_5);
        }
        holder.rehashNum.setText(String.valueOf(label));
        holder.rehashLayoutInstance.setOnClickListener(v->{
            instance.setClicked(!instance.isClicked());
            notifyItemChanged(position);
            historyDialogSelectListener.InstanceClicked(instanceState.get(position).getRehashChunks(),position);
        });

    }

    @Override
    public int getItemCount() {
        return instanceState.size();
    }

    public class HistoryViewHolder extends RecyclerView.ViewHolder{
        ConstraintLayout rehashLayoutInstance;
        TextView rehashNum;
        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            rehashLayoutInstance = itemView.findViewById(R.id.RehashChunkLayout);
            rehashNum = itemView.findViewById(R.id.RehashChunkText);
        }
    }
}
