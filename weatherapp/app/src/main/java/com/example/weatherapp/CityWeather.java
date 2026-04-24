package com.example.weatherapp;

/**
 * Модель данных одного города с погодой
 */
public class CityWeather {
    public String  cityName;
    public String  temperature;
    public String  description;
    public boolean hasError;
    public int     humidity;
    public String  feelsLike;

    public CityWeather(String cityName, String temperature, String description, boolean hasError) {
        this.cityName    = cityName;
        this.temperature = temperature;
        this.description = description;
        this.hasError    = hasError;
        this.humidity    = 0;
        this.feelsLike   = "—";
    }
}