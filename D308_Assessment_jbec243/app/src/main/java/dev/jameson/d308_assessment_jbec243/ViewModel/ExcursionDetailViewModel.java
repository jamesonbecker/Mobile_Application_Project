package dev.jameson.d308_assessment_jbec243.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import dev.jameson.d308_assessment_jbec243.Database.Repository;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;

public class ExcursionDetailViewModel extends AndroidViewModel {

    private Repository mRepository;
    private final MutableLiveData<Long> excursionIdLiveData = new MutableLiveData<>();

    public LiveData<Excursion> excursionLiveData = Transformations.switchMap(excursionIdLiveData, excursionId ->
            mRepository.getExcursion(excursionId));

    public ExcursionDetailViewModel(@NonNull Application application) {
        super(application);
        mRepository = Repository.getInstance(application.getApplicationContext());
    }

    public void loadExcursion(long excursionId) {
        excursionIdLiveData.setValue(excursionId);
    }

    public void addExcursion(Excursion excursion) {
        mRepository.addExcursion(excursion);
    }

    public void deleteExcursion(Excursion excursion) {
        mRepository.deleteExcursion(excursion);
    }

    public void updateExcursion(Excursion excursion) {
        mRepository.updateExcursion(excursion);
    }
}
