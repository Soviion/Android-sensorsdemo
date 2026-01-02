package com.example.sensorsdemo;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor proximitySensor, accelerometerSensor, lightSensor;

    private TextView tvProximity, tvAccelerometer, tvAngle, tvLight;

    private float[] gravity = new float[3];
    private double mAngle = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvProximity = findViewById(R.id.tvProximity);
        tvAccelerometer = findViewById(R.id.tvAccelerometer);
        tvAngle = findViewById(R.id.tvAngle);
        tvLight = findViewById(R.id.tvLight);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        // Датчик приближения
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (proximitySensor == null) {
            tvProximity.setText("Датчик приближения недоступен");
        }

        // Акселерометр
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accelerometerSensor == null) {
            tvAccelerometer.setText("Акселерометр недоступен");
        }

        // Датчик освещённости
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (lightSensor == null) {
            tvLight.setText("Датчик освещённости недоступен");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI);
        sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            float maxRange = event.sensor.getMaximumRange();
            if (distance < maxRange) {
                tvProximity.setText("Объект близко! (" + distance + " см)");
            } else {
                tvProximity.setText("Объект далеко (" + distance + " см)");
            }
        }

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Фильтр нижних частот для силы тяжести
            final float alpha = 0.8f;
            gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0];
            gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1];
            gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2];

            float x = event.values[0] - gravity[0];
            float y = event.values[1] - gravity[1];
            float z = event.values[2] - gravity[2];

            tvAccelerometer.setText(String.format(
                    "X: %.2f\nY: %.2f\nZ: %.2f",
                    event.values[0], event.values[1], event.values[2]
            ));

            // Угол наклона (как в лекции)
            double ratio = gravity[1] / SensorManager.STANDARD_GRAVITY;
            if (ratio > 1.0) ratio = 1.0;
            if (ratio < -1.0) ratio = -1.0;
            mAngle = Math.toDegrees(Math.acos(ratio));
            if (gravity[2] < 0) mAngle = -mAngle;

            tvAngle.setText(String.format("Угол наклона: %.1f°", mAngle));
        }

        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lux = event.values[0];
            tvLight.setText(String.format("Освещённость: %.0f люкс", lux));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Можно игнорировать или логировать
    }
}