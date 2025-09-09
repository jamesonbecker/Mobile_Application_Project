package dev.jameson.d308_assessment_jbec243.Activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.util.Pair;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import dev.jameson.d308_assessment_jbec243.DialogFragments.DeleteVacationDialogFragment;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.DialogFragments.AddExcursionDialogFragment;
import dev.jameson.d308_assessment_jbec243.R;
import dev.jameson.d308_assessment_jbec243.ViewModel.ExcursionListViewModel;
import dev.jameson.d308_assessment_jbec243.ViewModel.VacationListViewModel;

public class VacationDetails extends AppCompatActivity
        implements AddExcursionDialogFragment.OnExcursionEnteredListener,
        DeleteVacationDialogFragment.DeleteVacationListener {

    public static final String EXTRA_VACATION_ID = "dev.jameson.d308_assessment_jbec243.vacation_id";
    public static final String EXTRA_VACATION_TITLE = "dev.jameson.d308_assessment_jbec243.vacation_title";
    public static final String EXTRA_VACATION_STAY = "dev.jameson.d308_assessment_jbec243.vacation_stay";
    public static final String EXTRA_VACATION_START = "dev.jameson.d308_assessment_jbec243.vacation_start_date";
    public static final String EXTRA_VACATION_END = "dev.jameson.d308_assessment_jbec243.vacation_end_date";
    public static final String EXTRA_VACATION_NOTIFY = "dev.jameson.d308_assessment_jbec243.vacation_notify_checked";

    private ExcursionListViewModel mExcursionListViewModel;
    private VacationListViewModel mVacationListViewModel;
    private VacationAdapter mVacationAdapter;
    private ExcursionAdapter mExcursionAdapter;
    private Vacation mVacation;
    private RecyclerView mRecyclerView;

    private EditText editVacationTitle;
    private EditText editVacationStay;
    private TextView editVacationStart;
    private TextView editVacationEnd;
    SwitchCompat editSwitch;

    ExtendedFloatingActionButton addFab;
    ExtendedFloatingActionButton saveFab;

    Calendar today = Calendar.getInstance();
    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
    FloatingActionButton dateFab;

    private Boolean mLoadExcursionList = true;
    List<Excursion> excursionList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        Intent intent = getIntent();
        long vacationId = intent.getLongExtra(EXTRA_VACATION_ID, 0);
        String vacationTitle = intent.getStringExtra(EXTRA_VACATION_TITLE);
        String vacationStay = intent.getStringExtra(EXTRA_VACATION_STAY);
        String vacationStartDate = intent.getStringExtra(EXTRA_VACATION_START);
        String vacationEndDate = intent.getStringExtra(EXTRA_VACATION_END);
        Boolean vacationNotify = intent.getBooleanExtra(EXTRA_VACATION_NOTIFY, false);

        mVacation = new Vacation(vacationTitle);
        mVacation.setVacationID(vacationId);

        editVacationTitle = findViewById(R.id.vacation_edit_title);
        editVacationTitle.addTextChangedListener(textWatcher);

        editVacationStay = findViewById(R.id.vacation_stay_edit);
        editVacationStart = findViewById(R.id.vacation_start_edit);
        editVacationEnd = findViewById(R.id.vacation_end_edit);

        editSwitch = findViewById(R.id.notification_switch);
        dateFab = findViewById(R.id.vacation_dates_edit_fab);
        addFab = findViewById(R.id.add_excursion_fab);
        saveFab = findViewById(R.id.save_vacation_fab);

        editVacationTitle.setText(vacationTitle);
        editVacationStay.setText(vacationStay);
        editVacationStart.setText(vacationStartDate);
        editVacationEnd.setText(vacationEndDate);
        editSwitch.setChecked(vacationNotify);

        mExcursionListViewModel = new ViewModelProvider(this).get(ExcursionListViewModel.class);

        mVacationListViewModel = new ViewModelProvider(this).get(VacationListViewModel.class);
        mVacationListViewModel.getAllVacations().observe(this, vacations -> {
            mVacationAdapter = new VacationAdapter(vacations, this);
        });

        mRecyclerView = findViewById(R.id.excursion_recycler_view);
        RecyclerView.LayoutManager linearLayoutManager = new LinearLayoutManager(getApplicationContext());
        mRecyclerView.setLayoutManager(linearLayoutManager);

        mExcursionListViewModel.loadExcursions(vacationId);
        mExcursionListViewModel.excursionListLiveData.observe(this, excursions -> {
            updateUI(excursions);
        });

        dateFab.setOnClickListener(view -> DatePickerDialog());

        editSwitch.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (isChecked) {
                SetNotifications();

                editSwitch.setChecked(true);
            } else {
                editSwitch.setChecked(false);
            }
        });

        addFab.setOnClickListener(view -> addExcursionClick());
        saveFab.setOnClickListener(view -> saveVacationClick());
    }

    public void SetNotifications() {
        Date parsedStartDate = null;
        Date parsedEndDate = null;

        try {
            parsedStartDate = dateFormat.parse(editVacationStart.getText().toString());
            parsedEndDate = dateFormat.parse(editVacationEnd.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Long longStartDate = parsedStartDate.getTime();
        Long longEndDate = parsedEndDate.getTime();

        String startChannel = "START";
        String startTitle = "Vacation Starting Today";
        String startMessage = "Your " + editVacationTitle.getText().toString() + " vacation starts today, " + editVacationStart.getText().toString();

        String endChannel = "END";
        String endTitle = "Vacation Ending Today";
        String endMessage = "Your " + editVacationTitle.getText().toString() + " vacation ends today, " + editVacationEnd.getText().toString();

        scheduleNotification(longStartDate, startChannel, startTitle, startMessage);
        scheduleNotification(longEndDate, endChannel, endTitle, endMessage);
    }

    public void scheduleNotification(Long dateLong, String channel, String title, String content) {
        Intent intent = new Intent(VacationDetails.this, MyReceiver.class);

        intent.putExtra("dateChannel", channel);
        intent.putExtra("dateTitle", title);
        intent.putExtra("dateContent", content);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(VacationDetails.this, ++VacationActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, dateLong, pendingIntent);
    }

    private void updateUI(List<Excursion> excursionList) {
        mExcursionAdapter = new ExcursionAdapter(excursionList, this);
        mRecyclerView.setAdapter(mExcursionAdapter);
    }

    private void DatePickerDialog() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US);

        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker();
        builder.setTitleText("Select Start and End dates for " + editVacationTitle.getText().toString());

        MaterialDatePicker<Pair<Long, Long>> datePicker = builder.build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Long startDate = selection.first;
            Long endDate = selection.second;

            LocalDateTime startLocalDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(startDate), ZoneId.ofOffset("UTC", ZoneOffset.UTC));
            LocalDateTime endLocalDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(endDate), ZoneId.ofOffset("UTC", ZoneOffset.UTC));

            String startDateString = startLocalDate.format(formatter);
            String endDateString = endLocalDate.format(formatter);

            editVacationStart.setText(startDateString);
            editVacationEnd.setText(endDateString);
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    @Override
    public void onExcursionEntered(Excursion excursion) {
        String title = excursion.getExcursionTitle();
        excursion.setVacationID(mVacation.getVacationID());
        mLoadExcursionList = false;
        mExcursionListViewModel.addExcursion(excursion);
        mExcursionAdapter.addExcursion(excursion);

        Toast.makeText(this, "Added " + title, Toast.LENGTH_SHORT).show();

    }

    private void addExcursionClick() {
        AddExcursionDialogFragment dialog = new AddExcursionDialogFragment();
        dialog.setVacationDates(editVacationStart.getText().toString(), editVacationEnd.getText().toString());
        dialog.show(getSupportFragmentManager(), "ADD_EXCURSION_DIALOG");
    }

    @Override
    public void onVacationDelete(int resultInt) {
        long vacationID = mVacation.getVacationID();
        mExcursionListViewModel.getAllExcursions(vacationID).observe(this, excursions -> {
            if (excursions.isEmpty()) {
                if (resultInt == 1) {
                    mVacationListViewModel.deleteVacation(mVacation);
                    mVacationAdapter.removeVacation(mVacation);

                    this.finish();

                    Toast.makeText(this, "Deleted " + mVacation.getVacationTitle(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Cannot delete a Vacation that has associated Excursions.", Toast.LENGTH_SHORT).show();
                this.finish();
            }
        });
    }

    private void deleteVacationClick() {
        DeleteVacationDialogFragment dialog = new DeleteVacationDialogFragment();
        dialog.show(getSupportFragmentManager(), "DELETE_VACATION_DIALOG");
    }

    private void saveVacationClick() {
        mVacation.setVacationTitle(editVacationTitle.getText().toString());
        mVacation.setVacationStay(editVacationStay.getText().toString());
        mVacation.setNotifyCheck(editSwitch.isChecked());

        dateFormat.setLenient(false);

        try {
            Date parsedStartDate = dateFormat.parse(editVacationStart.getText().toString());
            Date parsedEndDate = dateFormat.parse(editVacationEnd.getText().toString());
            String todayDateString = dateFormat.format(today.getTime());
            Date todayDate = dateFormat.parse(todayDateString);

            if (parsedStartDate.before(todayDate)) {
                Toast.makeText(this, "Start Date cannot be before " + todayDateString, Toast.LENGTH_LONG).show();
            } else if (parsedEndDate.before(parsedStartDate)) {
                Toast.makeText(this, "End Date cannot be before " + dateFormat.format(parsedStartDate), Toast.LENGTH_LONG).show();
            } else {
                mVacation.setStartDate(parsedStartDate);
                mVacation.setEndDate(parsedEndDate);

                mVacationListViewModel.updateVacation(mVacation);

                setResult(RESULT_OK);

                this.finish();
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid Date Format. MM/DD/YYYY", Toast.LENGTH_LONG).show();
        }
    }

    public void shareVacationClick() {
        long vacationID = mVacation.getVacationID();

        mExcursionListViewModel.loadExcursions(vacationID);
        mExcursionListViewModel.excursionListLiveData.observe(this, excursions -> {
            excursionList = excursions;
        });

        String messageDetails = "Title: \t" + editVacationTitle.getText().toString() + "\n" +
                "Hotel/Place to Stay: \t" + editVacationStay.getText().toString() + "\n" +
                "Start Date: \t" + editVacationStart.getText().toString() + "\n" +
                "End Date: \t" + editVacationEnd.getText().toString() + "\n" +
                "\n\tExcursions:\n";

        StringBuilder stringBuilder = new StringBuilder();

        for (Excursion excursion : excursionList) {
            stringBuilder.append(excursion);
        }

        String messageExcursions = stringBuilder.toString();

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TITLE, "Vacation Details");
        sendIntent.putExtra(Intent.EXTRA_TEXT, messageDetails + messageExcursions);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, null);
        startActivity(shareIntent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        } else if (item.getItemId() == R.id.excursion_add) {
            addExcursionClick();
            return true;
        } else if (item.getItemId() == R.id.vacation_delete) {
            deleteVacationClick();
            return true;
        } else if (item.getItemId() == R.id.vacation_save) {
            saveVacationClick();
            return true;
        } else if (item.getItemId() == R.id.vacation_share) {
            shareVacationClick();
            return true;
        }


        return super.onOptionsItemSelected(item);
    }

    private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            String titleInput = editVacationTitle.getText().toString();
            saveFab = findViewById(R.id.save_vacation_fab);

            saveFab.setEnabled(!titleInput.isEmpty());
        }

        @Override
        public void afterTextChanged(Editable editable) {

        }
    };
}