package com.example.rehash.Methods;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class RehashInstanceDatabase extends SQLiteOpenHelper {

    private Context context;
    private static final String REHASH_INSTANCES_TABLE = "Rehash_Instances";

    private static final String REHASH_CHUNKS_TABLE = "Rehash_Chunks";

    private static final String INSTANCE_ID = "instance_Id";
    private static final String FILE_NAME = "file_Name";
    private static final String FILE_TYPE = "file_Type";
    private static final String FILE_TIMESTAMP = "file_Timestamp";
    private static final String ORIGINAL_FILE = "original_File";
    private static final String CONVERTED_FILE = "converted_File";
    private static final String REHASH_KEY = "rehash_Key";

    private static final String REHASH_KEY_ID = "rehash_Key_Id";

    private static final String CHAR_COUNT= "char_Count";
    private static final String REHASH_CHUNK = "rehash_Chunk";


    public RehashInstanceDatabase(@Nullable Context context){
        super(context,"Rehash_Database",null,1);
        this.context = context;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String mainTableQuery = "CREATE TABLE "+REHASH_INSTANCES_TABLE+" (" +
                INSTANCE_ID+" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                FILE_NAME+" TEXT NOT NULL," +
                FILE_TYPE+" TEXT NOT NULL," +
                FILE_TIMESTAMP+" TEXT," +
                ORIGINAL_FILE+" TEXT," +
                CONVERTED_FILE+" TEXT NOT NULL," +
                REHASH_KEY+" TEXT NOT NULL," +
                CHAR_COUNT+" INTEGER NOT NULL" +
                ");";
        String secondaryTableQuery = "CREATE TABLE "+REHASH_CHUNKS_TABLE+" (" +
                REHASH_KEY_ID+" TEXT NOT NULL," +
                REHASH_CHUNK+" TEXT NOT NULL" +
                ");";
        db.execSQL(mainTableQuery);
        db.execSQL(secondaryTableQuery);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS "+REHASH_INSTANCES_TABLE);
        db.execSQL("DROP TABLE IF EXISTS "+REHASH_CHUNKS_TABLE);
        onCreate(db);
    }
    public void addNewRehashInstance(RehashInstanceObject rehashInstance){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv1 = new ContentValues();
        cv1.put(FILE_NAME,rehashInstance.getRehashName());
        cv1.put(FILE_TYPE,rehashInstance.getRehashType());
        cv1.put(FILE_TIMESTAMP,rehashInstance.getRehashTimestamp().toString());
        if(rehashInstance.getOriginalFile()==null){
            cv1.put(ORIGINAL_FILE,"");
        }else {
            cv1.put(ORIGINAL_FILE,rehashInstance.getOriginalFile().getEncodedPath());
        }
        cv1.put(CONVERTED_FILE,rehashInstance.getOutputFile().getEncodedPath());
        cv1.put(REHASH_KEY,rehashInstance.getRehashKey());
        cv1.put(CHAR_COUNT,rehashInstance.getCharCount());
        db.insertOrThrow(REHASH_INSTANCES_TABLE,null,cv1);
        for (String chunk:rehashInstance.getRehashChunks()) {
            ContentValues cv2 = new ContentValues();
            cv2.put(REHASH_KEY_ID,rehashInstance.getRehashKey());
            cv2.put(REHASH_CHUNK,chunk);
            db.insertOrThrow(REHASH_CHUNKS_TABLE,null,cv2);
        }
        db.close();
    }
    public Cursor getAllRehashInstanceContent(){
        String query = "SELECT * FROM " + REHASH_INSTANCES_TABLE;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if (db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }
    public Cursor getAllRehashInstanceChunks(String rehashKey){
        String query = "SELECT rehash_Chunk FROM " + REHASH_CHUNKS_TABLE+" WHERE "+REHASH_KEY_ID+"==\'"+rehashKey+"\'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if (db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }
    public Cursor getRehashInstanceWhere(String column,String value){
        String query = "SELECT * FROM " + REHASH_INSTANCES_TABLE+" WHERE "+column+"==\'"+value+"\'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if (db != null) {
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    };

}
