package dev.jameson.d308_assessment_jbec243.Database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import dev.jameson.d308_assessment_jbec243.DAO.ExcursionDao;
import dev.jameson.d308_assessment_jbec243.DAO.VacationDao;
import dev.jameson.d308_assessment_jbec243.Entities.Excursion;
import dev.jameson.d308_assessment_jbec243.Entities.Vacation;

@Database(entities = {Vacation.class, Excursion.class}, version = 2, exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class VacationsDatabase extends RoomDatabase {

    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();
}
