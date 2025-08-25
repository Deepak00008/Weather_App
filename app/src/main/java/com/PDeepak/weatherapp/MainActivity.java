package com.PDeepak.weatherapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    String API = "8118ed6ee68db2debfaaa5a44c832918";
    String CITY = "bangalore,in";

    TextView addressTxt, updated_atTxt, statusTxt, tempTxt, temp_minTxt, temp_maxTxt,
            sunriseTxt, sunsetTxt, windTxt, pressureTxt, humidityTxt;
    TextView latitudeTextView, longitudeTextView;
    ImageView weatherIcon;
    EditText cityInput;
    Button searchButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        weatherIcon = findViewById(R.id.weather_icon);
        addressTxt = findViewById(R.id.address);
        updated_atTxt = findViewById(R.id.updated_at);
        statusTxt = findViewById(R.id.status);
        tempTxt = findViewById(R.id.temp);
        temp_minTxt = findViewById(R.id.temp_min);
        temp_maxTxt = findViewById(R.id.temp_max);
        latitudeTextView = findViewById(R.id.latitude);
        longitudeTextView = findViewById(R.id.longitude);
        sunriseTxt = findViewById(R.id.sunrise);
        sunsetTxt = findViewById(R.id.sunset);
        windTxt = findViewById(R.id.wind);
        pressureTxt = findViewById(R.id.pressure);
        humidityTxt = findViewById(R.id.humidity);
        cityInput = findViewById(R.id.city_input);
        searchButton = findViewById(R.id.search_button);

        // Load default city weather
        new WeatherTask().execute(CITY);

        // Set listener for search button
        searchButton.setOnClickListener(v -> {
            String input = cityInput.getText().toString().trim();
            if (!input.isEmpty()) {
                CITY = input;
                new WeatherTask().execute(CITY);
            }
        });
    }

    // AsyncTask to fetch weather data
    class WeatherTask extends AsyncTask<String, Void, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            findViewById(R.id.loader).setVisibility(View.VISIBLE);
            findViewById(R.id.mainContainer).setVisibility(View.GONE);
            findViewById(R.id.errorText).setVisibility(View.GONE);
        }

        protected String doInBackground(String... args) {
            String cityQuery = args[0];
            return HttpRequest.excuteGet("https://api.openweathermap.org/data/2.5/weather?q=" + cityQuery + "&units=metric&appid=" + API);
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject jsonObj = new JSONObject(result);
                JSONObject main = jsonObj.getJSONObject("main");
                JSONObject sys = jsonObj.getJSONObject("sys");
                JSONObject wind = jsonObj.getJSONObject("wind");
                JSONObject weather = jsonObj.getJSONArray("weather").getJSONObject(0);

                // 🌍 Get coordinates
                JSONObject coord = jsonObj.getJSONObject("coord");
                double latitude = coord.getDouble("lat");
                double longitude = coord.getDouble("lon");

                Long updatedAt = jsonObj.getLong("dt");
                String updatedAtText = "Updated at: " + new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.ENGLISH).format(new Date(updatedAt * 1000));
                String temp = main.getString("temp") + "°C";
                String tempMin = "Min Temp: " + main.getString("temp_min") + "°C";
                String tempMax = "Max Temp: " + main.getString("temp_max") + "°C";
                String pressure = main.getString("pressure");
                String humidity = main.getString("humidity");
                Long sunrise = sys.getLong("sunrise");
                Long sunset = sys.getLong("sunset");
                String windSpeed = wind.getString("speed");
                String weatherDescription = weather.getString("description");
                String iconCode = weather.getString("icon");
                String address = jsonObj.getString("name") + ", " + sys.getString("country");

                addressTxt.setText(address);
                updated_atTxt.setText(updatedAtText);
                statusTxt.setText(weatherDescription.toUpperCase());
                tempTxt.setText(temp);
                temp_minTxt.setText(tempMin);
                temp_maxTxt.setText(tempMax);
                sunriseTxt.setText(new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new Date(sunrise * 1000)));
                sunsetTxt.setText(new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new Date(sunset * 1000)));
                windTxt.setText(windSpeed);
                pressureTxt.setText(pressure);
                humidityTxt.setText(humidity);

                // 🌍 Set latitude and longitude
                latitudeTextView.setText("Latitude: " + latitude);
                longitudeTextView.setText("Longitude: " + longitude);

                int iconResId = getIconResource(iconCode);
                if (iconResId != 0) {
                    weatherIcon.setImageResource(iconResId);
                } else {
                    weatherIcon.setImageResource(R.drawable.icon_default);
                }

                findViewById(R.id.loader).setVisibility(View.GONE);
                findViewById(R.id.mainContainer).setVisibility(View.VISIBLE);

            } catch (JSONException e) {
                findViewById(R.id.loader).setVisibility(View.GONE);
                findViewById(R.id.errorText).setVisibility(View.VISIBLE);
            }
        }
    }

    // Method to map icon codes to drawable resource IDs
    private int getIconResource(String code) {
        switch (code) {
            case "01d": return R.drawable.icon_01d2x;
            case "01n": return R.drawable.icon_01n2x;
            case "02d": return R.drawable.icon_02d2x;
            case "02n": return R.drawable.icon_02n2x;
            case "03d": return R.drawable.icon_03d2x;
            case "03n": return R.drawable.icon_03n2x;
            case "04d": return R.drawable.icon_04d2x;
            case "04n": return R.drawable.icon_04n2x;
            case "09d": return R.drawable.icon_09d2x;
            case "09n": return R.drawable.icon_09n2x;
            case "10d": return R.drawable.icon_10d2x;
            case "10n": return R.drawable.icon_10n2x;
            case "11d": return R.drawable.icon_11d2x;
            case "11n": return R.drawable.icon_11n2x;
            case "13d": return R.drawable.icon_13d2x;
            case "13n": return R.drawable.icon_13n2x;
            default: return R.drawable.icon_default;
        }
    }
}
