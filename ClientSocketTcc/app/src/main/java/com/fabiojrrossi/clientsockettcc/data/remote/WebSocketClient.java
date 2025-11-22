package com.fabiojrrossi.clientsockettcc.data.remote;

import com.google.gson.Gson;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fabiojrrossi.clientsockettcc.data.user.UserControlStatus;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class WebSocketClient {
    private static final Gson gson = new Gson();
    private final OkHttpClient client = new OkHttpClient();

    /*  #CLOUD  */
    public static WebSocketClient socketCloudClient = new WebSocketClient();
    private WebSocket webSocketCloud;
    private static final String ipSocketNodejs =  "wss://websocket-server-tcc.onrender.com";
    private static Integer btnStatusCloud = 0;
    private static Integer connectionCloud = 0;

    /*  #LOCAL  */
    public static WebSocketClient socketLocalClient = new WebSocketClient();
    private WebSocket webSocketLocal;
    private static String ipSocketLocal = "ws://192.168.0.199:80/";
    private static Integer btnStatusLocal = 0;
    private static Integer connectionLocal = 0;


    private static String fragUsed;
    private static String msg;
    private static String msgUser = "Not Connected!";
    private static final int NORMAL_CLOSURE_STATUS = 1000;
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    public static final class EchoWebSocketListener extends WebSocketListener {

        @Override
        public void onOpen(@NonNull WebSocket webSocket, @NonNull Response response) {
            super.onOpen(webSocket, response);
            Log.d("WebSocketDebug", "Connection Open!");
            if (btnStatusCloud == 1) {
                connectionCloud = 1;
                msgUser = "Internet Connection";
            }
            if (btnStatusLocal == 1) {
                connectionLocal = 1;
                msgUser = "Local Connection";
            }
        }

        @Override
        public void onMessage(@NonNull WebSocket webSocket, @NonNull String text) {
            super.onMessage(webSocket, text);

            try {
                ConvertJson objClient = gson.fromJson(text, ConvertJson.class);

                if (connectionCloud == 1 || connectionLocal == 1) {
                    UserControlStatus.setClientId(objClient.getClientId());
                    UserControlStatus.setRelayFall(objClient.getRelayFall());
                    UserControlStatus.setRelayFilter(objClient.getRelayFilter());
                    UserControlStatus.setRelayHydro(objClient.getRelayHydro());
                    UserControlStatus.setRelayHot(objClient.getRelayHot());
                    UserControlStatus.setRgbColor(objClient.getRgbColor());
                    UserControlStatus.setRgbStrobe(objClient.getRgbStrobe());
                    UserControlStatus.setSensorOne(objClient.getSensorOne());
                    UserControlStatus.setSensorTwo(objClient.getSensorTwo());
                    if(objClient.getAutoHeat() != null) {
                        UserControlStatus.setAutoHeat(objClient.getAutoHeat());
                    }
                }

                UserControlStatus.addNewSensorReadings(
                        UserControlStatus.getSensorOne(),
                        UserControlStatus.getSensorTwo()
                );

            } catch (Exception e) {
                Log.e("WebSocketDebug", "onMessage: ERRO AO PROCESSAR O JSON!", e);
            }
        }

        @Override
        public void onClosing(@NonNull WebSocket webSocket, int code, @NonNull String reason) {
            super.onClosing(webSocket, code, reason);
            if (btnStatusCloud == 1) {
                connectionCloud = 0;
                msgUser = "Internet, Closing.";
            }
            if (btnStatusLocal == 1) {
                connectionLocal = 0;
                msgUser = "Local, Closing.";
            }
        }

        @Override
        public void onClosed(@NonNull WebSocket webSocket, int code, @NonNull String reason) {
            super.onClosed(webSocket, code, reason);
            Log.w("WebSocketDebug", "Connection Closed. Code: " + code);

            mainHandler.post(() -> {
                if (btnStatusCloud == 1) {
                    connectionCloud = 0;
                    msgUser = "Internet, Closed.";
                }
                if (btnStatusLocal == 1) {
                    connectionLocal = 0;
                    msgUser = "Local, Closed.";
                }

                if (btnStatusCloud == 1) {
                    mainHandler.postDelayed(socketCloudClient::connectionNodeServer, 5000);
                    msgUser = "Internet, Reconnecting...";
                }
            });
        }

        @Override
        public void onFailure(@NonNull WebSocket webSocket, @NonNull Throwable t, @Nullable Response response) {
            super.onFailure(webSocket, t, response);
            Log.e("WebSocketDebug", "onFailure: Falha fatal na conexão.", t);

            mainHandler.post(() -> {
                if (btnStatusCloud == 1) {
                    connectionCloud = 0;
                    msgUser = "Error while connecting.";

                    mainHandler.postDelayed(socketCloudClient::connectionNodeServer, 5000);
                }
                if (btnStatusLocal == 1) {
                    connectionLocal = 0;
                    msgUser = "Error while connecting.";
                }
            });
        }
    }

    public void connectionNodeServer() {
        Request request = new Request.Builder().url(ipSocketNodejs).build();
        EchoWebSocketListener listener = new EchoWebSocketListener();
        webSocketCloud = client.newWebSocket(request, listener);
    }

    public void connectionLocalServer() {
        if (connectionLocal == 1 && webSocketLocal != null) {
            Log.d("WebSocketDebug", "Conexão local já existe. Não fazendo nada.");
            return;
        }
        Request requestLocal = new Request.Builder().url(ipSocketLocal).build();
        EchoWebSocketListener listenerLocal = new EchoWebSocketListener();
        webSocketLocal = client.newWebSocket(requestLocal, listenerLocal);
    }

    public void closeCloudConnection() {
        webSocketCloud.close(NORMAL_CLOSURE_STATUS, null);
        connectionCloud = 0;
        msgUser = "Internet cloud close";
    }

    public void closeLocalConnection() {
        if (webSocketLocal != null) {
            webSocketLocal.close(NORMAL_CLOSURE_STATUS, "User disconnected");
            webSocketLocal = null;
            connectionLocal = 0;
            msgUser = "Disconnected local network";
        }
    }

    public void sendCloudMessage(String msg) {
        webSocketCloud.send(msg);
        msgUser = "Data cloud send.";
    }

    public void sendLocalMessage(String jsonMessage) {
        if (webSocketLocal != null && webSocketLocal.send(jsonMessage)) {
            msgUser = "Data local send.";
            Log.i("localMsg", jsonMessage);
        } else {
            Log.w("localMsg", "Falha ao enviar mensagem local. Socket nulo ou envio falhou.");
        }
    }

    public static String receiveMessage() {
        return msg;
    }

    public static String userMessage() {
        return msgUser;
    }

    public static String getIpSocketLocal() {
        return ipSocketLocal;
    }

    public static void setIpSocketLocal(String ipSocketLocal) {
        WebSocketClient.ipSocketLocal = ipSocketLocal;
    }

    public static Integer getConnectionCloud() {
        return connectionCloud;
    }

    public static void setConnectionCloud(Integer connectionCloud) {
        WebSocketClient.connectionCloud = connectionCloud;
    }

    public static Integer getBtnStatusCloud() {
        return btnStatusCloud;
    }

    public static void setBtnStatusCloud(Integer btnStatusCloud) {
        WebSocketClient.btnStatusCloud = btnStatusCloud;
    }

    public static Integer getBtnStatusLocal() {
        return btnStatusLocal;
    }

    public static void setBtnStatusLocal(Integer btnStatusLocal) {
        WebSocketClient.btnStatusLocal = btnStatusLocal;
    }

    public static Integer getConnectionLocal() {
        return connectionLocal;
    }

    public static void setConnectionLocal(Integer connectionLocal) {
        WebSocketClient.connectionLocal = connectionLocal;
    }

    public static String getMsgUser() {
        return msgUser;
    }

    public static void setMsgUser(String msgUser) {
        WebSocketClient.msgUser = msgUser;
    }

    public static String getFragUsed() {
        return fragUsed;
    }

    public static void setFragUsed(String fragUsed) {
        WebSocketClient.fragUsed = fragUsed;
    }

}
