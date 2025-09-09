package dev.jameson.d308_assessment_jbec243.Database;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.jameson.d308_assessment_jbec243.DAO.ExcursionDao;
import dev.jameson.d308_assessment_jbec243.DAO.VacationDao;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;

public class Repository {
    private ExcursionDao mExcursionDao;
    private VacationDao mVacationDao;
    private List<Vacation> mAllVacations;
    private List<Excursion> mAllExcursions;
    private static Repository mRepository;

    private static int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static Repository getInstance(Context context) {
        if (mRepository == null) {
            mRepository = new Repository(context);
        }
        return mRepository;
    }

    public Repository(Context context) {
        VacationsDatabase db = Room.databaseBuilder(context, VacationsDatabase.class, "vacations.db")
                .fallbackToDestructiveMigration()
                .build();
        mExcursionDao = db.excursionDao();
        mVacationDao = db.vacationDao();;
    }
    
    public LiveData<List<Vacation>> getAllVacations() {
        return mVacationDao.getAllVacations();
    }

    public LiveData<Vacation> getVacation(long vacationID) {
        return mVacationDao.getVacation(vacationID);
    }

    public void addVacation(Vacation vacation) {
        databaseExecutor.execute(() -> {
            long vacationID = mVacationDao.addVacation(vacation);
            vacation.setVacationID(vacationID);
        });
    }

    public void updateVacation(Vacation vacation) {
        databaseExecutor.execute(() -> mVacationDao.updateVacation(vacation));
    }

    public void deleteVacation(Vacation vacation) {
        databaseExecutor.execute(() -> mVacationDao.deleteVacation(vacation));
    }

    public LiveData<List<Excursion>> getAllExcursions(long vacationID) {
        return mExcursionDao.getAllExcursions(vacationID);
    }

    public LiveData<Excursion> getExcursion(long excursionID) {
        return mExcursionDao.getExcursion(excursionID);
    }

    public void addExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> {
            long excursionID = mExcursionDao.addExcursion(excursion);
            excursion.setExcursionID(excursionID);
        });
    }

    public void updateExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> mExcursionDao.updateExcursion(excursion));
    }

    public void deleteExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> mExcursionDao.deleteExcursion(excursion));
    }
}
