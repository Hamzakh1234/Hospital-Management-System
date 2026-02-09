package com.example.hospitalmanagementsystem;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHandler extends SQLiteOpenHelper {

    private static final String DB_NAME = "HospitalDB";
    private static final int DB_VERSION = 6;

    private static final String TABLE_PATIENTS = "patients";
    private static final String COL_ID = "id";
    private static final String COL_PID = "patient_id";
    private static final String COL_FNAME = "first_name";
    private static final String COL_LNAME = "last_name";
    private static final String COL_AGE = "age";
    private static final String COL_GENDER = "gender";
    private static final String COL_PHONE = "phone";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    private static final String TABLE_DOCTORS = "doctors";
    private static final String COL_DOC_ID = "doc_id";
    private static final String COL_DOC_NAME = "doc_name";
    private static final String COL_DOC_GENDER = "doc_gender";
    private static final String COL_DOC_PASS = "doc_password";

    private static final String TABLE_DOC_PROFILES = "doctor_profiles";
    private static final String COL_PROF_ID = "prof_id";
    private static final String COL_PROF_FNAME = "first_name";
    private static final String COL_PROF_LNAME = "last_name";
    private static final String COL_PROF_SPEC = "specialization";
    private static final String COL_PROF_QUAL = "qualification";
    private static final String COL_PROF_FEE = "fee";
    private static final String COL_PROF_STATUS = "status";

    private static final String TABLE_SCHEDULES = "schedules";
    private static final String COL_SCHED_DOC_NAME = "doc_name";
    private static final String COL_SCHED_DAYS = "days";
    private static final String COL_SCHED_TIME = "time";
    private static final String COL_SCHED_ACTION = "action_type";

    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String COL_APP_ID = "id";
    private static final String COL_APP_DOC_NAME = "doc_name";
    private static final String COL_APP_PATIENT_NAME = "patient_name";
    private static final String COL_APP_DAY = "appointment_day";
    private static final String COL_APP_TIME = "appointment_time";

    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PATIENTS + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_PID + " TEXT UNIQUE, " + COL_FNAME + " TEXT, " + COL_LNAME + " TEXT, " + COL_AGE + " TEXT, " + COL_GENDER + " TEXT, " + COL_PHONE + " TEXT, " + COL_USERNAME + " TEXT, " + COL_PASSWORD + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_DOCTORS + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_DOC_ID + " TEXT UNIQUE, " + COL_DOC_NAME + " TEXT, " + COL_DOC_GENDER + " TEXT, " + COL_DOC_PASS + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_DOC_PROFILES + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_PROF_ID + " TEXT, " + COL_PROF_FNAME + " TEXT, " + COL_PROF_LNAME + " TEXT, " + COL_PROF_SPEC + " TEXT, " + COL_PROF_QUAL + " TEXT, " + COL_PROF_FEE + " TEXT, " + COL_PROF_STATUS + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_SCHEDULES + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_SCHED_DOC_NAME + " TEXT, " + COL_SCHED_DAYS + " TEXT, " + COL_SCHED_TIME + " TEXT, " + COL_SCHED_ACTION + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_APPOINTMENTS + " (" + COL_APP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_APP_DOC_NAME + " TEXT, " + COL_APP_PATIENT_NAME + " TEXT, " + COL_APP_DAY + " TEXT, " + COL_APP_TIME + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOC_PROFILES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCHEDULES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        onCreate(db);
    }

    public boolean addPatient(String pid, String fname, String lname, String age, String gender, String phone, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PID, pid);
        values.put(COL_FNAME, fname);
        values.put(COL_LNAME, lname);
        values.put(COL_AGE, age);
        values.put(COL_GENDER, gender);
        values.put(COL_PHONE, phone);
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_PATIENTS, null, values) != -1;
    }

    public boolean checkPatientExists(String pid) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PATIENTS + " WHERE " + COL_PID + "=?", new String[]{pid});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean loginPatient(String pid, String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PATIENTS + " WHERE " + COL_PID + "=? AND " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?", new String[]{pid, username, password});
        boolean success = cursor.getCount() > 0;
        cursor.close();
        return success;
    }

    public String getPatientName(String pid) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_FNAME + ", " + COL_LNAME + " FROM " + TABLE_PATIENTS + " WHERE " + COL_PID + "=?", new String[]{pid});
        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0) + " " + cursor.getString(1);
        }
        cursor.close();
        return name;
    }

    public boolean addDoctor(String did, String name, String gender, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DOC_ID, did);
        values.put(COL_DOC_NAME, name);
        values.put(COL_DOC_GENDER, gender);
        values.put(COL_DOC_PASS, password);
        return db.insert(TABLE_DOCTORS, null, values) != -1;
    }

    public boolean checkDoctorExists(String did) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DOCTORS + " WHERE " + COL_DOC_ID + "=?", new String[]{did});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean loginDoctor(String did, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DOCTORS + " WHERE " + COL_DOC_ID + "=? AND " + COL_DOC_PASS + "=?", new String[]{did, password});
        boolean success = cursor.getCount() > 0;
        cursor.close();
        return success;
    }

    public String getDoctorName(String did) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_DOC_NAME + " FROM " + TABLE_DOCTORS + " WHERE " + COL_DOC_ID + "=?", new String[]{did});
        String name = "";
        if (cursor.moveToFirst()) name = cursor.getString(0);
        cursor.close();
        return name;
    }

    public boolean saveDoctorProfile(String did, String fname, String lname, String spec, String qual, String fee) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROF_ID, did);
        values.put(COL_PROF_FNAME, fname);
        values.put(COL_PROF_LNAME, lname);
        values.put(COL_PROF_SPEC, spec);
        values.put(COL_PROF_QUAL, qual);
        values.put(COL_PROF_FEE, fee);
        values.put(COL_PROF_STATUS, "pending");
        return db.insert(TABLE_DOC_PROFILES, null, values) != -1;
    }

    public List<String> getAllSpecializations() {
        List<String> specs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT " + COL_PROF_SPEC + " FROM " + TABLE_DOC_PROFILES, null);
        if (cursor.moveToFirst()) {
            do { specs.add(cursor.getString(0)); } while (cursor.moveToNext());
        }
        cursor.close();
        return specs;
    }

    public List<String> getAllottedDoctorsBySpec(String spec) {
        List<String> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p." + COL_PROF_FNAME + " || ' ' || p." + COL_PROF_LNAME + 
                       " FROM " + TABLE_DOC_PROFILES + " p " +
                       " JOIN " + TABLE_SCHEDULES + " s ON (p." + COL_PROF_FNAME + " || ' ' || p." + COL_PROF_LNAME + ") = s." + COL_SCHED_DOC_NAME +
                       " WHERE LOWER(p." + COL_PROF_SPEC + ") = LOWER(?)";
        Cursor cursor = db.rawQuery(query, new String[]{spec});
        if (cursor.moveToFirst()) {
            do { doctors.add(cursor.getString(0)); } while (cursor.moveToNext());
        }
        cursor.close();
        return doctors;
    }

    public List<String> getDoctorsBySpec(String spec) {
        List<String> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PROF_FNAME + " || ' ' || " + COL_PROF_LNAME + " FROM " + TABLE_DOC_PROFILES + " WHERE " + COL_PROF_SPEC + "=?", new String[]{spec});
        if (cursor.moveToFirst()) {
            do { doctors.add(cursor.getString(0)); } while (cursor.moveToNext());
        }
        cursor.close();
        return doctors;
    }

    public Cursor getDoctorProfileDetails(String fullName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_DOC_PROFILES + " WHERE (" + COL_PROF_FNAME + " || ' ' || " + COL_PROF_LNAME + ") = ?", new String[]{fullName});
    }

    public Cursor getDoctorProfileById(String did) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_DOC_PROFILES + " WHERE " + COL_PROF_ID + "=?", new String[]{did});
    }

    public String getProfileFullNameById(String did) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PROF_FNAME + ", " + COL_PROF_LNAME + " FROM " + TABLE_DOC_PROFILES + " WHERE " + COL_PROF_ID + "=?", new String[]{did});
        String name = null;
        if (cursor.moveToFirst()) name = cursor.getString(0) + " " + cursor.getString(1);
        cursor.close();
        return name;
    }

    public boolean saveSchedule(String docName, String days, String time, String actionType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SCHED_DOC_NAME, docName);
        values.put(COL_SCHED_DAYS, days);
        values.put(COL_SCHED_TIME, time);
        values.put(COL_SCHED_ACTION, actionType);
        return db.insert(TABLE_SCHEDULES, null, values) != -1;
    }

    public Cursor getDoctorSchedule(String docName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SCHEDULES + " WHERE " + COL_SCHED_DOC_NAME + "=?", new String[]{docName});
    }

    public boolean updateDoctorProfile(String oldFName, String oldLName, String newFName, String newLName, String spec, String qual, String fee) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROF_FNAME, newFName);
        values.put(COL_PROF_LNAME, newLName);
        if (spec != null && !spec.isEmpty()) values.put(COL_PROF_SPEC, spec);
        if (qual != null && !qual.isEmpty()) values.put(COL_PROF_QUAL, qual);
        values.put(COL_PROF_FEE, fee);
        return db.update(TABLE_DOC_PROFILES, values, COL_PROF_FNAME + "=? AND " + COL_PROF_LNAME + "=?", new String[]{oldFName, oldLName}) > 0;
    }

    public boolean updateDoctorSchedule(String docName, String days, String time, String actionType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SCHED_DAYS, days);
        values.put(COL_SCHED_TIME, time);
        values.put(COL_SCHED_ACTION, actionType);
        if (db.update(TABLE_SCHEDULES, values, COL_SCHED_DOC_NAME + "=?", new String[]{docName}) == 0) {
            return saveSchedule(docName, days, time, actionType);
        }
        return true;
    }

    public boolean bookAppointment(String docName, String patientName, String day, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_APP_DOC_NAME, docName);
        values.put(COL_APP_PATIENT_NAME, patientName);
        values.put(COL_APP_DAY, day);
        values.put(COL_APP_TIME, time);
        return db.insert(TABLE_APPOINTMENTS, null, values) != -1;
    }

    public Cursor getDoctorAppointments(String docName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_APPOINTMENTS + " WHERE " + COL_APP_DOC_NAME + "=? ORDER BY " + COL_APP_ID + " ASC", new String[]{docName});
    }
}
