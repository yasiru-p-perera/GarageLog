
package com.example.garagelog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.garagelog.R;
import com.example.garagelog.data.LogType;
import com.example.garagelog.util.MoneyUtils;
import com.example.garagelog.viewmodel.LogViewModel;
import com.google.android.material.chip.Chip;

public class LogFragment extends Fragment {

    private LogViewModel vm;
    private LogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(this).get(LogViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvLog);
        TextView tvEmpty = view.findViewById(R.id.tvLogEmpty);
        TextView tvTotal = view.findViewById(R.id.tvLogTotal);

        adapter = new LogAdapter(entry -> {
            Intent intent = new Intent(requireContext(),
                    AddEditEntryActivity.class);
            intent.putExtra(AddEditEntryActivity.EXTRA_ENTRY_ID, entry.id);
            startActivity(intent);
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        vm.getEntries().observe(getViewLifecycleOwner(), entries -> {
            adapter.submitList(entries);
            tvEmpty.setVisibility(
                    entries == null || entries.isEmpty()
                            ? View.VISIBLE : View.GONE);
        });

        vm.getTotal().observe(getViewLifecycleOwner(), total -> {
            tvTotal.setText(MoneyUtils.format(total == null ? 0 : total));
        });

        setupFilters(view);

        view.findViewById(R.id.fabAddLog).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(),
                    AddEditEntryActivity.class));
        });
    }

    private void setupFilters(View view) {

        Chip all = view.findViewById(R.id.chipAll);
        Chip service = view.findViewById(R.id.chipService);
        Chip repair = view.findViewById(R.id.chipRepair);
        Chip fuel = view.findViewById(R.id.chipFuel);
        Chip other = view.findViewById(R.id.chipOther);

        all.setOnClickListener(v -> vm.setTypeFilter(null));
        service.setOnClickListener(v -> vm.setTypeFilter(LogType.SERVICE));
        repair.setOnClickListener(v -> vm.setTypeFilter(LogType.REPAIR));
        fuel.setOnClickListener(v -> vm.setTypeFilter(LogType.FUEL));
        other.setOnClickListener(v -> vm.setTypeFilter(LogType.OTHER));
    }
}
