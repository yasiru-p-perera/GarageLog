
package com.example.garagelog.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.garagelog.R;
import com.example.garagelog.data.GarageRepository;
import com.example.garagelog.data.LogEntry;
import com.example.garagelog.data.LogType;
import com.example.garagelog.util.ActiveVehiclePrefs;
import com.example.garagelog.util.MoneyUtils;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditEntryActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "entry_id";

    private static final String STATE_DATE = "entry_date";
    private static final String STATE_NEXT_DATE = "next_due_date";
    private static final long NONE = Long.MIN_VALUE;

    private GarageRepository repo;
    private long vehicleId = -1;
    private long editId = -1;

    private LogEntry loaded;
    private LocalDate entryDate = LocalDate.now();
    private LocalDate nextDueDate;

    private final ExecutorService validationExecutor =
            Executors.newSingleThreadExecutor();

    private MaterialAutoCompleteTextView actType;

    private TextInputEditText etDate, etTitle, etMileage, etCost;
    private TextInputEditText etWorkshop, etNextDate, etNextMileage, etNotes;

    private TextInputLayout tilDate, tilTitle, tilMileage, tilCost;
    private TextInputLayout tilWorkshop, tilNextDate, tilNextMileage;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_edit_entry);

        repo = new GarageRepository(getApplication());
        vehicleId = new ActiveVehiclePrefs(this).get();

        bindViews();
        setupTypeDropdown();

        editId = getIntent().getLongExtra(EXTRA_ENTRY_ID, -1);

        if (savedInstanceState != null) {
            long d = savedInstanceState.getLong(STATE_DATE, NONE);
            long n = savedInstanceState.getLong(STATE_NEXT_DATE, NONE);

            entryDate = d == NONE ? LocalDate.now() : LocalDate.ofEpochDay(d);
            nextDueDate = n == NONE ? null : LocalDate.ofEpochDay(n);
        }

        showDates();

        if (editId != -1) {
            ((TextView) findViewById(R.id.tvTitle))
                    .setText(R.string.entry_edit_title);

            findViewById(R.id.btnDeleteEntry).setVisibility(View.VISIBLE);

            repo.getEntry(editId).observe(this, entry -> {
                if (entry == null || loaded != null) return;

                loaded = entry;
                vehicleId = entry.vehicleId;

                if (savedInstanceState == null) {
                    populate(entry);
                }
            });
        } else {
            if (vehicleId == -1) {
                Toast.makeText(this, "Please add a vehicle first.",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            String[] types = getResources().getStringArray(R.array.entry_types);
            actType.setText(types[0], false);
            updateConditionalFields();
        }

        actType.setOnItemClickListener((parent, view, position, id) ->
                updateConditionalFields());

        etDate.setOnClickListener(v -> pickDate(false));
        etNextDate.setOnClickListener(v -> pickDate(true));

        findViewById(R.id.btnSaveEntry).setOnClickListener(v -> save());
        findViewById(R.id.btnCancelEntry).setOnClickListener(v -> finish());
        findViewById(R.id.btnDeleteEntry).setOnClickListener(v -> confirmDelete());
    }

    private void bindViews() {

        actType = findViewById(R.id.actEntryType);

        etDate = findViewById(R.id.etEntryDate);
        etTitle = findViewById(R.id.etEntryTitle);
        etMileage = findViewById(R.id.etEntryMileage);
        etCost = findViewById(R.id.etEntryCost);
        etWorkshop = findViewById(R.id.etWorkshop);
        etNextDate = findViewById(R.id.etNextDueDate);
        etNextMileage = findViewById(R.id.etNextDueMileage);
        etNotes = findViewById(R.id.etEntryNotes);

        tilDate = findViewById(R.id.tilDate);
        tilTitle = findViewById(R.id.tilEntryTitle);
        tilMileage = findViewById(R.id.tilEntryMileage);
        tilCost = findViewById(R.id.tilEntryCost);
        tilWorkshop = findViewById(R.id.tilWorkshop);
        tilNextDate = findViewById(R.id.tilNextDueDate);
        tilNextMileage = findViewById(R.id.tilNextDueMileage);
    }

    private void setupTypeDropdown() {
        String[] types = getResources().getStringArray(R.array.entry_types);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                types
        );

        actType.setAdapter(adapter);
    }

    private void populate(LogEntry entry) {

        actType.setText(labelForType(entry.type), false);

        entryDate = entry.date;
        nextDueDate = entry.nextDueDate;

        etTitle.setText(entry.title);
        etMileage.setText(String.valueOf(entry.mileage));
        etCost.setText(MoneyUtils.format(entry.costCents));

        etWorkshop.setText(entry.workshop);
        etNextMileage.setText(entry.nextDueMileage > 0
                ? String.valueOf(entry.nextDueMileage) : "");

        etNotes.setText(entry.notes);

        showDates();
        updateConditionalFields();
    }

    private void updateConditionalFields() {

        String type = selectedType();

        boolean workshopRequired =
                LogType.SERVICE.equals(type) ||
                        LogType.REPAIR.equals(type);

        boolean service = LogType.SERVICE.equals(type);

        tilWorkshop.setVisibility(
                workshopRequired ? View.VISIBLE : View.GONE);

        tilNextDate.setVisibility(
                service ? View.VISIBLE : View.GONE);

        tilNextMileage.setVisibility(
                service ? View.VISIBLE : View.GONE);
    }

    private String selectedType() {

        String label = actType.getText() == null
                ? "Service"
                : actType.getText().toString();

        switch (label) {
            case "Repair": return LogType.REPAIR;
            case "Fuel": return LogType.FUEL;
            case "Insurance": return LogType.INSURANCE;
            case "Parts": return LogType.PARTS;
            case "Other": return LogType.OTHER;
            default: return LogType.SERVICE;
        }
    }

    private String labelForType(String type) {

        if (LogType.REPAIR.equals(type)) return "Repair";
        if (LogType.FUEL.equals(type)) return "Fuel";
        if (LogType.INSURANCE.equals(type)) return "Insurance";
        if (LogType.PARTS.equals(type)) return "Parts";
        if (LogType.OTHER.equals(type)) return "Other";

        return "Service";
    }

    private void showDates() {

        etDate.setText(format(entryDate));

        etNextDate.setText(
                nextDueDate == null ? "" : format(nextDueDate));
    }

    private String format(LocalDate date) {
        return date.format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
    }

    private void pickDate(boolean nextDate) {

        LocalDate current = nextDate ? nextDueDate : entryDate;

        long selection = current == null
                ? MaterialDatePicker.todayInUtcMilliseconds()
                : current.atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli();

        MaterialDatePicker<Long> picker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText(R.string.pick_date)
                        .setSelection(selection)
                        .build();

        picker.addOnPositiveButtonClickListener(selected -> {

            LocalDate date = Instant.ofEpochMilli(selected)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate();

            if (nextDate) {
                nextDueDate = date;
            } else {
                entryDate = date;
            }

            showDates();
        });

        picker.show(getSupportFragmentManager(), "entry_date_picker");
    }

    private static String text(TextInputEditText editText) {
        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }

    private void save() {

        clearErrors();

        String title = text(etTitle);
        String mileageText = text(etMileage);
        String costText = text(etCost);
        String nextMileageText = text(etNextMileage);

        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.error_required));
            return;
        }

        if (mileageText.isEmpty()) {
            tilMileage.setError(getString(R.string.error_required));
            return;
        }

        int mileage;

        try {
            mileage = Integer.parseInt(mileageText);

            if (mileage < 0) throw new NumberFormatException();

        } catch (NumberFormatException e) {
            tilMileage.setError(getString(R.string.error_mileage));
            return;
        }

        long costCents;

        try {
            costCents = MoneyUtils.parseToCents(costText);
        } catch (NumberFormatException e) {
            tilCost.setError(getString(R.string.error_cost));
            return;
        }

        int nextMileage = 0;

        if (LogType.SERVICE.equals(selectedType())
                && !nextMileageText.isEmpty()) {
            try {
                nextMileage = Integer.parseInt(nextMileageText);
                if (nextMileage < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                tilNextMileage.setError(getString(R.string.error_mileage));
                return;
            }
        }

        LogEntry entry = new LogEntry();

        entry.id = editId == -1 ? 0 : editId;
        entry.vehicleId = vehicleId;
        entry.type = selectedType();
        entry.date = entryDate;
        entry.title = title;
        entry.mileage = mileage;
        entry.costCents = costCents;
        entry.notes = text(etNotes);

        entry.workshop =
                (LogType.SERVICE.equals(entry.type) ||
                        LogType.REPAIR.equals(entry.type))
                        ? text(etWorkshop) : null;

        entry.nextDueDate =
                LogType.SERVICE.equals(entry.type) ? nextDueDate : null;

        entry.nextDueMileage =
                LogType.SERVICE.equals(entry.type) ? nextMileage : 0;

        findViewById(R.id.btnSaveEntry).setEnabled(false);

        validationExecutor.execute(() -> {

            int maxMileage = repo.maxMileage(vehicleId);

            if (mileage < maxMileage) {
                runOnUiThread(() -> {
                    findViewById(R.id.btnSaveEntry).setEnabled(true);
                    tilMileage.setError(getString(R.string.error_below_max_mileage));
                });
                return;
            }

            if (editId == -1) {
                repo.insertEntry(entry);
            } else {
                repo.updateEntry(entry);
            }

            runOnUiThread(this::finish);
        });
    }

    private void clearErrors() {
        tilDate.setError(null);
        tilTitle.setError(null);
        tilMileage.setError(null);
        tilCost.setError(null);
        tilWorkshop.setError(null);
        tilNextDate.setError(null);
        tilNextMileage.setError(null);
    }

    private void confirmDelete() {

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_entry_title)
                .setMessage(R.string.delete_entry_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (loaded != null) {
                        repo.deleteEntry(loaded);
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putLong(STATE_DATE,
                entryDate == null ? NONE : entryDate.toEpochDay());

        outState.putLong(STATE_NEXT_DATE,
                nextDueDate == null ? NONE : nextDueDate.toEpochDay());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        validationExecutor.shutdown();
    }
}
