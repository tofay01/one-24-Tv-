package com.nathnetwork.xciptv.encryption;

import android.util.Base64;
import android.util.Log;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class BackupEncrypt {
    public static final String a;

    static {
        System.loadLibrary("native-lib");
        a = EncryptionIVFromJNI();
    }

    public static native String EncryptionIVFromJNI();

    public static String a(String str, String str2) {
        byte[] bArr = new byte[16];
        Arrays.fill(bArr, (byte) 0);
        try {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(a.getBytes(StandardCharsets.UTF_8));
            byte[] bytes = str2.getBytes(StandardCharsets.UTF_8);
            System.arraycopy(bytes, 0, bArr, 0, bytes.length < 16 ? bytes.length : 16);
            SecretKeySpec secretKeySpec = new SecretKeySpec(bArr, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(2, secretKeySpec, ivParameterSpec);
            return new String(cipher.doFinal(Base64.decode(str, 0)));
        } catch (Exception e2) {
            e2.printStackTrace();
            Log.d("XCIPTV_TAG", "BackupEncrypt - Decrypt Exception------------------------");
            return null;
        }
    }

    public static String b(String str, String str2) {
        byte[] bArr = new byte[16];
        Arrays.fill(bArr, (byte) 0);
        try {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(a.getBytes(StandardCharsets.UTF_8));
            byte[] bytes = str2.getBytes(StandardCharsets.UTF_8);
            System.arraycopy(bytes, 0, bArr, 0, bytes.length < 16 ? bytes.length : 16);
            SecretKeySpec secretKeySpec = new SecretKeySpec(bArr, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(1, secretKeySpec, ivParameterSpec);
            return Base64.encodeToString(cipher.doFinal(str.getBytes()), 0);
        } catch (Exception e2) {
            e2.printStackTrace();
            Log.d("XCIPTV_TAG", "BackupEncrypt - Encrypt Exception------------------------");
            return null;
        }
    }
}
