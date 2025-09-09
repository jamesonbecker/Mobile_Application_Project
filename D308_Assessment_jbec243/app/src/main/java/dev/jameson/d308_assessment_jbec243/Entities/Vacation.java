package dev.jameson.d308_assessment_jbec243.Entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "vacations", indices = @Index("vacation_id"))
public class Vacation {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "vacation_id")
    private long vacationID;

    @NonNull
    @ColumnInfo(name = "vacation_title")
    private String vacationTitle;

    @ColumnInfo(name = "vacation_stay")
    private String vacationStay;

    @ColumnInfo(name = "vacation_start_date")
    private Date startDate;

    @ColumnInfo(name = "vacation_end_date")
    private Date endDate;

    @ColumnInfo(name = "vacation_notify_checked")
    private Boolean notifyCheck;

    public Vacation(@NonNull String vacationTitle) {
        this.vacationTitle = vacationTitle;
    }

    public long getVacationID() {
        return vacationID;
    }

    public void setVacationID(long vacationID) {
        this.vacationID = vacationID;
    }

    public String getVacationTitle() {
        return vacationTitle;
    }

    public void setVacationTitle(String vacationTitle) {
        this.vacationTitle = vacationTitle;
    }

    public String getVacationStay() {
        return vacationStay;
    }

    public void setVacationStay(String vacationStay) {
        this.vacationStay = vacationStay;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Boolean getNotifyCheck() {
        return notifyCheck;
    }

    public void setNotifyCheck(Boolean notifyCheck) {
        this.notifyCheck = notifyCheck;
    }
}
