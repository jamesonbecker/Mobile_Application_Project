package dev.jameson.d308_assessment_jbec243.Activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import dev.jameson.d308_assessment_jbec243.Entities.Vacation;
import dev.jameson.d308_assessment_jbec243.R;
import dev.jameson.d308_assessment_jbec243.DialogFragments.AddVacationDialogFragment;
import dev.jameson.d308_assessment_jbec243.ViewModel.VacationListViewModel;

public class VacationActivity extends AppCompatActivity
        implements AddVacationDialogFragment.OnVacationEnteredListener {

    private VacationAdapter mVacationAdapter;
    private RecyclerView mRecyclerView;
    private VacationListViewModel mVacationListViewModel;
    private Boolean mLoadVacationList = true;
    MyReceiver myReceiver = new MyReceiver();
    public static int numAlert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation);

        myReceiver.startCreateNotificationChannel(getApplicationContext());
        myReceiver.endCreateNotificationChannel(getApplicationContext());
        myReceiver.excursionCreateNotificationChannel(getApplicationContext());

        mVacationListViewModel = new ViewModelProvider(this).get(VacationListViewModel.class);

        findViewById(R.id.add_vacation_fab).setOnClickListener(view -> addVacationClick());

        mRecyclerView = (RecyclerView) findViewById(R.id.vacation_recycler_view);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        mVacationListViewModel.getAllVacations().observe(this, vacations -> {
            updateUI(vacations);
        });
    }

    public void updateUI(List<Vacation> vacationList) {
        mVacationAdapter = new VacationAdapter(vacationList, this);
        mRecyclerView.setAdapter(mVacationAdapter);
    }

    @Override
    public void onVacationEntered(Vacation vacation) {

        String title = vacation.getVacationTitle();
        mLoadVacationList = false;
        mVacationListViewModel.addVacation(vacation);
        mVacationAdapter.addVacation(vacation);

        Toast.makeText(this, "Added " + title, Toast.LENGTH_SHORT).show();
    }

    private void addVacationClick() {
        AddVacationDialogFragment dialog = new AddVacationDialogFragment();
        dialog.show(getSupportFragmentManager(), "vacationDialog");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        } else if (item.getItemId() == R.id.vacation_add) {
            addVacationClick();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}