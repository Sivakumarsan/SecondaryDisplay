package com.example.secondarydisplay;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.secondarydisplay.viewmodel.SharedData;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database and Table Constants
    private static final String DATABASE_NAME = "Users.db";
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_NAME = "user_table";
    public static final String LOGIN_LOG_TABLE = "login_log_table";
    public static final String TEST_TABLE = "test_table";
    public static final String ENTRY_TABLE = "entry_table";
    public static final String SAMPLE_LOG_TABLE = "sample_log_table"; // New Table


    // User Table Columns
    public static final String COL_1 = "ID";
    public static final String COL_2 = "NAME";
    public static final String COL_3 = "ROLE";
    public static final String COL_4 = "ID_NUMBER";
    public static final String COL_5 = "PASSWORD";

    // Login Log Table Columns
    public static final String LOGIN_ID = "LOG_ID";
    public static final String LOGIN_USERNAME = "USERNAME";
    public static final String LOGIN_USER_ID = "USER_ID";
    public static final String LOGIN_TIMESTAMP = "TIMESTAMP";

    // Test Table Columns
    public static final String ID_COL = "id";
    public static final String TIMESTAMP_COL = "TIMESTAMP";
    public static final String SOURCEMOTORRPM_COL = "SOURCEMOTORRPM";
    public static final String COLLIMATORRPM_COL = "COLLIMATORRPM";
    public static final String MODE_COL = "MODE";
    public static final String TIME_COL = "TIME";
    public static final String OPDURATION_COL = "OPDURATION";
    public static final String NAME_COL = "NAMEOFTEST";

    // Test Table Columns
    public static final String ID_COL2 = "id";
    public static final String TIMESTAMP_COL_E = "TIMESTAMP";
    public static final String SOURCEMOTORRPM_COL_E = "SOURCEMOTORRPM";
    public static final String COLLIMATORRPM_COL_E = "COLLIMATORRPM";
    public static final String MODE_COL_E = "MODE";
    public static final String TIME_COL_E = "TIME";
    public static final String OPDURATION_COL_E = "OPDURATION";
    public static final String NAME_COL_E = "NAMEOFTEST";

    // Sample Log Table Columns
    public static final String SAMPLE_ID = "SI_NO"; // Auto-increment ID
    public static final String SAMPLE_NAME = "SAMPLE_NAME";
    public static final String SAMPLE_USERNAME = "USERNAME";
    public static final String SAMPLE_ITERATION = "ITERATION_NUMBER"; // New column added
    public static final String SAMPLE_IN_TIME = "IN_TIME";
    public static final String SAMPLE_RPM1 = "RPM1";
    public static final String SAMPLE_RPM2 = "RPM2";
    public static final String SAMPLE_MFC = "MFC";
    public static final String SAMPLE_SHUTTER_MODE = "MODE";
    public static final String SAMPLE_OP_TIME = "OPERATING_TIME";
    public static final String SAMPLE_END_TIME = "END_TIME";

    // Add these constants after your existing table column definitions
    public static final String SAMPLE_TABLE = "sample_table";
    public static final String SAMPLE_SI_NO = "SI_NO";
    public static final String SAMPLE_USER_NAME = "USERNAME";
    public static final String SAMPLE_NAME_ID = "SAMPLE_NAME_ID";
    public static final String SAMPLE_ITERATION_NO = "ITERATION";
    public static final String SAMPLE_SOURCE_RPM = "SOURCE_RPM";
    public static final String SAMPLE_COLLIMATOR_RPM = "COLLIMATOR_RPM";
    public static final String SAMPLE_HELIUM_FLOW = "HELIUM_FLOW_RATE";
    public static final String SAMPLE_SHUTTERMODE = "SHUTTER_MODE";
    public static final String SAMPLE_EXPOSURE_TIME = "EXPOSURE_TIME";
    public static final String SAMPLE_OPERATIONAL_TIME = "OPERATIONAL_TIME";
    public static final String SAMPLE_REMARKS = "REMARKS";
    public static final String SAMPLE_TIMESTAMP = "TIMESTAMP";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create User Table
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_2 + " TEXT, " +
                COL_3 + " TEXT, " +
                COL_4 + " TEXT, " +
                COL_5 + " TEXT)");

        // Create Login Log Table
        db.execSQL("CREATE TABLE " + LOGIN_LOG_TABLE + " (" +
                LOGIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                LOGIN_USERNAME + " TEXT, " +
                LOGIN_USER_ID + " TEXT, " +
                LOGIN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Create Test Table
        db.execSQL("CREATE TABLE " + TEST_TABLE + " (" +
                ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                TIMESTAMP_COL + " TEXT, " +
                SOURCEMOTORRPM_COL + " TEXT, " +
                COLLIMATORRPM_COL + " TEXT, " +
                MODE_COL + " TEXT, " +
                TIME_COL + " TEXT, " +
                OPDURATION_COL + " TEXT, " +
                NAME_COL + " TEXT)");

        //Entry table
        db.execSQL("CREATE TABLE "+ ENTRY_TABLE+" (" +
                ID_COL2 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                TIMESTAMP_COL_E + " TEXT, " +
                SOURCEMOTORRPM_COL_E + " TEXT, " +
                COLLIMATORRPM_COL_E + " TEXT, " +
                MODE_COL_E + " TEXT, " +
                TIME_COL_E + " TEXT, " +
                OPDURATION_COL_E + " TEXT, " +
                NAME_COL_E + " TEXT)");

        // Create Sample Log Table
        db.execSQL("CREATE TABLE " + SAMPLE_LOG_TABLE + " (" +
                SAMPLE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                SAMPLE_NAME + " TEXT, " +
                SAMPLE_USERNAME + " TEXT, " +
                SAMPLE_ITERATION + " INTEGER," +
                SAMPLE_IN_TIME + " TEXT, " +
                SAMPLE_RPM1 + " TEXT, " +
                SAMPLE_RPM2 + " TEXT, " +
                SAMPLE_MFC + " TEXT, " +
                SAMPLE_SHUTTER_MODE + " TEXT, " +
                SAMPLE_OP_TIME + " TEXT, " +
                SAMPLE_END_TIME + " TEXT)");

        // Create Sample Table
        db.execSQL("CREATE TABLE " + SAMPLE_TABLE + " (" +
                SAMPLE_SI_NO + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                SAMPLE_USER_NAME + " TEXT, " +
                SAMPLE_NAME_ID + " TEXT, " +
                SAMPLE_SOURCE_RPM + " TEXT, " +
                SAMPLE_ITERATION_NO + " INTEGER, " + // Added iteration column
                SAMPLE_COLLIMATOR_RPM + " TEXT, " +
                SAMPLE_HELIUM_FLOW + " TEXT, " +
                SAMPLE_SHUTTERMODE + " TEXT, " +
                SAMPLE_EXPOSURE_TIME + " TEXT, " +
                SAMPLE_OPERATIONAL_TIME + " TEXT, " +
                SAMPLE_REMARKS + " TEXT, " +
                SAMPLE_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS cycle_configs (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "data TEXT NOT NULL" +
                        ");"
        );

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            // Add any future upgrade logic here if needed
            db.execSQL("DROP TABLE IF EXISTS " + TEST_TABLE);
            onCreate(db);
        }
    }
    // Save cycle config
/*    public boolean saveCycleConfig(String name, String data) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("data", data);

        long result = db.insert("cycle_configs", null, values);
        return result != -1;
    }*/

    public boolean saveOrUpdateCycleConfig(String name, String json) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("data", json);

        // Check if the name already exists
        Cursor cursor = db.rawQuery("SELECT * FROM cycle_configs WHERE name = ?", new String[]{name});
        boolean exists = cursor.moveToFirst();
        cursor.close();

        long result;
        if (exists) {
            // Update existing
            result = db.update("cycle_configs", values, "name = ?", new String[]{name});
        } else {
            // Insert new
            result = db.insert("cycle_configs", null, values);
        }

        return result != -1;
    }
    public boolean deleteCycleByName(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete("cycle_configs", "name = ?", new String[]{name});
        return deletedRows > 0;
    }

    // Load all saved configs
    public List<String> getAllCycleNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM cycle_configs", null);

        if (cursor.moveToFirst()) {
            do {
                names.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return names;
    }

    // Load data by name
    public String getCycleDataByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT data FROM cycle_configs WHERE name = ?", new String[]{name});

        String data = null;
        if (cursor.moveToFirst()) {
            data = cursor.getString(0);
        }
        cursor.close();
        return data;
    }


    // Insert User Data
    public boolean insertData(String name, String role, String idNumber, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, name);
        contentValues.put(COL_3, role);
        contentValues.put(COL_4, idNumber);

        // Hash the password before storing it
        contentValues.put(COL_5, hashPassword(password));

        long result = db.insert(TABLE_NAME, null, contentValues);
        db.close();
        return result != -1; // Returns true if insertion is successful
    }

    public boolean deleteData(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_1 + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    public boolean updateData(int id, String name, String role, String idNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, name);
        contentValues.put(COL_3, role);
        contentValues.put(COL_4, idNumber);

        int result = db.update(TABLE_NAME, contentValues, COL_1 + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }


    // Hash Password
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get User for Login Validation
    public Cursor getUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE NAME = ? AND PASSWORD = ?",
                new String[]{username, hashPassword(password)});
        return cursor;
    }

    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_5, hashPassword(newPassword)); // Hashing the new password

        int result = db.update(TABLE_NAME, contentValues, COL_2 + " = ?", new String[]{username});
        db.close();
        return result > 0; // Returns true if at least one row is updated
    }


    // Check if User Exists
    public boolean checkUserExists(String name, String idNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE NAME = ? OR ID_NUMBER = ?",
                new String[]{name, idNumber});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
    public boolean UserExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + COL_2 + " = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Log User Login
    public boolean logUserLogin(String username, String userId, String timeStamp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(LOGIN_USERNAME, username);
        contentValues.put(LOGIN_USER_ID, userId);
        contentValues.put(LOGIN_TIMESTAMP,timeStamp);
        long result = db.insert(LOGIN_LOG_TABLE, null, contentValues);
        db.close();
        return result != -1;
    }

    public Cursor getAllDataFromTable(String tableName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + tableName, null);
    }


    public List<SavedData> getAllSavedData() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<SavedData> savedDataList = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT * FROM test_table", null);

        if (cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") SavedData data = new SavedData(
                        cursor.getInt(cursor.getColumnIndex("id")),
                        cursor.getString(cursor.getColumnIndex("NAMEOFTEST")),
                        cursor.getString(cursor.getColumnIndex("SOURCEMOTORRPM")),
                        cursor.getString(cursor.getColumnIndex("COLLIMATORRPM")),
                        cursor.getString(cursor.getColumnIndex("MODE")),
                        cursor.getString(cursor.getColumnIndex("TIME"))
                );
                savedDataList.add(data);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return savedDataList;
    }

    public SavedData getDataByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                "test_table", // Replace with your actual table name
                null, // All columns
                "name = ?", // WHERE clause to find by name
                new String[]{name}, // Arguments for WHERE clause
                null, // GROUP BY
                null, // HAVING
                null // ORDER BY
        );

        if (cursor != null && cursor.moveToFirst()) {
            // Retrieve the data from the cursor based on column index
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String rpm1Value = cursor.getString(cursor.getColumnIndexOrThrow("rpm1Value"));
            String rpm2Value = cursor.getString(cursor.getColumnIndexOrThrow("rpm2Value"));
            String modeState = cursor.getString(cursor.getColumnIndexOrThrow("modeState"));
            String timeValue = cursor.getString(cursor.getColumnIndexOrThrow("timeValue"));

            cursor.close();

            // Return a new SavedData object with the fetched values
            return new SavedData(id, name, rpm1Value, rpm2Value, modeState, timeValue);
        }

        if (cursor != null) {
            cursor.close();
        }

        return null; // Return null if no matching data is found
    }

    // Insert Test Log
    public long testLog(String timeStamp, String rpm1Value, String rpm2Value, String modeState, String timeValue, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TIMESTAMP_COL, timeStamp);
        values.put(SOURCEMOTORRPM_COL, rpm1Value);
        values.put(COLLIMATORRPM_COL, rpm2Value);
        values.put(MODE_COL, modeState);
        values.put(TIME_COL, timeValue);
        values.put(NAME_COL, name);

        long id = db.insert(TEST_TABLE, null, values);
        db.close();
        return id;
    }

    // Insert data Log
    public long enterLog(String timeStamp, String rpm1Value, String rpm2Value, String modeState, String timeValue, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TIMESTAMP_COL_E, timeStamp);
        values.put(SOURCEMOTORRPM_COL_E, rpm1Value);
        values.put(COLLIMATORRPM_COL_E, rpm2Value);
        values.put(MODE_COL_E, modeState);
        values.put(TIME_COL_E, timeValue);
        values.put(NAME_COL_E, name);

        long id = db.insert(ENTRY_TABLE, null, values);
        db.close();
        return id;
    }

    // Update Operation Duration
    public void updateOpDuration(long id, String opDuration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(OPDURATION_COL, opDuration);
        db.update(TEST_TABLE, values, ID_COL + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Retrieve Login Logs
    public Cursor getLoginLog() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + LOGIN_LOG_TABLE, null);
    }
    public Cursor getLastUser(){
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + LOGIN_LOG_TABLE + " ORDER BY log_id DESC LIMIT 1", null);
    }
    public Cursor getLastEntry() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + ENTRY_TABLE + " ORDER BY id DESC LIMIT 1", null);
    }
    public Cursor getTableData(String tableName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + tableName, null);
    }


    // Insert a new sample log when button is clicked
    /*public long logSampleEntry(String sampleName, String username, String inTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SAMPLE_NAME, sampleName);
        values.put(SAMPLE_USERNAME, username);
        values.put(SAMPLE_IN_TIME, inTime);

        long id = db.insert(SAMPLE_LOG_TABLE, null, values);
        db.close();
        return id;
    }*/

    // Insert a new sample log when button is clicked
    public long logSampleEntry(String sampleName, String username, String inTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Get the latest iteration number for the given sampleName
        int iterationNumber = getIterationNumber(sampleName) + 1;

        ContentValues values = new ContentValues();
        values.put(SAMPLE_NAME, sampleName);
        values.put(SAMPLE_USERNAME, username);
        values.put(SAMPLE_IN_TIME, inTime);
        values.put(SAMPLE_ITERATION, iterationNumber); // Store iteration number

        long id = db.insert(SAMPLE_LOG_TABLE, null, values);
        db.close();
        return id;
    }

    // Get the latest iteration number for a sampleName
    private int getIterationNumber(String sampleName) {
        SQLiteDatabase db = this.getReadableDatabase();
        int iterationNumber = 0; // Default value if no entry exists

        Cursor cursor = db.rawQuery("SELECT MAX(" + SAMPLE_ITERATION + ") FROM " + SAMPLE_LOG_TABLE +
                " WHERE " + SAMPLE_NAME + "=?", new String[]{sampleName});
        if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
            iterationNumber = cursor.getInt(0); // Get the highest iteration number
        }
        cursor.close();
//        db.close();
        return iterationNumber; // Return the highest iteration number found
    }
    // Check if sampleId exists before updating
    private boolean isSampleIdExists(long sampleId, SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT * FROM " + SAMPLE_LOG_TABLE + " WHERE " + SAMPLE_ID + " = ?",
                new String[]{String.valueOf(sampleId)});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public int updateSampleRPM(long sampleId, String rpm1, String rpm2, String mfc, String mode) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if sampleId exists
        if (!isSampleIdExists(sampleId, db)) {
            Log.e("Database", "updateSampleRPM: Sample ID " + sampleId + " does not exist!");
            db.close();
            return 0; // No update done
        }

        ContentValues values = new ContentValues();
        values.put(SAMPLE_RPM1, rpm1);
        values.put(SAMPLE_RPM2, rpm2);
        values.put(SAMPLE_MFC, mfc);
        values.put(SAMPLE_SHUTTER_MODE, mode);

        int rowsUpdated = db.update(SAMPLE_LOG_TABLE, values, SAMPLE_ID + "=?", new String[]{String.valueOf(sampleId)});
        Log.d("Database", "updateSampleRPM: Rows Updated = " + rowsUpdated);

        db.close();
        return rowsUpdated;
    }

    public int updateSampleOperatingTime(long sampleId, String opTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if sampleId exists
        if (!isSampleIdExists(sampleId, db)) {
            Log.e("Database", "updateSampleOperatingTime: Sample ID " + sampleId + " does not exist!");
            db.close();
            return 0;
        }

        ContentValues values = new ContentValues();
        values.put(SAMPLE_OP_TIME, opTime);

        int rowsUpdated = db.update(SAMPLE_LOG_TABLE, values, SAMPLE_ID + "=?", new String[]{String.valueOf(sampleId)});
        Log.d("Database", "updateSampleOperatingTime: Rows Updated = " + rowsUpdated);

        db.close();
        return rowsUpdated;
    }

    public int updateSampleEndTime(long sampleId, String endTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if sampleId exists
        if (!isSampleIdExists(sampleId, db)) {
            Log.e("Database", "updateSampleEndTime: Sample ID " + sampleId + " does not exist!");
            db.close();
            return 0;
        }

        ContentValues values = new ContentValues();
        values.put(SAMPLE_END_TIME, endTime);

        int rowsUpdated = db.update(SAMPLE_LOG_TABLE, values, SAMPLE_ID + "=?", new String[]{String.valueOf(sampleId)});
        Log.d("Database", "updateSampleEndTime: Rows Updated = " + rowsUpdated);

        db.close();
        return rowsUpdated;
    }
    // Log a new sample entry when user starts the process
    public long logSampleEntry2(String username, String sampleNameId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int iteration = getIterationNumber2(sampleNameId) + 1;

        ContentValues values = new ContentValues();
        values.put(SAMPLE_USER_NAME, username); // corrected constant
        values.put(SAMPLE_NAME_ID, sampleNameId);
        values.put(SAMPLE_ITERATION_NO, iteration);
        values.put(SAMPLE_TIMESTAMP, getCurrentTimestamp());

        long id = db.insert(SAMPLE_TABLE, null, values);
        db.close();
        return id;
    }
    public boolean updateSampleEntry(long sampleSiNo, String newSampleNameId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_NAME_ID, newSampleNameId);

        int rowsAffected = db.update(
                SAMPLE_TABLE,
                values,
                SAMPLE_SI_NO + " = ?",
                new String[]{String.valueOf(sampleSiNo)}
        );

        db.close();
        return rowsAffected > 0;
    }

    // Get the latest iteration number for a given sample name and ID
    private int getIterationNumber2(String sampleNameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int iterationNumber = 0;

        Cursor cursor = db.rawQuery(
                "SELECT MAX(" + SAMPLE_ITERATION_NO + ") FROM " + SAMPLE_TABLE +
                        " WHERE " + SAMPLE_NAME_ID + "=?",
                new String[]{sampleNameId});

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            iterationNumber = cursor.getInt(0);
        }

        cursor.close();
        return iterationNumber;
    }



    // Update sample entries when start button is clicked
    /*public int updateSampleStart(long sampleId, String sourceRpm, String collimatorRpm,
                                 String heliumFlowRate, String shutterMode, String exposureTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_SOURCE_RPM, sourceRpm);
        values.put(SAMPLE_COLLIMATOR_RPM, collimatorRpm);
        values.put(SAMPLE_HELIUM_FLOW, heliumFlowRate);
        values.put(SAMPLE_SHUTTERMODE, shutterMode);
        values.put(SAMPLE_EXPOSURE_TIME, exposureTime);

        int rowsUpdated = db.update(SAMPLE_TABLE, values, SAMPLE_SI_NO + "=?",
                new String[]{String.valueOf(sampleId)});
        db.close();
        return rowsUpdated;
    }*/

    // Update only RPM and Helium Flow when start button is clicked
    public int updateSampleRpmAndFlow(long sampleId, String sourceRpm, String collimatorRpm, String heliumFlowRate) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_SOURCE_RPM, sourceRpm);
        values.put(SAMPLE_COLLIMATOR_RPM, collimatorRpm);
        values.put(SAMPLE_HELIUM_FLOW, heliumFlowRate);

        int rowsUpdated = db.update(SAMPLE_TABLE, values, SAMPLE_SI_NO + "=?",
                new String[]{String.valueOf(sampleId)});
        db.close();
        return rowsUpdated;
    }
    // Update only shutter mode and exposure time
    public int updateSampleModeAndExposure(long sampleId, String shutterMode, String exposureTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_SHUTTERMODE, shutterMode);
        values.put(SAMPLE_EXPOSURE_TIME, exposureTime);

        int rowsUpdated = db.update(SAMPLE_TABLE, values, SAMPLE_SI_NO + "=?",
                new String[]{String.valueOf(sampleId)});
        db.close();
        return rowsUpdated;
    }

    public void updateOperationalTime(long sampleId, String operationalTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_OPERATIONAL_TIME, operationalTime);

        db.update(SAMPLE_TABLE, values, SAMPLE_SI_NO + "=?",
                new String[]{String.valueOf(sampleId)});
        db.close();
    }


    // Update the remaining details when system is stopped
    public int updateSampleStop(long sampleId, String operationalTime, String remarks) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(SAMPLE_OPERATIONAL_TIME, operationalTime);
        values.put(SAMPLE_REMARKS, remarks);

        int rowsUpdated = db.update(SAMPLE_TABLE, values, SAMPLE_SI_NO + "=?",
                new String[]{String.valueOf(sampleId)});
        db.close();
        return rowsUpdated;
    }

    public class Cycle {
        public long exposureTimeMillis;
        public long timeOffMillis;

        public Cycle(long exposureTimeMillis, long timeOffMillis) {
            this.exposureTimeMillis = exposureTimeMillis;
            this.timeOffMillis = timeOffMillis;
        }
    }

    public void insertCycleStep(
            long sampleId,
            String sourceRpm,
            String iteration,
            String collimatorRpm,
            String heliumFlow,
            String shutterMode,
            String exposureTime,
            String operationalTime,
            String remarks
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(SAMPLE_NAME_ID, sampleId);
        values.put(SAMPLE_SOURCE_RPM, sourceRpm);
        values.put(SAMPLE_ITERATION_NO, iteration);
        values.put(SAMPLE_COLLIMATOR_RPM, collimatorRpm);
        values.put(SAMPLE_HELIUM_FLOW, heliumFlow);
        values.put(SAMPLE_SHUTTERMODE, shutterMode);
        values.put(SAMPLE_EXPOSURE_TIME, exposureTime);
        values.put(SAMPLE_OPERATIONAL_TIME, operationalTime);
        values.put(SAMPLE_REMARKS, remarks);
        values.put(SAMPLE_TIMESTAMP, getCurrentDateTime());  // ✅ Add timestamp if needed

        long result = db.insert(SAMPLE_TABLE, null, values);

        if (result == -1) {
            Log.e("DB_ERROR", "❌ Failed to insert into SAMPLE_TABLE");
        } else {
            Log.d("DB_SUCCESS", "✅ Inserted into SAMPLE_TABLE with row ID: " + result);
        }

        db.close();
    }

    public void insertCycleRow(
            long sampleId,
            int cycleNo,
            String exposureTime,
            String timeOff,
            String remarks
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("SAMPLE_ID", sampleId);
        values.put("CYCLE_NO", cycleNo);
        values.put("EXPOSURE_TIME", exposureTime);
        values.put("TIME_OFF", timeOff);
        values.put("REMARKS", remarks);

        long rowId = db.insert("CYCLE_TABLE", null, values);
        if (rowId == -1) {
            Log.e("DB_ERROR", "❌ Failed to insert into CYCLE_TABLE");
        } else {
            Log.d("DB_SUCCESS", "✅ Inserted into CYCLE_TABLE with row ID: " + rowId);
        }
        db.close();
    }


    public String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get all sample entries
    public Cursor getAllSamples() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(SAMPLE_TABLE, null, null, null, null, null,
                SAMPLE_SI_NO + " DESC");
    }

    // Get the latest sample entry
    public Cursor getLatestSample() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(SAMPLE_TABLE, null, null, null, null, null,
                SAMPLE_SI_NO + " DESC", "1");
    }

    // Helper method to get current timestamp
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}