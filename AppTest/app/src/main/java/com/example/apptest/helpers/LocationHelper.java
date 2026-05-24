package com.example.apptest.helpers;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.apptest.Utility.LocationPermissionHelper;

public class LocationHelper{


    private Context context;
    private LocationManager manager;



    public void start(Context context,LocationListener listener) {
        this.context = context;
        this.manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        int resulPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        if (resulPermission == PackageManager.PERMISSION_GRANTED) {
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000, 0, listener);
            manager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000, 0, listener);
        }
    }

    public void stop( LocationListener listener){
         manager.removeUpdates(listener);
    }


}
