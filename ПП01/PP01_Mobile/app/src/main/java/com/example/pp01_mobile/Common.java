package com.example.pp01_mobile;

import android.content.Context;
import android.content.DialogInterface;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.color.utilities.CorePalette;

public class Common
{
    public static void AlertDialog(String title, String message, Context context)
    {
        AlertDialog.Builder Builder = new AlertDialog.Builder(context);
        Builder.setTitle(title).setMessage(message).setCancelable(false).setNegativeButton("Ok", new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialogInterface, int which)
            {
                dialogInterface.cancel();
            }
        });
        AlertDialog Alert = Builder.create();
        Alert.show();
    }
}
