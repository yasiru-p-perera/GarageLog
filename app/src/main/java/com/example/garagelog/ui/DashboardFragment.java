package com.example.garagelog.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.garagelog.R;
import com.example.garagelog.data.Vehicle;
import com.example.garagelog.util.MoneyUtils;
import com.example.garagelog.viewmodel.DashboardViewModel;
import com.example.garagelog.ui.AddEditEntryActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;

public class DashboardFragment extends Fragment {

    private DashboardViewModel vm;
    private final DueAdapter adapter = new DueAdapter();
    private List<Vehicle> vehicleList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(DashboardViewModel.class);

        View llContent = view.findViewById(R.id.llContent);
        View llEmpty = view.findViewById(R.id.llEmpty);
        TextView tvName = view.findViewById(R.id.tvVehicleName);
        TextView tvDetail = view.findViewById(R.id.tvVehicleDetail);
        TextView tvMileage = view.findViewById(R.id.tvMileage);
        TextView tvEntries = view.findViewById(R.id.tvEntries);
        TextView tvTotal = view.findViewById(R.id.tvTotal);
        TextView tvDueEmpty = view.findViewById(R.id.tvDueEmpty);
        RecyclerView rvDue = view.findViewById(R.id.rvDue);

        rvDue.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDue.setNestedScrollingEnabled(false);
        rvDue.setAdapter(adapter);

        vm.getVehicles().observe(getViewLifecycleOwner(), list -> {
            vehicleList = list;
            vm.ensureActive(list);
            boolean has = !list.isEmpty();
            llContent.setVisibility(has ? View.VISIBLE : View.GONE);
            llEmpty.setVisibility(has ? View.GONE : View.VISIBLE);
        });

        vm.getVehicle().observe(getViewLifecycleOwner(), v -> {
            if (v == null) return;
            tvName.setText(v.nickname);
            String mm = ((v.make == null ? "" : v.make) + " " + (v.model == null ? "" : v.model)).trim();
            if (v.year > 0) mm = mm.isEmpty() ? String.valueOf(v.year) : mm + " · " + v.year;
            tvDetail.setText(mm);
            tvMileage.setText(getString(R.string.km_format, v.currentMileage));
        });

        vm.getEntryCount().observe(getViewLifecycleOwner(), n -> tvEntries.setText(String.valueOf(n)));

        vm.getDueItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            tvDueEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getTotal().observe(getViewLifecycleOwner(),
                cents -> tvTotal.setText(MoneyUtils.format(cents == null ? 0 : cents)));

        view.findViewById(R.id.cardVehicle).setOnClickListener(x -> showVehiclePicker());

        view.findViewById(R.id.btnAddEntry).setOnClickListener(x -> {
            Intent intent = new Intent(requireContext(), AddEditEntryActivity.class);
            startActivity(intent);
        });
        view.findViewById(R.id.btnAddVehicle).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AddEditVehicleActivity.class)));    }

    private void showVehiclePicker() {
        if (vehicleList.size() < 2) return;
        String[] names = new String[vehicleList.size()];
        for (int i = 0; i < names.length; i++) names[i] = vehicleList.get(i).nickname;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dashboard_choose_vehicle)
                .setItems(names, (dialog, which) -> vm.setActive(vehicleList.get(which).id))
                .show();
    }
}