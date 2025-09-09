package dev.jameson.d308_assessment_jbec243.DialogFragments;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.util.Pair;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.R;

public class AddVacationDialogFragment extends DialogFragment {

    private OnVacationEnteredListener mListener;
    private Vacation mVacation;

    EditText vacationEditTitle;
    TextView startDateText;
    TextView endDateText;

    FloatingActionButton dateFab;

    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    public interface OnVacationEnteredListener {
        void onVacationEntered(Vacation vacation);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        final View addVacationView = inflater.inflate(R.layout.dialog_add_vacation, null);
        vacationEditTitle = (EditText) addVacationView.findViewById(R.id.vacationTitle_edit);
        final EditText vacationEditStay = (EditText) addVacationView.findViewById(R.id.vacationStay_edit);
        startDateText = addVacationView.findViewById(R.id.vacationStartDate_text);
        endDateText = addVacationView.findViewById(R.id.vacationEndDate_text);

        vacationEditTitle.addTextChangedListener(textWatcher);
        startDateText.addTextChangedListener(textWatcher);
        endDateText.addTextChangedListener(textWatcher);

        dateFab = addVacationView.findViewById(R.id.vacation_dates_edit_fab);

        dateFab.setOnClickListener(view -> DatePickerDialog());

        builder.setTitle(R.string.new_vacation)
                .setView(addVacationView)
                .setPositiveButton(R.string.create, (dialogInterface, whichButton) -> {
                    String vacationTitle = vacationEditTitle.getText().toString();
                    String vacationStay = vacationEditStay.getText().toString();
                    String startString = startDateText.getText().toString();
                    String endString = endDateText.getText().toString();

                    dateFormat.setLenient(false);

                    mVacation = new Vacation(vacationTitle);
                    mVacation.setVacationStay(vacationStay);

                    Date parsedStartDate = null;
                    Date parsedEndDate = null;

                    try {
                        parsedStartDate = dateFormat.parse(startString);
                        parsedEndDate = dateFormat.parse(endString);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    mVacation.setStartDate(parsedStartDate);
                    mVacation.setEndDate(parsedEndDate);

                    mListener.onVacationEntered(mVacation);
                })
                .setNegativeButton(R.string.cancel, (dialogInterface, whichButton) ->
                        AddVacationDialogFragment.this.getDialog().cancel());
        return builder.create();
    }

    private void DatePickerDialog() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US);

        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker();
        builder.setTitleText("Select Start and End dates for " + vacationEditTitle.getText().toString());

        MaterialDatePicker<Pair<Long, Long>> datePicker = builder.build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Long startDate = selection.first;
            Long endDate = selection.second;

            LocalDateTime startLocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(startDate), ZoneId.ofOffset("UTC", ZoneOffset.UTC));
            LocalDateTime endLocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(endDate), ZoneId.ofOffset("UTC", ZoneOffset.UTC));
            LocalDateTime todayLocalDateTime = LocalDateTime.now();

            LocalDate todayLocalDate = todayLocalDateTime.toLocalDate();
            LocalDate startLocalDate = startLocalDateTime.toLocalDate();
            LocalDate endLocalDate = endLocalDateTime.toLocalDate();

            String startDateString = startLocalDate.format(formatter);
            String endDateString = endLocalDate.format(formatter);
            String todayDateString = todayLocalDate.format(formatter);

            if (startLocalDate.isBefore(todayLocalDate)) {
                Toast.makeText(getContext(), "Start Date cannot be before " + todayDateString, Toast.LENGTH_LONG).show();
            } else {
                startDateText.setText(startDateString);
                endDateText.setText(endDateString);
            }
        });

        datePicker.show(getParentFragmentManager(), "DATE_PICKER");
    }

    final private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            Button positive = ((AlertDialog) getDialog()).getButton(AlertDialog.BUTTON_POSITIVE);
            String titleInput = vacationEditTitle.getText().toString();
            String startDate = startDateText.getText().toString();
            String endDate = endDateText.getText().toString();

            if (!titleInput.isEmpty() && !startDate.isEmpty() && !endDate.isEmpty()) {
                positive.setEnabled(true);
            } else {
                positive.setEnabled(false);
            }
        }

        @Override
        public void afterTextChanged(Editable editable) {

        }
    };

    @Override
    public void onStart() {
        super.onStart();
        Button positive = ((AlertDialog) getDialog()).getButton(AlertDialog.BUTTON_POSITIVE);
        String titleInput = vacationEditTitle.getText().toString();

        positive.setEnabled(!titleInput.isEmpty());
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mListener = (OnVacationEnteredListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }
}
