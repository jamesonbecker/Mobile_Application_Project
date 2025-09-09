package dev.jameson.d308_assessment_jbec243.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import dev.jameson.d308_assessment_jbec243.Database.Repository;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;

public class ExcursionListViewModel extends AndroidViewModel {

    private Repository mRepository;
    private final MutableLiveData<Long> mVacationIdLiveData = new MutableLiveData<>();

    public LiveData<List<Excursion>> excursionListLiveData =
            Transformations.switchMap(mVacationIdLiveData, vacationID ->
                    mRepository.getAllExcursions(vacationID));

    public ExcursionListViewModel(@NonNull Application application) {
        super(application);
        mRepository = Repository.getInstance(application.getApplicationContext());
    }

    public LiveData<List<Excursion>> getAllExcursions(long vacationID) {
        return mRepository.getAllExcursions(vacationID);
    }

    public void loadExcursions(long vacationID) {
        mVacationIdLiveData.setValue(vacationID);
    }

    public void addExcursion(Excursion excursion) {
        mRepository.addExcursion(excursion);
    }

    public void deleteExcursion(Excursion excursion) {
        mRepository.deleteExcursion(excursion);
    }
}
