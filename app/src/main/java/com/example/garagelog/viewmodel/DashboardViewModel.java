package com.example.garagelog.viewmodel;

import android.app.Application;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.garagelog.R;
import com.example.garagelog.data.GarageRepository;
import com.example.garagelog.data.LogEntry;
import com.example.garagelog.data.Vehicle;
import com.example.garagelog.ui.DueItem;
import com.example.garagelog.util.ActiveVehiclePrefs;
import com.example.garagelog.util.DocStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final GarageRepository repo;
    private final ActiveVehiclePrefs prefs;
    private final MutableLiveData<Long> activeId = new MutableLiveData<>();

    private final LiveData<List<Vehicle>> vehicles;
    private final LiveData<Vehicle> vehicle;
    private final LiveData<Long> total;
    private final LiveData<Integer> entryCount;
    private final LiveData<LogEntry> serviceDue;
    private final MediatorLiveData<List<DueItem>> dueItems = new MediatorLiveData<>();

    public DashboardViewModel(@NonNull Application app) {
        super(app);
        repo = new GarageRepository(app);
        prefs = new ActiveVehiclePrefs(app);
        activeId.setValue(prefs.get());

        vehicles = repo.getVehicles();
        vehicle = Transformations.switchMap(activeId, id -> repo.getVehicle(id));
        total = Transformations.switchMap(activeId, id -> repo.getTotal(id, null));
        LiveData<List<LogEntry>> entries = Transformations.switchMap(activeId, id -> repo.getEntries(id, null));
        entryCount = Transformations.map(entries, list -> list == null ? 0 : list.size());
        serviceDue = Transformations.switchMap(activeId, id -> repo.getLatestServiceDue(id));

        dueItems.addSource(vehicle, v -> rebuild());
        dueItems.addSource(serviceDue, s -> rebuild());
    }

    public LiveData<List<Vehicle>> getVehicles() { return vehicles; }
    public LiveData<Vehicle> getVehicle() { return vehicle; }
    public LiveData<Long> getTotal() { return total; }
    public LiveData<Integer> getEntryCount() { return entryCount; }
    public LiveData<List<DueItem>> getDueItems() { return dueItems; }

    // Make sure the saved active vehicle still exists; otherwise fall back to the first one.
    public void ensureActive(List<Vehicle> list) {
        Long cur = activeId.getValue();
        boolean valid = false;
        if (cur != null) {
            for (Vehicle v : list) {
                if (v.id == cur) { valid = true; break; }
            }
        }
        if (!valid) {
            long next = list.isEmpty() ? -1 : list.get(0).id;
            if (cur == null || cur != next) setActive(next);
        }
    }

    public void setActive(long id) {
        prefs.set(id);
        activeId.setValue(id);
    }

    // ---- Due-soon list: insurance, licence (only if a date is set) and the latest service ----
    private void rebuild() {
        LocalDate today = LocalDate.now();
        Vehicle v = vehicle.getValue();
        List<DueItem> list = new ArrayList<>();

        if (v != null) {
            if (v.insuranceExpiry != null) list.add(docItem(R.string.due_insurance, v.insuranceExpiry, today));
            if (v.licenceExpiry != null) list.add(docItem(R.string.due_licence, v.licenceExpiry, today));
        }

        LogEntry s = serviceDue.getValue();
        if (s != null && s.nextDueDate != null) list.add(serviceItem(s, today));

        Collections.sort(list, (a, b) -> {
            int c = Integer.compare(rank(a.status), rank(b.status));
            if (c != 0) return c;
            if (a.date == null || b.date == null) return 0;
            return a.date.compareTo(b.date);
        });
        dueItems.setValue(list);
    }

    private DueItem docItem(int titleRes, LocalDate date, LocalDate today) {
        Resources res = getApplication().getResources();
        DocStatus st = DocStatus.of(date, today);
        String sub = subtitle(date, today, R.plurals.due_expired_days, R.string.due_today,
                R.plurals.due_in_days, R.string.due_on_date);
        return new DueItem(res.getString(titleRes), sub, st, statusLabel(st, false), date);
    }

    private DueItem serviceItem(LogEntry s, LocalDate today) {
        Resources res = getApplication().getResources();
        DocStatus st = DocStatus.of(s.nextDueDate, today);
        String sub = subtitle(s.nextDueDate, today, R.plurals.service_overdue_days, R.string.service_due_today,
                R.plurals.service_due_in_days, R.string.service_due_on_date);
        if (s.nextDueMileage > 0) sub += res.getString(R.string.service_or_at_km, s.nextDueMileage);
        return new DueItem(res.getString(R.string.due_service), sub, st, statusLabel(st, true), s.nextDueDate);
    }

    private String subtitle(LocalDate d, LocalDate today, int pastPlural, int todayStr, int soonPlural, int onDateStr) {
        Resources res = getApplication().getResources();
        long days = ChronoUnit.DAYS.between(today, d);
        if (days < 0) return res.getQuantityString(pastPlural, (int) -days, (int) -days);
        if (days == 0) return res.getString(todayStr);
        if (days <= DocStatus.EXPIRING_DAYS) return res.getQuantityString(soonPlural, (int) days, (int) days);
        return res.getString(onDateStr, d.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)));
    }

    private int statusLabel(DocStatus st, boolean service) {
        switch (st) {
            case VALID: return R.string.status_valid;
            case EXPIRING: return R.string.status_expiring;
            case EXPIRED: return service ? R.string.status_overdue : R.string.status_expired;
            default: return R.string.status_not_set;
        }
    }

    private int rank(DocStatus st) {
        switch (st) {
            case EXPIRED: return 0;
            case EXPIRING: return 1;
            case VALID: return 2;
            default: return 3;
        }
    }
}