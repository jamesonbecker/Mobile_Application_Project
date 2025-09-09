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
import androidx.lifecycle.ViewModelProvider;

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
import java.util.Date;
import java.util.Locale;

import dev.jameson.d308_assessment_jbec243.DialogFragments.DeleteExcursionDialogFragment;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.R;
import dev.jameson.d308_assessment_jbec243.ViewModel.ExcursionDetailViewModel;
import dev.jameson.d308_assessment_jbec243.ViewModel.ExcursionListViewModel;
import dev.jameson.d308_assessment_jbec243.ViewModel.VacationListViewModel;

public class ExcursionDetails extends AppCompatActivity
        implements DeleteExcursionDialogFragment.DeleteExcursionListener {

    public static final String EXTRA_EXCURSION_ID = "dev.jameson.d308_assessment_jbec243.excursion_id";
    public static final String EXTRA_EXCURSION_TITLE = "dev.jameson.d308_assessment_jbec243.excursion_title";
    public static final String EXTRA_EXCURSION_VACID = "dev.jameson.d308_assessment_jbec243.excursion_vacation_id";
    public static final String EXTRA_EXCURSION_DATE = "dev.jameson.d308_assessment_jbec243.excursion_date";
    public static final String EXTRA_EXCURSION_NOTIFY = "dev.jameson.d308_assessment_jbec243.excursion.notify";

    private Excursion mExcursion;
    private ExcursionDetailViewModel mExcursionDetailViewModel;
    private ExcursionListViewModel mExcursionListViewModel;
    private VacationListViewModel mVacationListViewModel;
    private Vacation mVacation;
    private ExcursionAdapter mExcursionAdapter;

    private EditText editExcursionTitle;
    private TextView editExcursionDate;

    SwitchCompat editSwitch;
    ExtendedFloatingActionButton saveFab;

    FloatingActionButton dateFab;
    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);

        Intent intent = getIntent();
        long excursionID = intent.getLongExtra(EXTRA_EXCURSION_ID, 0);
        String excursionTitle = intent.getStringExtra(EXTRA_EXCURSION_TITLE);
        long vacationID = intent.getLongExtra(EXTRA_EXCURSION_VACID, 0);
        String excursionDate = intent.getStringExtra(EXTRA_EXCURSION_DATE);
        Boolean excursionNotify = intent.getBooleanExtra(EXTRA_EXCURSION_NOTIFY, false);

        mExcursion = new Excursion(excursionTitle);
        mExcursion.setExcursionID(excursionID);
        mExcursion.setVacationID(vacationID);

        mVacationListViewModel = new ViewModelProvider(this).get(VacationListViewModel.class);

        mVacationListViewModel.loadVacation(mExcursion.getVacationID());

        mVacationListViewModel.vacationLiveData.observe(this, vacation -> {
            mVacation = vacation;
        });

        editExcursionTitle = findViewById(R.id.excursionEditText);
        editExcursionTitle.addTextChangedListener(textWatcher);

        editExcursionDate = findViewById(R.id.excursionDate_text);
        editSwitch = findViewById(R.id.notification_switch);
        dateFab = findViewById(R.id.excursion_date_edit_fab);
        saveFab = findViewById(R.id.save_excursion_fab);

        editExcursionTitle.setText(excursionTitle);
        editExcursionDate.setText(excursionDate);
        editSwitch.setChecked(excursionNotify);

        mExcursionListViewModel = new ViewModelProvider(this).get(ExcursionListViewModel.class);
        mExcursionDetailViewModel = new ViewModelProvider(this).get(ExcursionDetailViewModel.class);

        mExcursionListViewModel.getAllExcursions(vacationID).observe(this, excursions -> {
            mExcursionAdapter = new ExcursionAdapter(excursions, this);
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

        saveFab.setOnClickListener(view -> saveExcursionClick());
    }

    public void SetNotifications() {
        Date parsedDate = null;

        try {
            parsedDate = dateFormat.parse(editExcursionDate.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
        }

        Long longDate = parsedDate.getTime();

        String channelID = "EXCURSION";
        String title = "Excursion Starts Today";
        String message = editExcursionTitle.getText().toString() + " for " + mVacation.getVacationTitle() + " vacation starts today, " + editExcursionDate.getText().toString();

        scheduleNotification(longDate, channelID, title, message);
    }

    public void scheduleNotification(Long date, String channel, String title, String message) {
        Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);

        intent.putExtra("dateChannel", channel);
        intent.putExtra("dateTitle", title);
        intent.putExtra("dateContent", message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(ExcursionDetails.this, ++VacationActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, date, pendingIntent);
    }

    private void saveExcursionClick() {
        mExcursion.setExcursionTitle(editExcursionTitle.getText().toString());
        mExcursion.setNotifyCheck(editSwitch.isChecked());

        dateFormat.setLenient(false);

        String vacationStartDate = dateFormat.format(mVacation.getStartDate());
        String vacationEndDate = dateFormat.format(mVacation.getEndDate());

        try {
            Date parsedDate = dateFormat.parse(editExcursionDate.getText().toString());
            Date parsedVacationStart = dateFormat.parse(vacationStartDate);
            Date parsedVacationEnd = dateFormat.parse(vacationEndDate);

            if (parsedDate.before(parsedVacationStart)) {
                Toast.makeText(this, "Date cannot be before the vacation's start date (" + vacationStartDate + ")", Toast.LENGTH_LONG).show();
            } else if (parsedDate.after(parsedVacationEnd)) {
                Toast.makeText(this, "Date cannot be after the vacation's end date (" + vacationEndDate + ")", Toast.LENGTH_LONG).show();
            } else {
                mExcursion.setExcursionDate(parsedDate);

                mExcursionDetailViewModel.updateExcursion(mExcursion);

                setResult(RESULT_OK);

                this.finish();
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid Date Format. MM/DD/YYYY", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onExcursionDelete(int resultInt) {
        //String title = mExcursion.getExcursionTitle();
        if (resultInt == 1) {
            mExcursionDetailViewModel.deleteExcursion(mExcursion);
            mExcursionAdapter.removeExcursion(mExcursion);

            this.finish();

            Toast.makeText(this, "Deleted " + mExcursion.getExcursionTitle(), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteExcursionClick() {
        DeleteExcursionDialogFragment dialog = new DeleteExcursionDialogFragment();
        dialog.show(getSupportFragmentManager(), "DELETE_EXCURSION_DIALOG");
    }

    private void DatePickerDialog() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US);

        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select Start Date for " + editExcursionTitle.getText().toString());

        MaterialDatePicker<Long> datePicker = builder.build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Long dateLong = selection;

            LocalDateTime localDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(dateLong), ZoneId.ofOffset("UTC", ZoneOffset.UTC));

            String startDateString = localDate.format(formatter);

            editExcursionDate.setText(startDateString);
        });

        datePicker.show(getSupportFragmentManager(), "EXCURSION_DATE_PICKER");
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        } else if (item.getItemId() == R.id.excursion_save) {
            saveExcursionClick();
            return true;
        } else if (item.getItemId() == R.id.excursion_delete) {
            deleteExcursionClick();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    final private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            String titleInput = editExcursionTitle.getText().toString();
            saveFab = findViewById(R.id.save_excursion_fab);

            saveFab.setEnabled(!titleInput.isEmpty());
        }

        @Override
        public void afterTextChanged(Editable editable) {

        }
    };
}