package dev.jameson.d308_assessment_jbec243.DAO;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dev.jameson.d308_assessment_jbec243.Entities.Excursion;

@Dao
public interface ExcursionDao {

    @Query("SELECT * FROM excursions WHERE vacation_id = :vacationID ORDER BY excursion_id")
    LiveData<List<Excursion>> getAllExcursions(long vacationID);

    @Query("SELECT * FROM excursions WHERE excursion_id = :id")
    LiveData<Excursion> getExcursion(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long addExcursion(Excursion excursion);

    @Update
    void updateExcursion(Excursion excursion);

    @Delete
    void deleteExcursion(Excursion excursion);
}
