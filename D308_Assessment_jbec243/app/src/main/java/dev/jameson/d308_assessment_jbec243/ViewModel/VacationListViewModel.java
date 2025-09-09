package dev.jameson.d308_assessment_jbec243.ViewModel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import dev.jameson.d308_assessment_jbec243.Database.Repository;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;

public class VacationListViewModel extends AndroidViewModel {

    private Repository mRepository;

    private final MutableLiveData<Long> vacationIdLiveDate = new MutableLiveData<>();

    public LiveData<Vacation> vacationLiveData = Transformations.switchMap(vacationIdLiveDate, vacationID ->
            mRepository.getVacation(vacationID));

    public VacationListViewModel(Application application) {
        super(application);
        mRepository = Repository.getInstance(application.getApplicationContext());
    }

    public void loadVacation(long vacationID) {
        vacationIdLiveDate.setValue(vacationID);
    }

    public LiveData<List<Vacation>> getAllVacations() {
        return mRepository.getAllVacations();
    }

    public void addVacation(Vacation vacation) {
        mRepository.addVacation(vacation);
    }

    public void deleteVacation(Vacation vacation) {
        mRepository.deleteVacation(vacation);
    }

    public void updateVacation(Vacation vacation) {
        mRepository.updateVacation(vacation);
    }
}
