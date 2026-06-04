package com.example.electricitybills;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "_id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST = "final_cost";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_BILLS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MONTH + " TEXT UNIQUE, " +
                    COL_UNITS + " REAL, " +
                    COL_REBATE + " REAL, " +
                    COL_TOTAL_CHARGES + " REAL, " +
                    COL_FINAL_COST + " REAL" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // INSERT or UPDATE (upsert by month)
    public long upsertBill(BillRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH, record.month);
        cv.put(COL_UNITS, record.units);
        cv.put(COL_REBATE, record.rebate);
        cv.put(COL_TOTAL_CHARGES, record.totalCharges);
        cv.put(COL_FINAL_COST, record.finalCost);

        // Check if month exists
        Cursor c = db.query(TABLE_BILLS, new String[]{COL_ID},
                COL_MONTH + "=?", new String[]{record.month}, null, null, null);
        long result;
        if (c.moveToFirst()) {
            int id = c.getInt(0);
            result = db.update(TABLE_BILLS, cv, COL_ID + "=?",
                    new String[]{String.valueOf(id)});
        } else {
            result = db.insert(TABLE_BILLS, null, cv);
        }
        c.close();
        db.close();
        return result;
    }

    // GET ALL bills
    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Order by month index
        String orderCase = "CASE " + COL_MONTH +
                " WHEN 'January' THEN 1 WHEN 'February' THEN 2 WHEN 'March' THEN 3" +
                " WHEN 'April' THEN 4 WHEN 'May' THEN 5 WHEN 'June' THEN 6" +
                " WHEN 'July' THEN 7 WHEN 'August' THEN 8 WHEN 'September' THEN 9" +
                " WHEN 'October' THEN 10 WHEN 'November' THEN 11 WHEN 'December' THEN 12" +
                " END";
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_BILLS +
                " ORDER BY " + orderCase, null);
        while (c.moveToNext()) {
            BillRecord r = new BillRecord();
            r.id = c.getInt(c.getColumnIndexOrThrow(COL_ID));
            r.month = c.getString(c.getColumnIndexOrThrow(COL_MONTH));
            r.units = c.getDouble(c.getColumnIndexOrThrow(COL_UNITS));
            r.rebate = c.getDouble(c.getColumnIndexOrThrow(COL_REBATE));
            r.totalCharges = c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL_CHARGES));
            r.finalCost = c.getDouble(c.getColumnIndexOrThrow(COL_FINAL_COST));
            list.add(r);
        }
        c.close();
        db.close();
        return list;
    }

    // GET single bill by ID
    public BillRecord getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_BILLS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        BillRecord r = null;
        if (c.moveToFirst()) {
            r = new BillRecord();
            r.id = c.getInt(c.getColumnIndexOrThrow(COL_ID));
            r.month = c.getString(c.getColumnIndexOrThrow(COL_MONTH));
            r.units = c.getDouble(c.getColumnIndexOrThrow(COL_UNITS));
            r.rebate = c.getDouble(c.getColumnIndexOrThrow(COL_REBATE));
            r.totalCharges = c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL_CHARGES));
            r.finalCost = c.getDouble(c.getColumnIndexOrThrow(COL_FINAL_COST));
        }
        c.close();
        db.close();
        return r;
    }

    // DELETE bill
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BILLS, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}


