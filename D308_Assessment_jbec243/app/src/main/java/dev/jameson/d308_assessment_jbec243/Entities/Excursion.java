package dev.jameson.d308_assessment_jbec243.Entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

import java.util.Date;

@Entity(tableName = "excursions",
        foreignKeys = @ForeignKey(
                entity = Vacation.class,
                parentColumns = "vacation_id",
                childColumns = "vacation_id",
                onDelete = CASCADE),
        indices = @Index("vacation_id"))
public class Excursion {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "excursion_id")
    private long excursionID;

    @ColumnInfo(name = "excursion_title")
    private String excursionTitle;

    @ColumnInfo(name = "vacation_id")
    private long vacationID;

    @ColumnInfo(name = "excursion_date")
    private Date excursionDate;

    @ColumnInfo(name = "excursion_notify_checked")
    private Boolean notifyCheck;

    public Excursion(@NonNull String excursionTitle) {
        this.excursionTitle = excursionTitle;
    }

    public long getExcursionID() {
        return excursionID;
    }

    public void setExcursionID(long excursionID) {
        this.excursionID = excursionID;
    }

    public String getExcursionTitle() {
        return excursionTitle;
    }

    public void setExcursionTitle(String excursionTitle) {
        this.excursionTitle = excursionTitle;
    }

    public long getVacationID() {
        return vacationID;
    }

    public void setVacationID(long vacationID) {
        this.vacationID = vacationID;
    }

    public Date getExcursionDate() {
        return excursionDate;
    }

    public void setExcursionDate(Date excursionDate) {
        this.excursionDate = excursionDate;
    }

    public Boolean getNotifyCheck() {
        return notifyCheck;
    }

    public void setNotifyCheck(Boolean notifyCheck) {
        this.notifyCheck = notifyCheck;
    }

    @Override
    public String toString() {
        return "\t\t" + excursionTitle + "\n";
    }
}
