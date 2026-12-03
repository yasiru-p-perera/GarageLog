package com.example.garagelog.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.garagelog.R;

public class DueAdapter extends ListAdapter<DueItem, DueAdapter.VH> {

    private static final DiffUtil.ItemCallback<DueItem> DIFF = new DiffUtil.ItemCallback<DueItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull DueItem a, @NonNull DueItem b) {
            return a.title.equals(b.title);
        }

        @Override
        public boolean areContentsTheSame(@NonNull DueItem a, @NonNull DueItem b) {
            return a.subtitle.equals(b.subtitle) && a.status == b.status;
        }
    };

    public DueAdapter() { super(DIFF); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_due, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        DueItem item = getItem(position);
        h.title.setText(item.title);
        h.subtitle.setText(item.subtitle);
        h.status.setText(item.statusLabelRes);

        int bg;
        int textColor;
        switch (item.status) {
            case VALID:
                bg = R.drawable.chip_valid; textColor = R.color.status_valid; break;
            case EXPIRING:
                bg = R.drawable.chip_expiring; textColor = R.color.amber; break;
            case EXPIRED:
                bg = R.drawable.chip_expired; textColor = R.color.paper; break;
            default:
                bg = R.drawable.chip_not_set; textColor = R.color.ash; break;
        }
        h.status.setBackgroundResource(bg);
        h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), textColor));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, subtitle, status;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvDueTitle);
            subtitle = itemView.findViewById(R.id.tvDueSubtitle);
            status = itemView.findViewById(R.id.tvDueStatus);
        }
    }
}