package dev.jameson.d308_assessment_jbec243.Activities;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.R;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    public class VacationViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Vacation mVacation;
        private final TextView mVacationTextView;

        public VacationViewHolder(LayoutInflater inflater, ViewGroup parent) {
            super(inflater.inflate(R.layout.vacation_list_view, parent, false));
            itemView.setOnClickListener(this);
            mVacationTextView = itemView.findViewById(R.id.vacation_text_view);
        }

        public void bind(Vacation vacation) {
            mVacation = vacation;
            mVacationTextView.setText(vacation.getVacationTitle());
        }

        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            final Vacation current = mVacationList.get(position);

            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
            String startDateString = simpleDateFormat.format(current.getStartDate().getTime());
            String endDateString = simpleDateFormat.format(current.getEndDate().getTime());

            Intent intent = new Intent(context, VacationDetails.class);
            intent.putExtra(VacationDetails.EXTRA_VACATION_ID, current.getVacationID());
            intent.putExtra(VacationDetails.EXTRA_VACATION_TITLE, current.getVacationTitle());
            intent.putExtra(VacationDetails.EXTRA_VACATION_STAY, current.getVacationStay());
            intent.putExtra(VacationDetails.EXTRA_VACATION_START, startDateString);
            intent.putExtra(VacationDetails.EXTRA_VACATION_END, endDateString);
            intent.putExtra(VacationDetails.EXTRA_VACATION_NOTIFY, current.getNotifyCheck());

            context.startActivity(intent);
        }
    }

    private final List<Vacation> mVacationList;
    private final Context context;

    public VacationAdapter(List<Vacation> vacations, Context context) {
        mVacationList = vacations;
        this.context = context;
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(context);
        return new VacationViewHolder(layoutInflater, parent);
    }

    @Override
    public void onBindViewHolder(VacationViewHolder holder, int position) {
        final Vacation vacation = mVacationList.get(position);

        holder.bind(vacation);
    }

    @Override
    public int getItemCount() {
        return mVacationList.size();
    }

    public void addVacation(Vacation vacation) {
        mVacationList.add(0, vacation);
        notifyItemInserted(0);
    }

    public void removeVacation(Vacation vacation) {
        int index = mVacationList.indexOf(vacation);
        if (index >= 0) {
            mVacationList.remove(index);

            notifyItemRemoved(index);
        }
    }
}