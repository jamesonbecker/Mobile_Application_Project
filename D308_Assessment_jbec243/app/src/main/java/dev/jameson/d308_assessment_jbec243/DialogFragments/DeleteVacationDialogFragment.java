package dev.jameson.d308_assessment_jbec243.DialogFragments;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import dev.jameson.d308_assessment_jbec243.R;

public class DeleteVacationDialogFragment extends DialogFragment {

    public interface DeleteVacationListener {
        void onVacationDelete(int result);
    }

    private DeleteVacationListener mListener;

    private int listenerResult;

    @Override
    public Dialog onCreateDialog(@NonNull Bundle savedInstanceState) {

        return new AlertDialog.Builder(requireActivity())
                .setTitle(R.string.delete_vacation_confirm)
                .setPositiveButton(R.string.delete, (dialog, whichButton) -> {
                    listenerResult = 1;
                    mListener.onVacationDelete(listenerResult);
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        Button positive = ((AlertDialog) getDialog()).getButton(AlertDialog.BUTTON_POSITIVE);
        Button negative = ((AlertDialog) getDialog()).getButton(AlertDialog.BUTTON_NEGATIVE);
        positive.setTextColor(Color.BLACK);
        negative.setTextColor(Color.BLACK);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mListener = (DeleteVacationListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }
}
