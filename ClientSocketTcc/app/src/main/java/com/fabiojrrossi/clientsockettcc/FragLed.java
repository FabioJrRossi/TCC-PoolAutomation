package com.fabiojrrossi.clientsockettcc;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fabiojrrossi.clientsockettcc.data.remote.WebSocketClient;
import com.fabiojrrossi.clientsockettcc.data.user.UserControlStatus;

public class FragLed extends Fragment {

    private MaterialButton rgbRedBtn;
    private MaterialButton rgbGreenBtn;
    private MaterialButton rgbBlueBtn;
    private MaterialButton rgbTurqueseBtn;
    private MaterialButton rgbOrangeBtn;
    private MaterialButton rgbPurpleBtn;
    private SwitchMaterial swtLoopColor;
    private SwitchMaterial swtStrobe;

    private Integer controlLoopBtn = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragled_layout, container, false);

        rgbRedBtn = view.findViewById(R.id.btnRbgRed);
        rgbGreenBtn = view.findViewById(R.id.btnRbgGreen);
        rgbBlueBtn = view.findViewById(R.id.btnRbgBlue);
        rgbTurqueseBtn = view.findViewById(R.id.btnRbgTurquese);
        rgbOrangeBtn = view.findViewById(R.id.btnRbgOrange);
        rgbPurpleBtn = view.findViewById(R.id.btnRbgPurple);


        swtLoopColor = view.findViewById(R.id.swtLoopColor);
        swtLoopColor.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                blockButtonLed();
                setButtonCheck(1);

                String jsonCommand;
                if (isChecked) {
                    controlLoopBtn = 1;
                    UserControlStatus.setRgbColor(1);
                    jsonCommand = "{\"rgbColor\":1}";
                } else {
                    controlLoopBtn = 0;
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        swtStrobe = view.findViewById(R.id.swtStrobe);
        swtStrobe.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                blockButtonLed();

                String jsonCommand;
                if (isChecked) {
                    UserControlStatus.setRgbStrobe(true);
                    jsonCommand = "{\"rgbStrobe\":true}";
                } else {
                    UserControlStatus.setRgbStrobe(false);
                    jsonCommand = "{\"rgbStrobe\":false}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbRedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(2);

                String jsonCommand;
                if (rgbRedBtn.isChecked()) {
                    UserControlStatus.setRgbColor(2);
                    jsonCommand = "{\"rgbColor\":2}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbGreenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(3);

                String jsonCommand;
                if (rgbGreenBtn.isChecked()) {
                    UserControlStatus.setRgbColor(3);
                    jsonCommand = "{\"rgbColor\":3}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbBlueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(4);

                String jsonCommand;
                if (rgbBlueBtn.isChecked()) {
                    UserControlStatus.setRgbColor(4);
                    jsonCommand = "{\"rgbColor\":4}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbTurqueseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(5);

                String jsonCommand;
                if (rgbTurqueseBtn.isChecked()) {
                    UserControlStatus.setRgbColor(5);
                    jsonCommand = "{\"rgbColor\":5}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbOrangeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(6);

                String jsonCommand;
                if (rgbOrangeBtn.isChecked()) {
                    UserControlStatus.setRgbColor(6);
                    jsonCommand = "{\"rgbColor\":6}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });

        rgbPurpleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blockButtonLed();
                setButtonCheck(7);

                String jsonCommand;
                if (rgbPurpleBtn.isChecked()) {
                    UserControlStatus.setRgbColor(7);
                    jsonCommand = "{\"rgbColor\":7}";
                } else {
                    UserControlStatus.setRgbColor(0);
                    jsonCommand = "{\"rgbColor\":0}";
                }

                if ((WebSocketClient.getConnectionCloud() == 1) && (WebSocketClient.getBtnStatusCloud() == 1)) {
                    WebSocketClient.socketCloudClient.sendCloudMessage(jsonCommand);
                }
                if (WebSocketClient.getBtnStatusLocal() == 1) {
                    WebSocketClient.socketLocalClient.sendLocalMessage(jsonCommand);
                }
                releaseButtonLed();
            }
        });


        return view;
    }

    private void releaseButtonLed() {
        new CountDownTimer(1000, 500) {
            public void onTick(long millisUntilFinished) {

            }

            public void onFinish() {
                if (controlLoopBtn == 0) {
                    rgbRedBtn.setEnabled(true);
                    rgbGreenBtn.setEnabled(true);
                    rgbBlueBtn.setEnabled(true);
                    rgbTurqueseBtn.setEnabled(true);
                    rgbOrangeBtn.setEnabled(true);
                    rgbPurpleBtn.setEnabled(true);
                }
                swtLoopColor.setEnabled(true);
                swtStrobe.setEnabled(true);

            }
        }.start();
    }

    private void blockButtonLed() {
        rgbRedBtn.setEnabled(false);
        rgbGreenBtn.setEnabled(false);
        rgbBlueBtn.setEnabled(false);
        rgbTurqueseBtn.setEnabled(false);
        rgbOrangeBtn.setEnabled(false);
        rgbPurpleBtn.setEnabled(false);
        swtLoopColor.setEnabled(false);
        swtStrobe.setEnabled(false);
    }

    private void setButtonCheck(int btn) {
        if (btn == 1) { // Loop ativado
            rgbRedBtn.setChecked(false); rgbGreenBtn.setChecked(false); rgbBlueBtn.setChecked(false);
            rgbTurqueseBtn.setChecked(false); rgbOrangeBtn.setChecked(false); rgbPurpleBtn.setChecked(false);
        }
        if (btn == 2) { // Red
            rgbGreenBtn.setChecked(false); rgbBlueBtn.setChecked(false); rgbTurqueseBtn.setChecked(false);
            rgbOrangeBtn.setChecked(false); rgbPurpleBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
        if (btn == 3) { // Green
            rgbRedBtn.setChecked(false); rgbBlueBtn.setChecked(false); rgbTurqueseBtn.setChecked(false);
            rgbOrangeBtn.setChecked(false); rgbPurpleBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
        if (btn == 4) { // Blue
            rgbRedBtn.setChecked(false); rgbGreenBtn.setChecked(false); rgbTurqueseBtn.setChecked(false);
            rgbOrangeBtn.setChecked(false); rgbPurpleBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
        if (btn == 5) { // Turquese
            rgbRedBtn.setChecked(false); rgbGreenBtn.setChecked(false); rgbBlueBtn.setChecked(false);
            rgbOrangeBtn.setChecked(false); rgbPurpleBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
        if (btn == 6) { // Orange
            rgbRedBtn.setChecked(false); rgbGreenBtn.setChecked(false); rgbBlueBtn.setChecked(false);
            rgbTurqueseBtn.setChecked(false); rgbPurpleBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
        if (btn == 7) { // Purple
            rgbRedBtn.setChecked(false); rgbGreenBtn.setChecked(false); rgbBlueBtn.setChecked(false);
            rgbTurqueseBtn.setChecked(false); rgbOrangeBtn.setChecked(false); swtLoopColor.setChecked(false);
        }
    }

    public void updateUiLed() {
        swtStrobe.setChecked(UserControlStatus.getRgbStrobe());
        swtLoopColor.setChecked(UserControlStatus.getRgbColor() == 1);

        rgbRedBtn.setChecked(UserControlStatus.getRgbColor() == 2);
        rgbGreenBtn.setChecked(UserControlStatus.getRgbColor() == 3);
        rgbBlueBtn.setChecked(UserControlStatus.getRgbColor() == 5);
        rgbTurqueseBtn.setChecked(UserControlStatus.getRgbColor() == 4);
        rgbOrangeBtn.setChecked(UserControlStatus.getRgbColor() == 6);
        rgbPurpleBtn.setChecked(UserControlStatus.getRgbColor() == 7);
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.i("FragmentLed", "onPause");
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUiLed();
        Log.i("FragmentLed", "onResume");
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        Log.i("FragmentLed", "onAttach");
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.i("FragmentLed", "onViewCreated");
    }

    @Override
    public void onStop() {
        Log.i("FragmentLed", "onStop");
        super.onStop();
    }

    public void onStart() {
        Log.i("FragmentLed", "onStart");
        super.onStart();
    }

}