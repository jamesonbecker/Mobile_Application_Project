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
import java.util.List;
import java.util.Locale;

import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.R;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    public class ExcursionViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Excursion mExcursion;
        private final TextView mExcursionTextView;

        public ExcursionViewHolder(LayoutInflater inflater, ViewGroup parent) {
            super(inflater.inflate(R.layout.excursion_list_view, parent, false));
            itemView.setOnClickListener(this);
            mExcursionTextView = itemView.findViewById(R.id.excursion_text_view);
        }

        public void bind(Excursion excursion) {
            mExcursion = excursion;
            mExcursionTextView.setText(excursion.getExcursionTitle());
        }

        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            final Excursion current = mExcursionList.get(position);

            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            String dateString = simpleDateFormat.format(current.getExcursionDate().getTime());

            Intent intent = new Intent(context, ExcursionDetails.class);
            intent.putExtra(ExcursionDetails.EXTRA_EXCURSION_ID, current.getExcursionID());
            intent.putExtra(ExcursionDetails.EXTRA_EXCURSION_TITLE, current.getExcursionTitle());
            intent.putExtra(ExcursionDetails.EXTRA_EXCURSION_VACID, current.getVacationID());
            intent.putExtra(ExcursionDetails.EXTRA_EXCURSION_DATE, dateString);
            intent.putExtra(ExcursionDetails.EXTRA_EXCURSION_NOTIFY, current.getNotifyCheck());

            context.startActivity(intent);
        }
    }

    private final List<Excursion> mExcursionList;
    private final Context context;

    public ExcursionAdapter(List<Excursion> excursions, Context context) {
        mExcursionList = excursions;
        this.context = context;
    }

    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(context);
        return new ExcursionViewHolder(layoutInflater, parent);
    }

    @Override
    public void onBindViewHolder(ExcursionViewHolder holder, int position) {
        final Excursion excursion = mExcursionList.get(position);

        holder.bind(excursion);
    }

    @Override
    public int getItemCount() {
        return mExcursionList.size();
    }

    public void addExcursion(Excursion excursion) {
        mExcursionList.add(0, excursion);
        notifyItemInserted(0);
    }

    public void removeExcursion(Excursion excursion) {
        int index = mExcursionList.indexOf(excursion);
        if (index >= 0) {
            mExcursionList.remove(index);
            notifyItemRemoved(index);
        }
    }
}
