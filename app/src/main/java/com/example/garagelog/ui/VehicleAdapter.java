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
import com.example.garagelog.data.Vehicle;

import java.util.Objects;

public class VehicleAdapter extends ListAdapter<Vehicle, VehicleAdapter.VH> {

    public interface OnVehicleClick { void onClick(Vehicle vehicle); }

    private static final DiffUtil.ItemCallback<Vehicle> DIFF = new DiffUtil.ItemCallback<Vehicle>() {
        @Override
        public boolean areItemsTheSame(@NonNull Vehicle a, @NonNull Vehicle b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Vehicle a, @NonNull Vehicle b) {
            return Objects.equals(a.nickname, b.nickname)
                    && Objects.equals(a.type, b.type)
                    && Objects.equals(a.make, b.make)
                    && Objects.equals(a.model, b.model)
                    && a.year == b.year
                    && a.currentMileage == b.currentMileage
                    && Objects.equals(a.insuranceExpiry, b.insuranceExpiry)
                    && Objects.equals(a.licenceExpiry, b.licenceExpiry);
        }
    };

    private final OnVehicleClick listener;

    public VehicleAdapter(OnVehicleClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Vehicle v = getItem(position);
        h.name.setText(v.nickname);

        String detail = ((v.make == null ? "" : v.make) + " " + (v.model == null ? "" : v.model)).trim();
        if (v.year > 0) detail = detail.isEmpty() ? String.valueOf(v.year) : detail + " · " + v.year;
        h.detail.setText(detail);

        h.mileage.setText(h.itemView.getContext().getString(R.string.km_format, v.currentMileage));
        h.itemView.setOnClickListener(x -> listener.onClick(v));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView name, detail, mileage;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvVehicleName);
            detail = itemView.findViewById(R.id.tvVehicleDetail);
            mileage = itemView.findViewById(R.id.tvVehicleMileage);
        }
    }
}