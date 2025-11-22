package com.fabiojrrossi.clientsockettcc.data.user;

import java.util.Arrays;

public class UserControlStatus {

    private static String clientId = "Android";
    private static Boolean relayFall = false;
    private static Boolean relayFilter = false;
    private static Boolean relayHydro = false;
    private static Boolean relayHot = false;
    private static Integer rgbColor = 0;
    private static Boolean rgbStrobe = false;

    private static Boolean autoHeat = null;

    private static Double sensorOne = 0.0;
    private static Double sensorTwo = 0.0;

    private static final Double[] logTempOne = new Double[10];
    private static final Double[] logTempTwo = new Double[10];

    static {
        Arrays.fill(logTempOne, 0.0);
        Arrays.fill(logTempTwo, 0.0);
    }

    public static void addNewSensorReadings(Double s1, Double s2) {
        for (int i = logTempOne.length - 1; i > 0; i--) {
            logTempOne[i] = logTempOne[i-1];
            logTempTwo[i] = logTempTwo[i-1];
        }
        logTempOne[0] = (s1 != null) ? s1 : 0.0;
        logTempTwo[0] = (s2 != null) ? s2 : 0.0;
    }

    public static Double[] getLogTempOneHistory() {
        return logTempOne;
    }

    public static Double[] getLogTempTwoHistory() {
        return logTempTwo;
    }

    public static Boolean getAutoHeat() {
        return autoHeat != null ? autoHeat : false;
    }

    public static void setAutoHeat(Boolean autoHeat) {
        UserControlStatus.autoHeat = autoHeat;
    }

    public static void setClientId(String clientId) { UserControlStatus.clientId = clientId; }

    public static Boolean getRelayFall() { return relayFall; }
    public static void setRelayFall(Boolean relayFall) { UserControlStatus.relayFall = relayFall; }

    public static Boolean getRelayFilter() { return relayFilter; }
    public static void setRelayFilter(Boolean relayFilter) { UserControlStatus.relayFilter = relayFilter; }

    public static Boolean getRelayHydro() { return relayHydro; }
    public static void setRelayHydro(Boolean relayHydro) { UserControlStatus.relayHydro = relayHydro; }

    public static Boolean getRelayHot() { return relayHot; }
    public static void setRelayHot(Boolean relayHot) { UserControlStatus.relayHot = relayHot; }

    public static Integer getRgbColor() { return rgbColor; }
    public static void setRgbColor(Integer rgbColor) { UserControlStatus.rgbColor = rgbColor; }

    public static Boolean getRgbStrobe() { return rgbStrobe; }
    public static void setRgbStrobe(Boolean rgbStrobe) { UserControlStatus.rgbStrobe = rgbStrobe; }

    public static Double getSensorOne() { return sensorOne; }
    public static void setSensorOne(Double sensorOne) { UserControlStatus.sensorOne = sensorOne; }

    public static Double getSensorTwo() { return sensorTwo; }
    public static void setSensorTwo(Double sensorTwo) { UserControlStatus.sensorTwo = sensorTwo; }
}