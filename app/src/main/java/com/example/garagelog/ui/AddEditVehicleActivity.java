package com.example.garagelog.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.garagelog.R;
import com.example.garagelog.data.Vehicle;
import com.example.garagelog.viewmodel.VehicleViewModel;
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

public class AddEditVehicleActivity extends AppCompatActivity {

    public static final String EXTRA_VEHICLE_ID = "vehicle_id";
    private static final String STATE_INS = "state_ins";
    private static final String STATE_LIC = "state_lic";
    private static final long NONE = Long.MIN_VALUE;

    private VehicleViewModel vm;
    private long editId = -1;
    private Vehicle loaded;
    private LocalDate insurance, licence;

    private TextInputLayout tilNickname, tilYear, tilMileage, tilInsurance, tilLicence;
    private TextInputEditText etNickname, etMake, etModel, etYear, etMileage, etInsurance, etLicence;
    private MaterialAutoCompleteTextView actType;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_vehicle);
        vm = new ViewModelProvider(this).get(VehicleViewModel.class);

        tilNickname = findViewById(R.id.tilNickname);
        tilYear = findViewById(R.id.tilYear);
        tilMileage = findViewById(R.id.tilMileage);
        tilInsurance = findViewById(R.id.tilInsurance);
        tilLicence = findViewById(R.id.tilLicence);
        etNickname = findViewById(R.id.etNickname);
        etMake = findViewById(R.id.etMake);
        etModel = findViewById(R.id.etModel);
        etYear = findViewById(R.id.etYear);
        etMileage = findViewById(R.id.etMileage);
        etInsurance = findViewById(R.id.etInsurance);
        etLicence = findViewById(R.id.etLicence);
        actType = findViewById(R.id.actType);

        actType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.vehicle_types)));

        editId = getIntent().getLongExtra(EXTRA_VEHICLE_ID, -1);

        if (savedInstanceState != null) {
            long a = savedInstanceState.getLong(STATE_INS, NONE);
            long b = savedInstanceState.getLong(STATE_LIC, NONE);
            insurance = a == NONE ? null : LocalDate.ofEpochDay(a);
            licence = b == NONE ? null : LocalDate.ofEpochDay(b);
            showDates();
        } else if (editId == -1) {
            actType.setText(getResources().getStringArray(R.array.vehicle_types)[0], false);
        }

        if (editId != -1) {
            ((TextView) findViewById(R.id.tvTitle)).setText(R.string.vehicle_edit_title);
            findViewById(R.id.btnDelete).setVisibility(android.view.View.VISIBLE);
            vm.getVehicle(editId).observe(this, v -> {
                if (v == null || loaded != null) return;
                loaded = v;
                if (savedInstanceState == null) populate(v);
            });
        }

        etInsurance.setOnClickListener(x -> pickDate(true));
        etLicence.setOnClickListener(x -> pickDate(false));
        tilInsurance.setEndIconOnClickListener(x -> { insurance = null; showDates(); });
        tilLicence.setEndIconOnClickListener(x -> { licence = null; showDates(); });

        findViewById(R.id.btnSave).setOnClickListener(x -> save());
        findViewById(R.id.btnCancel).setOnClickListener(x -> finish());
        findViewById(R.id.btnDelete).setOnClickListener(x -> confirmDelete());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_INS, insurance == null ? NONE : insurance.toEpochDay());
        outState.putLong(STATE_LIC, licence == null ? NONE : licence.toEpochDay());
    }

    private void populate(Vehicle v) {
        etNickname.setText(v.nickname);
        actType.setText(v.type, false);
        etMake.setText(v.make);
        etModel.setText(v.model);
        etYear.setText(v.year > 0 ? String.valueOf(v.year) : "");
        etMileage.setText(String.valueOf(v.currentMileage));
        insurance = v.insuranceExpiry;
        licence = v.licenceExpiry;
        showDates();
    }

    private void showDates() {
        etInsurance.setText(insurance == null ? "" : format(insurance));
        etLicence.setText(licence == null ? "" : format(licence));
    }

    private static String format(LocalDate d) {
        return d.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
    }

    private void pickDate(boolean forInsurance) {
        LocalDate current = forInsurance ? insurance : licence;
        long selection = current == null
                ? MaterialDatePicker.todayInUtcMilliseconds()
                : current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pick_date)
                .setSelection(selection)
                .build();
        picker.addOnPositiveButtonClickListener(sel -> {
            LocalDate d = Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate();
            if (forInsurance) insurance = d; else licence = d;
            showDates();
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void save() {
        tilNickname.setError(null);
        tilYear.setError(null);
        tilMileage.setError(null);

        String nickname = text(etNickname);
        if (nickname.isEmpty()) {
            tilNickname.setError(getString(R.string.error_required));
            return;
        }

        int year = 0;
        String ys = text(etYear);
        if (!ys.isEmpty()) {
            try {
                year = Integer.parseInt(ys);
            } catch (NumberFormatException e) {
                year = -1;
            }
            if (year < 1900 || year > LocalDate.now().getYear() + 1) {
                tilYear.setError(getString(R.string.error_year));
                return;
            }
        }

        int mileage = 0;
        String ms = text(etMileage);
        if (!ms.isEmpty()) {
            try {
                mileage = Integer.parseInt(ms);
            } catch (NumberFormatException e) {
                tilMileage.setError(getString(R.string.error_mileage));
                return;
            }
            if (mileage < 0) {
                tilMileage.setError(getString(R.string.error_mileage));
                return;
            }
        }

        Vehicle v = new Vehicle();
        v.id = editId == -1 ? 0 : editId;
        v.nickname = nickname;
        v.type = actType.getText() == null ? "Car" : actType.getText().toString();
        v.make = text(etMake);
        v.model = text(etModel);
        v.year = year;
        v.currentMileage = mileage;
        v.insuranceExpiry = insurance;
        v.licenceExpiry = licence;

        if (editId == -1) vm.insert(v); else vm.update(v);
        finish();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_vehicle_title)
                .setMessage(R.string.delete_vehicle_message)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (loaded != null) {
                        vm.delete(loaded);
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}