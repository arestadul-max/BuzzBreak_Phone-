package com.example.buzzbreakphone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * SQLite helper class for managing screen time usage data.
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "wellness.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table for screen time usage
    public static final String TABLE_SCREEN_USAGE = "wellness_screen_usage";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_SECONDS = "seconds";
    
    // Table for rewards
    public static final String TABLE_REWARDS = "wellness_rewards";
    public static final String COLUMN_REWARD_ID = "_id";
    public static final String COLUMN_EARNED_ON = "earned_on";
    public static final String COLUMN_REASON = "reason";
    public static final String COLUMN_POINTS = "points";
    public static final String COLUMN_REDEEMED = "redeemed";
    
    // Table for wallet balance
    public static final String TABLE_WALLET = "wellness_wallet";
    public static final String COLUMN_WALLET_ID = "_id";
    public static final String COLUMN_BALANCE = "balance";
    
    private static final String CREATE_SCREEN_USAGE_TABLE = 
            "CREATE TABLE " + TABLE_SCREEN_USAGE + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_DATE + " TEXT NOT NULL, " +
            COLUMN_SECONDS + " INTEGER NOT NULL DEFAULT 0);";
            
    private static final String CREATE_REWARDS_TABLE = 
            "CREATE TABLE " + TABLE_REWARDS + " (" +
            COLUMN_REWARD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_EARNED_ON + " TEXT NOT NULL, " +
            COLUMN_REASON + " TEXT NOT NULL, " +
            COLUMN_POINTS + " INTEGER NOT NULL, " +
            COLUMN_REDEEMED + " INTEGER NOT NULL DEFAULT 0);";
            
    private static final String CREATE_WALLET_TABLE = 
            "CREATE TABLE " + TABLE_WALLET + " (" +
            COLUMN_WALLET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_BALANCE + " INTEGER NOT NULL DEFAULT 0);";
            
    private static final String CREATE_SCREEN_USAGE_INDEX = 
            "CREATE INDEX idx_screen_usage_date ON " + TABLE_SCREEN_USAGE + " (" + COLUMN_DATE + ");";
            
    private static final String CREATE_REWARDS_INDEX = 
            "CREATE INDEX idx_rewards_earned_on ON " + TABLE_REWARDS + " (" + COLUMN_EARNED_ON + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database tables");
        db.execSQL(CREATE_SCREEN_USAGE_TABLE);
        db.execSQL(CREATE_REWARDS_TABLE);
        db.execSQL(CREATE_WALLET_TABLE);
        db.execSQL(CREATE_SCREEN_USAGE_INDEX);
        db.execSQL(CREATE_REWARDS_INDEX);
        
        // Initialize wallet with 0 balance
        ContentValues values = new ContentValues();
        values.put(COLUMN_BALANCE, 0);
        db.insert(TABLE_WALLET, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        // For now, we'll just drop and recreate tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCREEN_USAGE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REWARDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WALLET);
        onCreate(db);
    }
    
    /**
     * Get screen time usage for a specific date
     */
    public long getScreenTimeForDate(String date) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_SCREEN_USAGE, 
                new String[]{COLUMN_SECONDS}, 
                COLUMN_DATE + " = ?", 
                new String[]{date}, 
                null, null, null);
        
        long seconds = 0;
        if (cursor.moveToFirst()) {
            seconds = cursor.getLong(0);
        }
        cursor.close();
        return seconds;
    }
    
    /**
     * Add screen time usage for a specific date
     */
    public void addScreenTimeForDate(String date, long seconds) {
        SQLiteDatabase db = getWritableDatabase();
        
        // Check if record exists for this date
        Cursor cursor = db.query(TABLE_SCREEN_USAGE, 
                new String[]{COLUMN_ID}, 
                COLUMN_DATE + " = ?", 
                new String[]{date}, 
                null, null, null);
        
        if (cursor.moveToFirst()) {
            // Update existing record
            long id = cursor.getLong(0);
            cursor.close();
            
            ContentValues values = new ContentValues();
            values.put(COLUMN_SECONDS, seconds);
            db.update(TABLE_SCREEN_USAGE, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        } else {
            // Insert new record
            cursor.close();
            
            ContentValues values = new ContentValues();
            values.put(COLUMN_DATE, date);
            values.put(COLUMN_SECONDS, seconds);
            db.insert(TABLE_SCREEN_USAGE, null, values);
        }
    }
    
    /**
     * Get today's screen time usage
     */
    public long getTodayScreenTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        return getScreenTimeForDate(today);
    }
    
    /**
     * Add screen time for today
     */
    public void addTodayScreenTime(long seconds) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        addScreenTimeForDate(today, seconds);
    }
    
    /**
     * Get wallet balance
     */
    public int getWalletBalance() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_WALLET, 
                new String[]{COLUMN_BALANCE}, 
                null, null, null, null, null);
        
        int balance = 0;
        if (cursor.moveToFirst()) {
            balance = cursor.getInt(0);
        }
        cursor.close();
        return balance;
    }
    
    /**
     * Set wallet balance
     */
    public void setWalletBalance(int balance) {
        SQLiteDatabase db = getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_BALANCE, balance);
        db.update(TABLE_WALLET, values, null, null);
    }
    
    /**
     * Add points to wallet
     */
    public void addPointsToWallet(int points) {
        int currentBalance = getWalletBalance();
        setWalletBalance(currentBalance + points);
    }
    
    /**
     * Deduct points from wallet
     */
    public boolean deductPointsFromWallet(int points) {
        int currentBalance = getWalletBalance();
        if (currentBalance >= points) {
            setWalletBalance(currentBalance - points);
            return true;
        }
        return false; // Not enough points
    }
    
    /**
     * Add reward record
     */
    public void addReward(String reason, int points) {
        SQLiteDatabase db = getWritableDatabase();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String earnedOn = sdf.format(new Date());
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_EARNED_ON, earnedOn);
        values.put(COLUMN_REASON, reason);
        values.put(COLUMN_POINTS, points);
        values.put(COLUMN_REDEEMED, 0); // Not redeemed yet
        
        db.insert(TABLE_REWARDS, null, values);
    }
}