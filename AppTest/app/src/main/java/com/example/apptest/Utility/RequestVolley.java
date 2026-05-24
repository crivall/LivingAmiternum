package com.example.apptest.Utility;

import android.content.Context;
import android.util.Log;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class RequestVolley {

    public interface OnCompleteCallback {
        void onCompleted(String response);
    }

    private RequestQueue queue;

    private volatile static RequestVolley instance = null;

    public synchronized static RequestVolley getInstance(Context context) {
        if(instance == null) {
            synchronized (RequestVolley.class) {
                if(instance == null) instance = new RequestVolley(context);
            }
        }
        return instance;
    }

    private RequestVolley(Context context) {
        queue = Volley.newRequestQueue(context);
    }

    public void doGetRequest(String urlAddress, final OnCompleteCallback callback) {

        StringRequest request = new StringRequest(urlAddress, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if(callback != null) callback.onCompleted(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                System.out.println("ERROR "+ error.getMessage());
                Log.e("TAG", "Error: " + error.getMessage());
                if(callback != null) callback.onCompleted(null);
            }
        });
        queue.add(request);
    }
}
