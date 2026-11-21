package com.nathnetwork.xciptv.encryption;

import android.util.Base64;
import android.util.Log;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class Encrypt {
    public static final String a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final String f12806b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static final String f12807c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static final String f12808d;

    static {
        System.loadLibrary("native-lib");
        a = EncryptionKeyFromJNI();
        f12806b = EncryptionIVFromJNI();
        f12807c = EncryptionKeyPHP();
        f12808d = EncryptionIVPHP();
    }

    public static native String EncryptionIVFromJNI();

    public static native String EncryptionIVPHP();

    public static native String EncryptionKeyFromJNI();

    public static native String EncryptionKeyPHP();

    public static String a(String str) {
        try {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(f12806b.getBytes(StandardCharsets.UTF_8));
            SecretKeySpec secretKeySpec = new SecretKeySpec(a.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(2, secretKeySpec, ivParameterSpec);
            return new String(cipher.doFinal(Base64.decode(str, 0)));
        } catch (Exception unused) {
            Log.d("XCIPTV_TAG", "Decrypt Exception------------------------");
            return null;
        }
    }

    public static String b(String str) {
        byte[] bArr;
        String str2 = f12808d;
        String str3 = f12807c;
        try {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(str2.getBytes(StandardCharsets.UTF_8));
            SecretKeySpec secretKeySpec = new SecretKeySpec(str3.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(2, secretKeySpec, ivParameterSpec);
            if (str != null && str.length() >= 2) {
                int length = str.length() / 2;
                bArr = new byte[length];
                for (int i2 = 0; i2 < length; i2++) {
                    int i3 = i2 * 2;
                    bArr[i2] = (byte) Integer.parseInt(str.substring(i3, i3 + 2), 16);
                }
            } else {
                bArr = null;
            }
            return new String(cipher.doFinal(bArr));
        } catch (Exception unused) {
            Log.d("XCIPTV_TAG", "decryptRemote Exception----------------");
            return null;
        }
    }

    public static String c(String str) {
        try {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(f12806b.getBytes(StandardCharsets.UTF_8));
            SecretKeySpec secretKeySpec = new SecretKeySpec(a.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(1, secretKeySpec, ivParameterSpec);
            return Base64.encodeToString(cipher.doFinal(str.getBytes()), 0);
        } catch (Exception unused) {
            Log.d("XCIPTV_TAG", "Encrypt Exception------------------------");
            return null;
        }
    }
}
