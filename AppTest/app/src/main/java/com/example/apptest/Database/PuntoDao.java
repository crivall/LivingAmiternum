package com.example.apptest.Database;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.apptest.Model.Punto;

import java.util.List;

@Dao
public abstract class PuntoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insert(Punto punto);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insert(List<Punto> punti);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insert(Punto[] punti);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insertVarArgs(Punto... punti);

    @Update
    public abstract void update(Punto punto);

    @Delete
    public abstract void delete(Punto punto);

    @Query("SELECT * FROM punti ORDER BY luogo DESC")
    public abstract List<Punto> findAll();

    //@Query("SELECT * FROM punti WHERE luogo=luogo")
    //public abstract Punto findById(String luogo);

    @Transaction
    public List<Punto> demo(Punto... punti){
        insertVarArgs(punti);
        return findAll();
    }



}
