package com.example.garagelog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.garagelog.R;
import com.example.garagelog.viewmodel.VehicleViewModel;

public class VehiclesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_vehicles, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        VehicleViewModel vm = new ViewModelProvider(this).get(VehicleViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvVehicles);
        View tvEmpty = view.findViewById(R.id.tvEmpty);

        VehicleAdapter adapter = new VehicleAdapter(vehicle -> {
            Intent i = new Intent(requireContext(), AddEditVehicleActivity.class);
            i.putExtra(AddEditVehicleActivity.EXTRA_VEHICLE_ID, vehicle.id);
            startActivity(i);
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        vm.getVehicles().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        view.findViewById(R.id.fabAdd).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AddEditVehicleActivity.class)));
    }
}