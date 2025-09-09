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
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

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

import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.R;
import dev.jameson.d308_assessment_jbec243.ViewModel.VacationListViewModel;

public class AddExcursionDialogFragment extends DialogFragment {

    private OnExcursionEnteredListener mListener;
    private Excursion mExcursion;
    String vacationStartDate;
    String vacationEndDate;

    EditText excursionEditTitle;
    TextView excursionEditDate;

    FloatingActionButton dateFab;

    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

    public interface OnExcursionEnteredListener {
        void onExcursionEntered(Excursion excursion);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@NonNull Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        final View addExcursionView = inflater.inflate(R.layout.dialog_add_excursion, null);
        excursionEditTitle = (EditText) addExcursionView.findViewById(R.id.excursionEditText);
        excursionEditDate = addExcursionView.findViewById(R.id.excursionDate_text);

        excursionEditTitle.addTextChangedListener(textWatcher);
        excursionEditDate.addTextChangedListener(textWatcher);

        dateFab = addExcursionView.findViewById(R.id.excursion_date_edit_fab);

        dateFab.setOnClickListener(view -> DatePickerDialog());

        builder.setTitle(R.string.new_excursion)
                .setView(addExcursionView)
                .setPositiveButton(R.string.create, (dialogInterface, whichButton) -> {
                    String excursionTitle = excursionEditTitle.getText().toString();
                    String excursionDate = excursionEditDate.getText().toString();

                    dateFormat.setLenient(false);

                    mExcursion = new Excursion(excursionTitle);

                    Date parsedDate = null;

                    try {
                        parsedDate = dateFormat.parse(excursionDate);

                        mExcursion.setExcursionDate(parsedDate);

                        mListener.onExcursionEntered(mExcursion);
                    } catch (ParseException e) {
                        Toast.makeText(getContext(), "Invalid Date Format. MM/DD/YYYY", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(R.string.cancel, (dialogInterface, whichButton) ->
                        AddExcursionDialogFragment.this.getDialog().cancel());
        return builder.create();
    }

    private void DatePickerDialog() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US);
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss", Locale.US);

        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select date for " + excursionEditTitle.getText().toString());

        MaterialDatePicker<Long> datePicker = builder.build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            Long date = selection;

            Date vacStartDate = null;
            Date vacEndDate = null;

            try {
                vacStartDate = dateFormat.parse(vacationStartDate);
                vacEndDate = dateFormat.parse(vacationEndDate);
            } catch (ParseException e) {
                Toast.makeText(getContext(), "Invalid Date Format. MM/DD/YYYY", Toast.LENGTH_LONG).show();
            }
            Long vacStartLong = vacStartDate.getTime();
            Long vacEndLong = vacEndDate.getTime();

            LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date), ZoneId.ofOffset("UTC", ZoneOffset.UTC));
            LocalDateTime vacStartLocalTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(vacStartLong), ZoneId.ofOffset("UTC", ZoneOffset.UTC));
            LocalDateTime vacEndLocalTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(vacEndLong), ZoneId.ofOffset("UTC", ZoneOffset.UTC));

            LocalDate localDate = localDateTime.toLocalDate();
            LocalDate vacStartLocalDate = vacStartLocalTime.toLocalDate();
            LocalDate vacEndLocalDate = vacEndLocalTime.toLocalDate();

            String dateString = localDateTime.format(formatter);

            if (localDate.isBefore(vacStartLocalDate)) {
                Toast.makeText(getContext(), "Date cannot be before the vacation's start date (" + vacationStartDate + ")", Toast.LENGTH_LONG).show();
            } else if (localDate.isAfter(vacEndLocalDate)) {
                Toast.makeText(getContext(), "Date cannot be after the vacation's end date (" + vacationEndDate + ")", Toast.LENGTH_LONG).show();
            } else {
                excursionEditDate.setText(dateString);
            }
        });

        datePicker.show(getParentFragmentManager(), "EXCURSION_DATE_PICKER");
    }

    final private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            Button positive = ((AlertDialog) getDialog()).getButton(AlertDialog.BUTTON_POSITIVE);
            String titleInput = excursionEditTitle.getText().toString();
            String dateInput = excursionEditDate.getText().toString();

            if (!titleInput.isEmpty() && !dateInput.isEmpty()) {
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
        String titleInput = excursionEditTitle.getText().toString();

        positive.setEnabled(!titleInput.isEmpty());
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mListener = (OnExcursionEnteredListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public void setVacationDates(String startDate, String endDate) {
        vacationStartDate = startDate;
        vacationEndDate = endDate;
    }
}
