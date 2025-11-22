package com.fabiojrrossi.clientsockettcc.data.remote;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ConvertJson {

    @SerializedName("clientId")
    @Expose
    private String clientId;
    @SerializedName("ledConnection")
    @Expose
    private Integer ledConnection;
    @SerializedName("relayFall")
    @Expose
    private Boolean relayFall;
    @SerializedName("relayFilter")
    @Expose
    private Boolean relayFilter;
    @SerializedName("relayHydro")
    @Expose
    private Boolean relayHydro;
    @SerializedName("relayHot")
    @Expose
    private Boolean relayHot;
    @SerializedName("rgbColor")
    @Expose
    private Integer rgbColor;
    @SerializedName("rgbStrobe")
    @Expose
    private Boolean rgbStrobe;
    @SerializedName("sensorOne")
    @Expose
    private Double sensorOne;
    @SerializedName("sensorTwo")
    @Expose
    private Double sensorTwo;
    @SerializedName("autoHeat")
    @Expose
    private Boolean autoHeat;

    public Boolean getAutoHeat() { return autoHeat; }

    public void setAutoHeat(Boolean autoHeat) { this.autoHeat = autoHeat; }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Integer getLedConnection() {
        return ledConnection;
    }

    public void setLedConnection(Integer ledConnection) {
        this.ledConnection = ledConnection;
    }

    public Boolean getRelayFall() {
        return relayFall;
    }

    public void setRelayFall(Boolean relayFall) {
        this.relayFall = relayFall;
    }

    public Boolean getRelayFilter() {
        return relayFilter;
    }

    public void setRelayFilter(Boolean relayFilter) {
        this.relayFilter = relayFilter;
    }

    public Boolean getRelayHydro() {
        return relayHydro;
    }

    public void setRelayHydro(Boolean relayHydro) {
        this.relayHydro = relayHydro;
    }

    public Boolean getRelayHot() {
        return relayHot;
    }

    public void setRelayHot(Boolean relayHot) {
        this.relayHot = relayHot;
    }

    public Integer getRgbColor() {
        return rgbColor;
    }

    public void setRgbColor(Integer rgbColor) {
        this.rgbColor = rgbColor;
    }

    public Boolean getRgbStrobe() {
        return rgbStrobe;
    }

    public void setRgbStrobe(Boolean rgbStrobe) {
        this.rgbStrobe = rgbStrobe;
    }

    public Double getSensorOne() {
        return sensorOne;
    }

    public void setSensorOne(Double sensorOne) {
        this.sensorOne = sensorOne;
    }

    public Double getSensorTwo() {
        return sensorTwo;
    }

    public void setSensorTwo(Double sensorTwo) {
        this.sensorTwo = sensorTwo;
    }
}
