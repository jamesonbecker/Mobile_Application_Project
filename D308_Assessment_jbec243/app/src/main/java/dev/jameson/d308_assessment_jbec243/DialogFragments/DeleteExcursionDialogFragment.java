package dev.jameson.d308_assessment_jbec243.DialogFragments;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import dev.jameson.d308_assessment_jbec243.R;

public class DeleteExcursionDialogFragment extends DialogFragment {

    public interface DeleteExcursionListener {
        void onExcursionDelete(int result);
    }

    private DeleteExcursionListener mListener;

    private int listenerResult;

    @Override
    public Dialog onCreateDialog(@NonNull Bundle savedInstanceState) {
        return new AlertDialog.Builder(requireActivity())
                .setTitle(R.string.delete_excursion_confirm)
                .setPositiveButton(R.string.delete, (dialog, whichButton) -> {
                    listenerResult = 1;
                    mListener.onExcursionDelete(listenerResult);
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mListener = (DeleteExcursionListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }
}
