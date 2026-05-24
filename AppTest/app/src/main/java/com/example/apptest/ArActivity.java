package com.example.apptest;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.apptest.Database.DB;
import com.example.apptest.Model.Punto;
import com.example.apptest.Utility.LocationPermissionHelper;
import com.example.apptest.Utility.RequestVolley;
import com.example.apptest.helpers.CameraPermissionHelper;
import com.example.apptest.helpers.LocationHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.ar.core.Anchor;
import com.google.ar.core.Config;
import com.google.ar.core.Frame;
import com.google.ar.core.GeospatialPose;
import com.google.ar.core.Pose;
import com.google.ar.core.Session;
import com.google.ar.core.TrackingState;
import com.google.ar.core.exceptions.CameraNotAvailableException;
import com.google.ar.core.exceptions.UnavailableApkTooOldException;
import com.google.ar.core.exceptions.UnavailableArcoreNotInstalledException;
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException;
import com.google.ar.core.exceptions.UnavailableSdkTooOldException;
import com.google.ar.sceneform.AnchorNode;
import com.google.ar.sceneform.ArSceneView;
import com.google.ar.sceneform.FrameTime;
import com.google.ar.sceneform.Node;
import com.google.ar.sceneform.math.Quaternion;
import com.google.ar.sceneform.math.Vector3;
import com.google.ar.sceneform.rendering.ModelRenderable;
import com.google.ar.sceneform.rendering.ViewRenderable;
import com.google.ar.sceneform.ux.TransformableNode;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ArActivity extends AppCompatActivity implements OnMapReadyCallback, LocationListener, SensorEventListener {
//ho rimosso la richiesta di dowload dei dati perchè non ho il file
    private ArSceneView arSceneView;
    private Session session;
    private List<Punto> data = new ArrayList<>();
    private Location userLocation;
    private GoogleMap googleMap;



    private LocationHelper locationHelper=new LocationHelper(); ;
    private boolean created = false;
    private SensorManager mSensorManager;
    private Sensor mRotationSensor;
    private Marker myMarker;



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ar_activity);
        // Inizializza la vista della scena AR
        arSceneView = findViewById(R.id.ar_scene_view);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapTest);

        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mRotationSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);

        ConnectivityManager cm = (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = cm.getActiveNetworkInfo();

        // Configura la sessione ARCore
        session = null;
        try {
            if (!CameraPermissionHelper.hasCameraPermission(this)) {
                CameraPermissionHelper.requestCameraPermission(this);
            }
            if (!LocationPermissionHelper.hasFineLocationPermission(this)) {
                LocationPermissionHelper.requestFineLocationPermission(this);
            }

            locationHelper.start(this,this);
            session = new Session(getApplicationContext());

            Config config = new Config(session);

            config.setUpdateMode(Config.UpdateMode.LATEST_CAMERA_IMAGE);
            config.setGeospatialMode(Config.GeospatialMode.ENABLED);
            session.configure(config);
            arSceneView.setupSession(session);


        } catch (UnavailableArcoreNotInstalledException | UnavailableApkTooOldException |
                 UnavailableSdkTooOldException | UnavailableDeviceNotCompatibleException e) {
            e.printStackTrace();

            Log.d("ARSession", "il problema è nell'oncreate");
        }



       /* if(networkInfo != null && networkInfo.isConnectedOrConnecting()){
            RequestVolley.getInstance(getApplicationContext())
                    .doGetRequest("http://192.168.43.240/places.json", new RequestVolley.OnCompleteCallback() {
                        @Override
                        public void onCompleted(String response) {
                            try{
                                JSONObject obj = new JSONObject(response);
                                JSONArray jsonArray = obj.getJSONArray("places");
                                data.clear();
                                for(int i= 0; i<jsonArray.length();i++){
                                    JSONObject object = jsonArray.optJSONObject(i);
                                    if(object!=null){
                                        data.add(Punto.parseJson(object));
                                    }
                                }
                            } catch (JSONException e){
                                e.printStackTrace();
                                Toast.makeText(getApplicationContext(), "Something goes wrong...", Toast.LENGTH_SHORT).show();
                            }


                            Thread save = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    DB.getInstance(getApplicationContext()).getPuntoDao().insert(data);
                                }
                            });
                            save.start();
                            try {
                                save.join();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    });
        } else {
            Toast.makeText(getApplicationContext(), "Connection disabled", Toast.LENGTH_SHORT).show();
            data.clear();
            new Thread(new Runnable() {
                @Override
                public void run() {
                    data.addAll(DB.getInstance(getApplicationContext()).getPuntoDao().findAll());
                }
            }).start();
        }*/

        mapFragment.getMapAsync(this);

    }

    @Override
    protected void onResume() {
        super.onResume();
        locationHelper.start(this,this);
        if (arSceneView != null) {
            try {
                arSceneView.resume();
                arSceneView.getScene().addOnUpdateListener(this::onUpdateFrame);
            } catch (CameraNotAvailableException e) {
                e.printStackTrace();
                Log.e("ARCore", "Errore durante la ripresa della sessione, arSceneView", e);
            }
        }
        if (session != null) {
            try {
                session.resume();
            } catch (CameraNotAvailableException e) {
                e.printStackTrace();
                Log.e("ARCore", "Errore durante la ripresa della sessione", e);
            }
        }
    }


    @Override
    protected void onPause() {
        super.onPause();
        if (arSceneView != null) {
            arSceneView.getScene().removeOnUpdateListener(this::onUpdateFrame);
            arSceneView.pause();
        }
        if (session != null) {
            session.pause();
        }
    }

    @Override
    protected void onDestroy() {
        if (session != null) {
            arSceneView.getScene().removeOnUpdateListener(this::onUpdateFrame);
            session.close();
            session = null;
            locationHelper.stop(this);
        }
        super.onDestroy();
    }

    private void onUpdateFrame(FrameTime frameTime) {
        if (userLocation == null) {
            return;
        }
        Frame frame = arSceneView.getArFrame();
        if (frame== null) {
            return;
        }
        if(session.getEarth().getTrackingState() != TrackingState.TRACKING){
            Log.d("ARSession", "Stato di tracciamento: " + session.getEarth().getTrackingState());
            return;
        }
        if (!created) {

            //CREAZIONE NODO ORIGINE
            double originLatitude = session.getEarth().getCameraGeospatialPose().getLatitude();
            double originLongitude = session.getEarth().getCameraGeospatialPose().getLongitude();

            //contiene info su posizione Posizione, espressa in latitudine e longitudine. Viene fornita anche una stima della precisione della posizione.
            //Altitudine e una stima della precisione dell'altitudine.
            double originAltitude = session.getEarth().getCameraGeospatialPose().getAltitude();

            //8:29!!!! mostra la posizione sulla mappa attraverso camerageospatial


            //Pose originPose;

            //contiene info su posizione Posizione, espressa in latitudine e longitudine. Viene fornita anche una stima della precisione della posizione.
            //Altitudine e una stima della precisione dell'altitudine.
            //GeospatialPose cameraGeospatialPose = session.getEarth().getCameraGeospatialPose();

            Anchor originAnchor=session.getEarth().createAnchor(originLatitude,originLongitude,originAltitude,0f,0f,0f,1f);

            AnchorNode originAnchorNode = new AnchorNode(originAnchor);
            arSceneView.getScene().addChild(originAnchorNode);

            /*ViewRenderable.builder()
                    .setView(getApplicationContext(),arSceneView)
                    .setSource(getApplicationContext(),R.raw.texan_cowboy_cow_photo_scan)
                    .build()
                    .thenAccept(renderable -> {
                        Node viewNode = new Node();
                        viewNode.setParent(originAnchorNode);
                        arSceneView.getScene().addChild(viewNode);
                    })
                    .exceptionally(throwable -> {
                        Log.e("ARSession", "Errore durante il caricamento del ViewRenderable", throwable);
                        return null;
                    });*/
            TextView textViewCicle = new TextView(getApplicationContext());
            textViewCicle.setBackgroundColor(Color.YELLOW);
            GeospatialPose camerageo = session.getEarth().getCameraGeospatialPose();
            textViewCicle.setText("funziona?");
            textViewCicle.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            textViewCicle.setTextSize(50);

            ViewRenderable.builder()
                    .setView(getApplicationContext(), textViewCicle)
                    .build()
                    .thenAccept(renderable -> {
                        double latitude = camerageo.getLatitude();

                        double longitude = camerageo.getLongitude();
                        double altitudeCycle = session.getEarth().getCameraGeospatialPose().getAltitude();

                        Pose worldPose = session.getEarth().getPose(latitude, longitude, altitudeCycle, 0f, 0f, 0f, 1f);
                        Anchor anchorCycle = session.createAnchor(worldPose);
                        Node textViewNodeCycle = new Node();
                        float scaleFactor = 3f;
                        textViewNodeCycle.setRenderable(renderable);
                        textViewNodeCycle.setLocalScale(new Vector3(scaleFactor, scaleFactor, scaleFactor));
                        float cameraXCycle = worldPose.tx();
                        float cameraYCycle = worldPose.ty();
                        float cameraZCycle = worldPose.tz();
                        // Aggiornare la posizione della textViewNode sulla posizione corrente della fotocamera
                        textViewNodeCycle.setWorldPosition(new Vector3(cameraXCycle, cameraYCycle, cameraZCycle));

                        float[] deviceRotation = worldPose.getRotationQuaternion();
                        Quaternion quaternion = new Quaternion(deviceRotation[0], deviceRotation[1], deviceRotation[2], deviceRotation[3]);
                        Vector3 direction = Vector3.subtract(textViewNodeCycle.getWorldPosition(), new Vector3(worldPose.tx(), worldPose.ty(), worldPose.tz()));
                        Quaternion lookRotation = Quaternion.lookRotation(direction, Vector3.up());
                        Quaternion finalRotation = Quaternion.multiply(quaternion.inverted(), lookRotation);
                        textViewNodeCycle.setWorldRotation(finalRotation);

                        // Aggiungere il Node alla scena utilizzando l'Anchor definito
                        AnchorNode anchorNodeCycle = new AnchorNode(anchorCycle);
                        anchorNodeCycle.addChild(textViewNodeCycle);
                        originAnchorNode.addChild(anchorNodeCycle);

                    });
            /*for (int i = 0; i < data.size(); i++) {
                //DEFINIZIONE DELLA TEXTVIEW
                TextView textViewCicle = new TextView(getApplicationContext());
                textViewCicle.setBackgroundColor(Color.YELLOW);
                System.out.println("Luogo: " + data.get(i).getLuogo());
                String textString = data.get(i).getLuogo() + "\n" + data.get(i).getDescrizione();
                System.out.println("STRING: " + textString);
                textViewCicle.setText(textString);
                textViewCicle.setLayoutParams(new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                textViewCicle.setTextSize(50);
                int index = i;

                ViewRenderable.builder()
                        .setView(getApplicationContext(), textViewCicle)
                        .build()
                        .thenAccept(renderable -> {
                            double latitude = data.get(index).getLatitudine();
                            System.out.println("LATITUDE " + index + ": " + latitude);
                            double longitude = data.get(index).getLongitudine();
                            System.out.println("LONGITUDE " + index + ": " + longitude);
                            double altitudeCycle = session.getEarth().getCameraGeospatialPose().getAltitude();
                            System.out.println("ALTITUDE TEST " + index + ": " + altitudeCycle);
                            Pose worldPose = session.getEarth().getPose(latitude, longitude, altitudeCycle, 0f, 0f, 0f, 1f);
                            Anchor anchorCycle = session.createAnchor(worldPose);
                            Node textViewNodeCycle = new Node();
                            float scaleFactor = 3f;
                            textViewNodeCycle.setRenderable(renderable);
                            textViewNodeCycle.setLocalScale(new Vector3(scaleFactor, scaleFactor, scaleFactor));
                            float cameraXCycle = worldPose.tx();
                            System.out.println("D" + index + " tx: " + cameraXCycle);
                            float cameraYCycle = worldPose.ty();
                            System.out.println("D" + index + " ty: " + cameraYCycle);
                            float cameraZCycle = worldPose.tz();
                            System.out.println("D" + index + " tz: " + cameraZCycle);
                            // Aggiornare la posizione della textViewNode sulla posizione corrente della fotocamera
                            textViewNodeCycle.setWorldPosition(new Vector3(cameraXCycle, cameraYCycle, cameraZCycle));

                            float[] deviceRotation = worldPose.getRotationQuaternion();
                            Quaternion quaternion = new Quaternion(deviceRotation[0], deviceRotation[1], deviceRotation[2], deviceRotation[3]);
                            Vector3 direction = Vector3.subtract(textViewNodeCycle.getWorldPosition(), new Vector3(worldPose.tx(), worldPose.ty(), worldPose.tz()));
                            Quaternion lookRotation = Quaternion.lookRotation(direction, Vector3.up());
                            Quaternion finalRotation = Quaternion.multiply(quaternion.inverted(), lookRotation);
                            textViewNodeCycle.setWorldRotation(finalRotation);

                            System.out.println("DONE " + index);
                            // Aggiungere il Node alla scena utilizzando l'Anchor definito
                            AnchorNode anchorNodeCycle = new AnchorNode(anchorCycle);
                            anchorNodeCycle.addChild(textViewNodeCycle);
                            originAnchorNode.addChild(anchorNodeCycle);
                            System.out.println("RENDER " + index + " ESEGUITO");

                        });*/



                created = true;
           // }
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        userLocation = location;


        //RENDER CONTINUO

        for (int j = arSceneView.getScene().getChildren().size()-1; j>=1 ; j--) {
            Node childNode = arSceneView.getScene().getChildren().get(j);
            arSceneView.getScene().removeChild(childNode);
            System.out.println("REMOVED "+j);
        }
        created = false;


        LatLng latLng = new LatLng(userLocation.getLatitude(), userLocation.getLongitude());

        if(myMarker == null){
                MarkerOptions options=new MarkerOptions();
                options.position(latLng);
                options.icon(BitmapDescriptorFactory.fromResource(R.drawable.marker30));
                options.anchor(0.5f, 0.5f);
                myMarker=googleMap.addMarker(options);
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 20f));
        } else {
            myMarker.setPosition(new LatLng(userLocation.getLatitude(), userLocation.getLongitude()));
            if(userLocation.hasAltitude()){
                String description="lat:"+userLocation.getLatitude()+", long:"+userLocation.getLongitude()+", alt:"+userLocation.getAltitude() ;
                myMarker.setTitle(description);
            }
            else{
                String description="lat:"+userLocation.getLatitude()+", long:"+userLocation.getLongitude();
                myMarker.setTitle(description);
            }

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 20f));

        }

    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        //funziona
        if (!LocationPermissionHelper.hasFineLocationPermission(this)) {
            LocationPermissionHelper.requestFineLocationPermission(this);
        }
        locationHelper.start(this,this);
        mSensorManager.registerListener(this, mRotationSensor, SensorManager.SENSOR_DELAY_NORMAL);

        this.googleMap = googleMap;

        if (myMarker==null) {

            myMarker = this.googleMap.addMarker(new MarkerOptions()
                    .position(new LatLng(0, 0))
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.marker30)).anchor(0.5f, 0.5f));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(0,0),20f));
        }
            else{
            LatLng lng = new LatLng(userLocation.getLatitude(), userLocation.getLongitude());
                myMarker = this.googleMap.addMarker(new MarkerOptions()
                    .position(lng)
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.marker30)).anchor(0.5f, 0.5f));

        }



        /*for (int i = 0; i < data.size(); i++) {
            MarkerOptions options = new MarkerOptions();
            options.title(data.get(i).getLuogo());
            LatLng latLng = new LatLng(data.get(i).getLatitudine(),data.get(i).getLongitudine());
            options.position(latLng);
            options.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
            googleMap.addMarker(options);
            System.out.println("CREATO" + i);
        }*/

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        //funziona
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            float[] rotationMatrix = new float[9];
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);

            float[] orientation = new float[3];
            SensorManager.getOrientation(rotationMatrix, orientation);

            float bearing = (float) Math.toDegrees(orientation[0]);
            myMarker.setRotation(bearing);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {}

    /*
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_refresh, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()){
            case R.id.menuRefresh:

                for (int j = arSceneView.getScene().getChildren().size()-1; j>=1 ; j--) {
                    Node childNode = arSceneView.getScene().getChildren().get(j);
                    arSceneView.getScene().removeChild(childNode);
                    System.out.println("REMOVED "+j);
                }
                //created = false;
                created = false;
                return true;
        }

        return super.onOptionsItemSelected(item);
    }
     */

}

