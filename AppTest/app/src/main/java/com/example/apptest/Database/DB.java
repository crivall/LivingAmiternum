package com.example.apptest.Database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.apptest.Model.Punto;

@Database(entities = {Punto.class}, version = 2)
public abstract class DB extends RoomDatabase {

    public abstract PuntoDao getPuntoDao();

    private static volatile DB instance = null;

    public static synchronized DB getInstance(Context context){

        if(instance == null){
            synchronized (DB.class){
                if(instance == null) {
                    instance = Room.databaseBuilder(context, DB.class, "RoomDB.db").build();
                }
            }
        }
        return instance;
    }


}
