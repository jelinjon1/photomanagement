/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement.faces.util;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 *
 * @author jelinjon
 */
public class MapPinDTO {
    @JsonbProperty("lat")
    double latitude;

    @JsonbProperty("lng")
    double longitude;

    @JsonbProperty("photo")
    String photoUrl;

    public MapPinDTO() {
    }

    public MapPinDTO(double latitude, double longitude, String photoUrl) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoUrl = photoUrl;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

}
