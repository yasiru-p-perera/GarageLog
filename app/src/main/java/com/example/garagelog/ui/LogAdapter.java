
package com.example.garagelog.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.garagelog.R;
import com.example.garagelog.data.LogEntry;
import com.example.garagelog.data.LogType;
import com.example.garagelog.util.MoneyUtils;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class LogAdapter extends ListAdapter<LogEntry, LogAdapter.VH> {

    public interface OnLogClick {
        void onClick(LogEntry entry);
    }

    private static final DiffUtil.ItemCallback<LogEntry> DIFF =
            new DiffUtil.ItemCallback<LogEntry>() {

                @Override
                public boolean areItemsTheSame(
                        @NonNull LogEntry a, @NonNull LogEntry b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull LogEntry a, @NonNull LogEntry b) {

                    return Objects.equals(a.type, b.type)
                            && Objects.equals(a.date, b.date)
                            && a.mileage == b.mileage
                            && a.costCents == b.costCents
                            && Objects.equals(a.title, b.title)
                            && Objects.equals(a.notes, b.notes)
                            && Objects.equals(a.workshop, b.workshop)
                            && Objects.equals(a.nextDueDate, b.nextDueDate)
                            && a.nextDueMileage == b.nextDueMileage;
                }
            };

    private final OnLogClick listener;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public LogAdapter(OnLogClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log, parent, false);

        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        LogEntry entry = getItem(position);

        String title = entry.title == null || entry.title.trim().isEmpty()
                ? "Untitled entry"
                : entry.title;

        h.title.setText(title);

        String type = getTypeLabel(entry.type);

        String date = entry.date == null
                ? ""
                : entry.date.format(DATE_FORMAT);

        h.typeDate.setText(type + " · " + date);

        h.mileage.setText(
                h.itemView.getContext().getString(
                        R.string.km_format, entry.mileage));

        h.cost.setText(MoneyUtils.format(entry.costCents));

        h.itemView.setOnClickListener(v ->
                listener.onClick(entry));
    }

    private String getTypeLabel(String type) {

        if (LogType.SERVICE.equals(type)) return "Service";
        if (LogType.REPAIR.equals(type)) return "Repair";
        if (LogType.FUEL.equals(type)) return "Fuel";
        if (LogType.INSURANCE.equals(type)) return "Insurance";
        if (LogType.PARTS.equals(type)) return "Parts";
        if (LogType.OTHER.equals(type)) return "Other";

        return type;
    }

    static class VH extends RecyclerView.ViewHolder {

        final TextView title;
        final TextView typeDate;
        final TextView mileage;
        final TextView cost;

        VH(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.tvLogTitle);
            typeDate = itemView.findViewById(R.id.tvLogTypeDate);
            mileage = itemView.findViewById(R.id.tvLogMileage);
            cost = itemView.findViewById(R.id.tvLogCost);
        }
    }
}
