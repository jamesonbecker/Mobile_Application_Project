package dev.jameson.d308_assessment_jbec243.DAO;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dev.jameson.d308_assessment_jbec243.Entities.Vacation;

@Dao
public interface VacationDao {

    @Query("SELECT * FROM vacations")
    LiveData<List<Vacation>> getAllVacations();

    @Query("SELECT * FROM vacations WHERE vacation_id = :id")
    LiveData<Vacation> getVacation(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long addVacation(Vacation vacation);

    @Update
    void updateVacation(Vacation vacation);

    @Delete
    void deleteVacation(Vacation vacation);
}
