package com.nathnetwork.xciptv.util;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Base64;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.TextView;
import c.e.b.c.i.a.e0;
import c.f.a.g5.c;
import c.f.a.g5.e;
import c.f.a.g5.f;
import c.f.a.g5.g;
import c.f.a.g5.h;
import c.f.a.j5.i;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.nathnetwork.xciptv.services.RecordingServices;
import com.one2bestxui.hdiptv.R;
import de.blinkt.openvpn.core.TrafficHistory;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Random;
import java.util.TimeZone;
import javax.crypto.KeyGenerator;
import okhttp3.HttpUrl;
import okhttp3.internal.ws.RealWebSocket;

/* JADX INFO: loaded from: classes.dex */
public class Methods {

    public static class a extends TypeToken<ArrayList<HashMap<String, String>>> {
    }

    public static class b implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12964b;

        public b(AlertDialog alertDialog) {
            this.f12964b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.f12964b.dismiss();
        }
    }

    static {
        System.loadLibrary("native-lib");
        SignatureJNI();
    }

    public static String A(String str) {
        return String.valueOf(DateFormat.format("yyyy/MM/dd hh:mm:ss aa", Long.parseLong(str) * 1000));
    }

    public static String B(String str, String str2, String str3) {
        return g(str + "-" + str2 + "-" + str3);
    }

    public static String C(String str, String str2, String str3) {
        Date date;
        try {
            date = new SimpleDateFormat(str).parse(str3);
        } catch (ParseException e2) {
            e2.printStackTrace();
            date = null;
        }
        return new SimpleDateFormat(str2).format(date);
    }

    public static String D(String str) {
        return new String(Base64.decode(str.getBytes(StandardCharsets.UTF_8), 0));
    }

    public static void E() {
        try {
            G(new File(c.a.a.a.a.o(c.a.a.a.a.u("/data/data/"), Config.f12959f, "/files")));
        } catch (IOException unused) {
        }
    }

    public static void F() {
        try {
            File file = new File("/data/data/" + Config.f12959f + "/epg.xml");
            if (file.exists()) {
                Log.d("XCIPTV_TAG", "Methods - epg.xml Exist and deleted.");
                file.delete();
            }
        } catch (Exception e2) {
            StringBuilder sbU = c.a.a.a.a.u("Methods - Exception while deleting file ");
            sbU.append(e2.getMessage());
            Log.e("XCIPTV_TAG", sbU.toString());
        }
    }

    public static void G(File file) throws FileNotFoundException {
        if (file.isDirectory()) {
            for (File file2 : file.listFiles()) {
                G(file2);
            }
        }
        if (file.delete()) {
            return;
        }
        throw new FileNotFoundException("Unable to delete: " + file);
    }

    public static void H(String str) {
        try {
            File file = new File(str);
            if (file.exists()) {
                Log.d("XCIPTV_TAG", "Methods - " + str + " file Exist and deleted.");
                file.delete();
            }
        } catch (Exception e2) {
            StringBuilder sbU = c.a.a.a.a.u("Methods - Exception while deleting file ");
            sbU.append(e2.getMessage());
            Log.e("XCIPTV_TAG", sbU.toString());
        }
    }

    public static boolean I(String str) {
        ArrayList arrayList = new ArrayList();
        try {
            Iterator it = Collections.list(NetworkInterface.getNetworkInterfaces()).iterator();
            while (it.hasNext()) {
                arrayList.add(((NetworkInterface) it.next()).getName());
            }
        } catch (SocketException unused) {
            arrayList = null;
        }
        return arrayList.contains(str);
    }

    public static String J(int i2) {
        int i3 = i2 % 3600;
        int i4 = i3 % 60;
        int iFloor = (int) Math.floor(i3 / 60);
        return (HttpUrl.FRAGMENT_ENCODE_SET + ((int) Math.floor(i2 / 3600))) + "h " + (HttpUrl.FRAGMENT_ENCODE_SET + iFloor) + "m";
    }

    public static String K() throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        return String.valueOf(keyGenerator.generateKey().getEncoded());
    }

    public static String L() {
        return c.a.a.a.a.p(new SimpleDateFormat("yyyyMMddHHmmss"));
    }

    public static String M() {
        return (Config.M.equals("24") ? new SimpleDateFormat("EEEE, MMM dd, HH:mm:ss") : new SimpleDateFormat("EEEE, MMM dd, hh:mm:ss a")).format(new Date());
    }

    public static String N() {
        return c.a.a.a.a.k(c.a.a.a.a.p(new SimpleDateFormat("yyyyMMddHH")), "0000");
    }

    public static String O(SimpleDateFormat simpleDateFormat) {
        return c.a.a.a.a.p(simpleDateFormat);
    }

    public static String P() {
        return new SimpleDateFormat("MMM dd, yyyy HH:mm").format(new Date());
    }

    public static String Q(String str, String str2) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm");
        Date date2 = null;
        try {
            date = simpleDateFormat.parse(str);
            try {
                date2 = simpleDateFormat.parse(str2);
            } catch (ParseException unused) {
            }
        } catch (ParseException unused2) {
            date = null;
        }
        if (date.after(date2)) {
            return "larger";
        }
        if (date.before(date2)) {
            return "smaller";
        }
        return date == date2 ? "equal" : "d1d2";
    }

    public static String R(String str) {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.getName().equalsIgnoreCase(str)) {
                    byte[] hardwareAddress = networkInterface.getHardwareAddress();
                    if (hardwareAddress == null) {
                        return HttpUrl.FRAGMENT_ENCODE_SET;
                    }
                    StringBuilder sb = new StringBuilder();
                    for (byte b2 : hardwareAddress) {
                        sb.append(String.format("%02X:", Byte.valueOf(b2)));
                    }
                    if (sb.length() > 0) {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                    return sb.toString();
                }
            }
        } catch (Exception unused) {
        }
        return HttpUrl.FRAGMENT_ENCODE_SET;
    }

    public static String S(Context context) {
        String hostAddress;
        String hostAddress2;
        try {
            Iterator it = Collections.list(NetworkInterface.getNetworkInterfaces()).iterator();
            loop0: while (true) {
                if (!it.hasNext()) {
                    hostAddress = HttpUrl.FRAGMENT_ENCODE_SET;
                    break;
                }
                for (InetAddress inetAddress : Collections.list(((NetworkInterface) it.next()).getInetAddresses())) {
                    if (!inetAddress.isLoopbackAddress()) {
                        hostAddress = inetAddress.getHostAddress();
                        if (hostAddress.indexOf(58) < 1) {
                            break loop0;
                        }
                    }
                }
            }
        } catch (Exception unused) {
        }
        if (hostAddress.equals(HttpUrl.FRAGMENT_ENCODE_SET) || hostAddress.equals("192.168.49.1")) {
            try {
                hostAddress2 = InetAddress.getByAddress(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(((WifiManager) context.getSystemService("wifi")).getConnectionInfo().getIpAddress()).array()).getHostAddress();
            } catch (UnknownHostException unused2) {
                hostAddress2 = null;
            }
            hostAddress = hostAddress2;
        }
        Log.d("XCIPTV_TAG", "Methods ipaddress - " + hostAddress);
        String[] strArrSplit = hostAddress.split("\\.");
        if (strArrSplit.length <= 3) {
            return HttpUrl.FRAGMENT_ENCODE_SET;
        }
        String strK = strArrSplit[3];
        if (strK.length() == 1) {
            strK = c.a.a.a.a.k("XCP", strK);
        } else if (strK.length() == 2) {
            strK = c.a.a.a.a.k("XC", strK);
        } else if (strK.length() == 3) {
            strK = c.a.a.a.a.k("X", strK);
        }
        String strReplaceAll = strK.replaceAll("[XCP]", HttpUrl.FRAGMENT_ENCODE_SET);
        String upperCase = strK.toUpperCase();
        Log.d("XCIPTV_TAG", "Methods lastOtect - " + strK);
        Log.d("XCIPTV_TAG", "Methods actual_lastOtect - " + strReplaceAll);
        return upperCase;
    }

    public static native String SignatureJNI();

    public static ArrayList<HashMap<String, String>> T(String str, Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
        Gson gson = new Gson();
        String string = sharedPreferences.getString(str, null);
        return string.isEmpty() ? new ArrayList<>() : (ArrayList) gson.fromJson(string, new a().getType());
    }

    public static String U(String str, int i2, int i3) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(11, i2);
        calendar.add(12, i3);
        return simpleDateFormat.format(calendar.getTime());
    }

    public static String V() {
        return String.valueOf(Calendar.getInstance().get(1));
    }

    public static boolean W(Context context) {
        return Build.VERSION.SDK_INT < 23 || context == null || b.h.f.a.a(context, "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public static boolean X() {
        return new File(c.a.a.a.a.o(c.a.a.a.a.u("/data/data/"), Config.f12959f, "/epg.xml")).exists();
    }

    public static boolean Y() {
        return "mounted".equals(Environment.getExternalStorageState());
    }

    public static boolean Z() {
        return Build.MODEL.contains("AFT");
    }

    public static void a(String str) {
        File file = new File(c.a.a.a.a.o(c.a.a.a.a.u("/data/data/"), Config.f12959f, "/xciptv.log"));
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e2) {
                StringBuilder sbU = c.a.a.a.a.u("Methods - Methods Logfile not found -- ");
                sbU.append(e2.toString());
                Log.d("XCIPTV_TAG", sbU.toString());
            }
        } else if (file.length() / PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID > PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH) {
            file.delete();
            try {
                file.createNewFile();
            } catch (IOException e3) {
                StringBuilder sbU2 = c.a.a.a.a.u("Methods - Methods Logfile not found -- ");
                sbU2.append(e3.toString());
                Log.d("XCIPTV_TAG", sbU2.toString());
            }
        }
        try {
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file, true));
            bufferedWriter.append((CharSequence) str);
            bufferedWriter.newLine();
            bufferedWriter.close();
        } catch (IOException e4) {
            StringBuilder sbU3 = c.a.a.a.a.u("Methods - Methods Logfile Unable to append -- ");
            sbU3.append(e4.toString());
            Log.d("XCIPTV_TAG", sbU3.toString());
        }
    }

    public static boolean a0(Context context) {
        f fVar = new f(context);
        Config.Q.clear();
        Config.Q = fVar.l(Config.z);
        for (int i2 = 0; i2 < Config.Q.size(); i2++) {
            if (Config.Q.get(i2).k.toLowerCase().equals("new")) {
                if (z(L()).equals(Config.Q.get(i2).f11731i)) {
                    Config.u0 = true;
                    return true;
                }
                if (Q(P(), Config.Q.get(i2).f11731i).equals("smaller")) {
                    Config.u0 = true;
                    return true;
                }
            }
        }
        Config.u0 = false;
        return false;
    }

    public static String b(int i2) {
        return String.format("%02d:%02d:%02d", Integer.valueOf(i2 / 3600), Integer.valueOf((i2 % 3600) / 60), Integer.valueOf(i2 % 60));
    }

    public static boolean b0(Context context) {
        Log.d("XCIPTV_TAG", "Methods - Network Check Running-----------");
        if ((Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) || Build.FINGERPRINT.startsWith("generic") || Build.FINGERPRINT.startsWith("unknown") || Build.HARDWARE.contains("goldfish") || Build.HARDWARE.contains("ranchu") || Build.MODEL.contains("google_sdk") || Build.MODEL.contains("Emulator") || Build.MODEL.contains("Android SDK built for x86") || Build.MANUFACTURER.contains("Genymotion") || Build.PRODUCT.contains("sdk_google") || Build.PRODUCT.contains("google_sdk") || Build.PRODUCT.contains("sdk") || Build.PRODUCT.contains("sdk_x86") || Build.PRODUCT.contains("vbox86p") || Build.PRODUCT.contains("emulator") || Build.PRODUCT.contains("simulator")) {
            Log.d("XCIPTV_TAG", "Methods - Running On Emulator-----------");
            return true;
        }
        for (NetworkInfo networkInfo : ((ConnectivityManager) context.getSystemService("connectivity")).getAllNetworkInfo()) {
            if (networkInfo.isConnected()) {
                Log.d("XCIPTV_TAG", "Methods - Internet Connected-----------");
                return true;
            }
        }
        return false;
    }

    public static String c(String str, String str2) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        Date date2 = null;
        try {
            date = simpleDateFormat.parse(str);
            try {
                date2 = simpleDateFormat.parse(str2);
            } catch (ParseException unused) {
            }
        } catch (ParseException unused2) {
            date = null;
        }
        if (date.after(date2)) {
            return "larger";
        }
        return date.before(date2) ? "smaller" : "d1d2";
    }

    public static boolean c0(Context context, Class<?> cls) {
        for (ActivityManager.RunningServiceInfo runningServiceInfo : ((ActivityManager) context.getSystemService("activity")).getRunningServices(Integer.MAX_VALUE)) {
            Log.d("XCIPTV_TAG", String.format("Service:%s", runningServiceInfo.service.getClassName()));
            if (runningServiceInfo.service.getClassName().equals(cls.getName())) {
                return true;
            }
        }
        return false;
    }

    public static String d(String str, String str2, SimpleDateFormat simpleDateFormat) {
        Date date;
        Date date2 = null;
        try {
            date = simpleDateFormat.parse(str);
            try {
                date2 = simpleDateFormat.parse(str2);
            } catch (ParseException unused) {
            }
        } catch (ParseException unused2) {
            date = null;
        }
        if (date.after(date2)) {
            return "larger";
        }
        return date.before(date2) ? "smaller" : "d1d2";
    }

    public static boolean d0(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        boolean zMatches = Patterns.WEB_URL.matcher(str).matches();
        if (zMatches) {
            return zMatches;
        }
        String strK = c.a.a.a.a.k(str, HttpUrl.FRAGMENT_ENCODE_SET);
        if (!URLUtil.isNetworkUrl(strK)) {
            return zMatches;
        }
        try {
            new URL(strK);
            return true;
        } catch (Exception unused) {
            return zMatches;
        }
    }

    public static String e(int i2) {
        char[] charArray = "ABCDEF2GHJKL345MNPQR678STUVWXYZ9".toCharArray();
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i3 = 0; i3 < i2; i3++) {
            sb.append(charArray[random.nextInt(charArray.length)]);
        }
        return sb.toString();
    }

    public static void e0(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
        c.f.a.g5.b bVar = new c.f.a.g5.b(context);
        h hVar = new h(context);
        new e(context);
        c cVar = new c(context);
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.remove("streamUrl").commit();
        editorEdit.remove("streamFormat").commit();
        editorEdit.remove("timezone").commit();
        editorEdit.remove("message").commit();
        editorEdit.remove("is_trial").commit();
        editorEdit.remove("max_connections").commit();
        editorEdit.remove("exp_date").commit();
        editorEdit.remove("status_acc").commit();
        editorEdit.remove("appname").commit();
        editorEdit.remove("appkey").commit();
        editorEdit.remove("customerid").commit();
        editorEdit.remove("expire").commit();
        editorEdit.remove("status_app").commit();
        editorEdit.remove("support_email").commit();
        editorEdit.remove("support_phone").commit();
        editorEdit.remove("portal").commit();
        editorEdit.remove("portal2").commit();
        editorEdit.remove("portal3").commit();
        editorEdit.remove("timeShiftHR").commit();
        editorEdit.remove("timeShiftMin").commit();
        if (sharedPreferences.contains("tvvodseries_dl_time")) {
            editorEdit.remove("tvvodseries_dl_time").commit();
        }
        if (sharedPreferences.contains("epg_dl_time")) {
            editorEdit.remove("epg_dl_time").commit();
        }
        if (sharedPreferences.contains("epg_manual_download")) {
            editorEdit.remove("epg_manual_download").commit();
        }
        if (sharedPreferences.contains("epg_dl_to_db_time")) {
            editorEdit.remove("epg_dl_to_db_time").commit();
        }
        if (sharedPreferences.contains("cat_filter_dl_time")) {
            editorEdit.remove("cat_filter_dl_time").commit();
        }
        if (sharedPreferences.contains("tv_arraylist_search")) {
            editorEdit.remove("tv_arraylist_search").commit();
        }
        if (sharedPreferences.contains("tv_arraylist_search")) {
            editorEdit.remove("tv_arraylist_search").commit();
        }
        if (sharedPreferences.contains("tv_arraylist_search")) {
            editorEdit.remove("tv_arraylist_search").commit();
        }
        if (sharedPreferences.contains("last_msg_display")) {
            editorEdit.remove("last_msg_display").commit();
        }
        editorEdit.apply();
        bVar.I();
        SQLiteDatabase writableDatabase = hVar.getWritableDatabase();
        writableDatabase.delete("tv_category", null, null);
        writableDatabase.delete("vod_category", null, null);
        writableDatabase.delete("series_category", null, null);
        writableDatabase.delete("liststreams", null, null);
        writableDatabase.delete("vods", null, null);
        writableDatabase.delete("series", null, null);
        writableDatabase.delete("epg_channel", null, null);
        writableDatabase.delete("epg_programme", null, null);
        writableDatabase.close();
        Log.d("XCIPTV_TAG", "----- Clear All DB streams");
        SQLiteDatabase writableDatabase2 = cVar.getWritableDatabase();
        writableDatabase2.delete("category_filter", null, null);
        writableDatabase2.close();
        F();
    }

    public static String f(Context context) {
        String string = context.getSharedPreferences(Config.f12959f, 0).getString("parental_recovery", null);
        String str = String.valueOf((int) string.charAt(0)) + ((int) string.charAt(string.length() - 1));
        c.a.a.a.a.J("Methods - Recovery Key -- ", string, "XCIPTV_TAG");
        return str;
    }

    public static void f0(ArrayList<HashMap<String, String>> arrayList, String str, Context context) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Config.f12959f, 0).edit();
        editorEdit.putString(str, new Gson().toJson(arrayList));
        editorEdit.apply();
    }

    public static String g(String str) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("MD5").digest(str.getBytes());
            StringBuffer stringBuffer = new StringBuffer();
            for (byte b2 : bArrDigest) {
                stringBuffer.append(Integer.toHexString((b2 & 255) | 256).substring(1, 3));
            }
            return stringBuffer.toString();
        } catch (NoSuchAlgorithmException unused) {
            return null;
        }
    }

    public static void g0(Context context, Class<?> cls) {
        if (c0(context, cls)) {
            return;
        }
        context.startService(new Intent(context, cls));
    }

    public static int h(Date date, Date date2) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
            long time = date2.getTime() - date.getTime();
            if (time < 0) {
                time = (simpleDateFormat.parse("24:00").getTime() - date.getTime()) + (date2.getTime() - simpleDateFormat.parse("00:00").getTime());
            }
            long j2 = time - ((long) (((int) (time / 86400000)) * 86400000));
            int i2 = (int) (j2 / 3600000);
            return (i2 * 60) + (((int) (j2 - ((long) (TrafficHistory.TIME_PERIOD_HOURS * i2)))) / TrafficHistory.TIME_PERIOD_MINTUES);
        } catch (ParseException unused) {
            return 0;
        }
    }

    public static void h0(Context context) {
        if (Config.G) {
            return;
        }
        g gVar = new g(context);
        new ArrayList().clear();
        ArrayList<i> arrayListU = gVar.u("Scheduled");
        boolean z = false;
        for (int i2 = 0; i2 < arrayListU.size(); i2++) {
            if (P().equals(arrayListU.get(i2).f11738g) || Q(P(), arrayListU.get(i2).f11738g).equals("smaller")) {
                z = true;
                break;
            }
        }
        if (z) {
            if (!c0(context, RecordingServices.class)) {
                g0(context, RecordingServices.class);
            }
            Log.d("XCIPTV_TAG", "Methods - Future Schedule Recording found. Recording service started");
        } else {
            if (c0(context, RecordingServices.class)) {
                context.stopService(new Intent(context, (Class<?>) RecordingServices.class));
            }
            Log.d("XCIPTV_TAG", "Methods - Future Schedule Recording not found. Recording service will no started");
        }
    }

    public static int i(Date date, Date date2, SimpleDateFormat simpleDateFormat) {
        try {
            long time = date2.getTime() - date.getTime();
            if (time < 0) {
                time = (simpleDateFormat.parse("24:00").getTime() - date.getTime()) + (date2.getTime() - simpleDateFormat.parse("00:00").getTime());
            }
            int i2 = (int) (time / 86400000);
            long j2 = time - ((long) (86400000 * i2));
            int i3 = (int) (j2 / 3600000);
            int i4 = ((int) (j2 - ((long) (TrafficHistory.TIME_PERIOD_HOURS * i3)))) / TrafficHistory.TIME_PERIOD_MINTUES;
            Log.i("XCIPTV_TAG", "Days: " + i2 + ", Hours: " + i3 + ", Mins: " + i4);
            return (i3 * 60) + i4 + (i2 * 24 * 60);
        } catch (ParseException unused) {
            return 0;
        }
    }

    public static String i0(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd:HH-mm");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static int j(Date date, Date date2) {
        long time = date2.getTime() - date.getTime();
        System.out.println("startDate111 : " + date);
        System.out.println("endDate1111 : " + date2);
        System.out.println("different111 : " + time);
        long j2 = time / 86400000;
        long j3 = time % 86400000;
        long j4 = j3 / 3600000;
        long j5 = j3 % 3600000;
        System.out.printf("%d days, %d hours, %d minutes, %d seconds%n", Long.valueOf(j2), Long.valueOf(j4), Long.valueOf(j5 / RealWebSocket.CANCEL_AFTER_CLOSE_MILLIS), Long.valueOf((j5 % RealWebSocket.CANCEL_AFTER_CLOSE_MILLIS) / 1000));
        return (int) j4;
    }

    public static String j0(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd:HH-mm");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static int k(Date date, Date date2) {
        long time = date2.getTime() - date.getTime();
        System.out.println("startDate111 : " + date);
        System.out.println("endDate1111 : " + date2);
        System.out.println("different111 : " + time);
        long j2 = time / 86400000;
        long j3 = time % 86400000;
        long j4 = j3 / 3600000;
        long j5 = j3 % 3600000;
        long j6 = j5 / RealWebSocket.CANCEL_AFTER_CLOSE_MILLIS;
        System.out.printf("%d days, %d hours, %d minutes, %d seconds%n", Long.valueOf(j2), Long.valueOf(j4), Long.valueOf(j6), Long.valueOf((j5 % RealWebSocket.CANCEL_AFTER_CLOSE_MILLIS) / 1000));
        return (int) ((j4 * 60) + j6);
    }

    public static void l(String str, String str2, Context context) {
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(context).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str2);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText("OK");
        button.setOnClickListener(new b(alertDialogCreate));
        alertDialogCreate.show();
    }

    public static void m(Context context, String str) {
        int i2;
        int i3 = 0;
        SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
        if (!Config.O.equals("xtreamcodes")) {
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.putString("timeShiftHR", "0");
            editorEdit.putString("timeShiftMin", "0");
            editorEdit.apply();
            editorEdit.commit();
            return;
        }
        String string = sharedPreferences.getString("timezone", null);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        simpleDateFormat.setTimeZone(TimeZone.getDefault());
        Date date = new Date();
        String str2 = simpleDateFormat.format(date);
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        simpleDateFormat2.setTimeZone(TimeZone.getTimeZone(string));
        String str3 = simpleDateFormat2.format(date);
        try {
            long time = simpleDateFormat2.parse(str2).getTime() - simpleDateFormat.parse(str2).getTime();
            int i4 = ((int) time) / TrafficHistory.TIME_PERIOD_HOURS;
            try {
                i2 = ((int) (time % ((long) TrafficHistory.TIME_PERIOD_HOURS))) / TrafficHistory.TIME_PERIOD_MINTUES;
                i3 = i4;
            } catch (ParseException unused) {
                i3 = i4;
                i2 = 0;
            }
        } catch (ParseException unused2) {
        }
        Log.d("XCIPTV_TAG", "Methods - current_datetime_phone_timezone--" + str2 + " current_datetime_xc_timezone-" + str3);
        StringBuilder sb = new StringBuilder();
        sb.append("Methods - current_datetime_XC--");
        sb.append(string);
        Log.d("XCIPTV_TAG", sb.toString());
        Log.d("XCIPTV_TAG", "Methods - current_datetime_hr : " + i3);
        Log.d("XCIPTV_TAG", "Methods - current_datetime_min : " + i2);
        if (!sharedPreferences.contains("timeShiftHR")) {
            SharedPreferences.Editor editorEdit2 = sharedPreferences.edit();
            editorEdit2.putString("timeShiftHR", String.valueOf(i3));
            editorEdit2.putString("timeShiftMin", String.valueOf(i2));
            editorEdit2.apply();
            editorEdit2.commit();
            return;
        }
        if (str.equals("yes")) {
            SharedPreferences.Editor editorEdit3 = sharedPreferences.edit();
            editorEdit3.putString("timeShiftHR", String.valueOf(i3));
            editorEdit3.putString("timeShiftMin", String.valueOf(i2));
            editorEdit3.apply();
            editorEdit3.commit();
        }
    }

    public static void n(Context context, String str) {
        int i2;
        String strSubstring = str.substring(str.length() - 5);
        int i3 = 0;
        SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
        if (!Config.O.equals("xtreamcodes")) {
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.putString("timeShiftHR", "0");
            editorEdit.putString("timeShiftMin", "0");
            editorEdit.apply();
            editorEdit.commit();
            return;
        }
        String str2 = "notfound";
        for (String str3 : e0.a().keySet()) {
            if (e0.a().get(str3).equals(strSubstring)) {
                str2 = str3;
            }
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        simpleDateFormat.setTimeZone(TimeZone.getDefault());
        Date date = new Date();
        String str4 = simpleDateFormat.format(date);
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        simpleDateFormat2.setTimeZone(TimeZone.getTimeZone(str2));
        simpleDateFormat2.format(date);
        try {
            long time = simpleDateFormat2.parse(str4).getTime() - simpleDateFormat.parse(str4).getTime();
            i2 = ((int) time) / TrafficHistory.TIME_PERIOD_HOURS;
            try {
                i3 = ((int) (time % ((long) TrafficHistory.TIME_PERIOD_HOURS))) / TrafficHistory.TIME_PERIOD_MINTUES;
            } catch (ParseException unused) {
            }
        } catch (ParseException unused2) {
            i2 = 0;
        }
        SharedPreferences.Editor editorEdit2 = sharedPreferences.edit();
        editorEdit2.putString("timeShiftHR", String.valueOf(i2));
        editorEdit2.putString("timeShiftMin", String.valueOf(i3));
        editorEdit2.apply();
        editorEdit2.commit();
    }

    public static String o(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String p(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd, HH:mm");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String q(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd, hh:mm a");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String r(String str) {
        Date date;
        try {
            date = new SimpleDateFormat("yyyyMMddHHmmss").parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return new SimpleDateFormat("h:mm a").format(date);
    }

    public static String s(Context context, String str, String str2, String str3) {
        Date date;
        context.getSharedPreferences(Config.f12959f, 0);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(str2);
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat(str3);
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String t(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String u(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("hh:mm aa");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String v(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyyMMddHHmmss");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String w(String str) {
        return String.valueOf(DateFormat.format("MMMM dd, yyyy", Long.parseLong(str) * 1000));
    }

    public static String x(String str) {
        Date date;
        Log.d("XCIPTV_TAG", "---------------" + str);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd, yyyy");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String y(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd, yyyy HH:mm");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }

    public static String z(String str) {
        Date date;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("MMM dd, yyyy HH:mm");
        try {
            date = simpleDateFormat.parse(str);
        } catch (ParseException unused) {
            date = null;
        }
        return simpleDateFormat2.format(date);
    }
}
