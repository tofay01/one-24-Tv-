package com.nathnetwork.xciptv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import b.u.u;
import c.a.b.p;
import c.a.b.t;
import c.e.b.c.i.a.e0;
import c.f.a.g5.h;
import c.f.a.j5.l;
import c.f.a.j5.n;
import c.f.a.n5.g;
import c.f.a.w4;
import c.f.a.x4;
import com.nathnetwork.xciptv.SplashActivity;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import de.blinkt.openvpn.LaunchVPN;
import de.blinkt.openvpn.VpnProfile;
import de.blinkt.openvpn.core.ConnectionStatus;
import de.blinkt.openvpn.core.ProfileManager;
import de.blinkt.openvpn.core.VpnStatus;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;
import okhttp3.HttpUrl;
import okhttp3.internal.cache.DiskLruCache;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class SplashActivity extends Activity implements VpnStatus.StateListener {
    public JSONObject A;
    public JSONObject B;
    public JSONObject C;
    public String D;
    public String E;
    public String F;
    public String G;
    public String H;
    public String I;
    public FrameLayout J;
    public ImageView K;
    public ImageView O;
    public ProfileManager U;
    public c.f.a.g5.a W;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public c.f.a.g5.b f12770b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public l f12771c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public ProgressBar f12772d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public SharedPreferences f12773e;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public FrameLayout f12775g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public TextView f12776h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public String f12777i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public String f12778j;
    public String k;
    public String l;
    public String m;
    public String n;
    public String o;
    public String p;
    public String q;
    public String r;
    public String s;
    public String t;
    public String u;
    public String v;
    public String w;
    public String x;
    public JSONObject y;
    public JSONObject z;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public Context f12774f = this;
    public int L = 1;
    public int M = 1;
    public String N = "0";
    public String P = HttpUrl.FRAGMENT_ENCODE_SET;
    public boolean Q = false;
    public int R = 0;
    public String S = "unknown";
    public String T = HttpUrl.FRAGMENT_ENCODE_SET;
    public ArrayList<n> V = new ArrayList<>();
    public boolean X = true;

    public class a implements Runnable {

        /* JADX INFO: renamed from: com.nathnetwork.xciptv.SplashActivity$a$a, reason: collision with other inner class name */
        public class RunnableC0135a implements Runnable {
            public RunnableC0135a() {
            }

            @Override // java.lang.Runnable
            public void run() {
                SplashActivity.a(SplashActivity.this);
            }
        }

        public a() {
        }

        @Override // java.lang.Runnable
        public void run() {
            new Handler().postDelayed(new RunnableC0135a(), 2000L);
        }
    }

    public class b implements Runnable {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ String f12781b;

        public b(String str) {
            this.f12781b = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.f12781b.equals("CONNECTED")) {
                Log.d("XCIPTV_TAG", "-----------failed---------state----------LEVEL_WAITING_FOR_USER_INPUT");
                SplashActivity.this.new c(null).execute(new Void[0]);
            }
        }
    }

    public class c extends AsyncTask<Void, Void, String> {
        public c() {
        }

        @Override // android.os.AsyncTask
        /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
        public void onPostExecute(String str) throws Throwable {
            super.onPostExecute(str);
            SplashActivity.this.f12772d.setVisibility(4);
            Log.d("XCIPTV_TAG", "SplashActivity - Failed == " + SplashActivity.this.N);
            if (!SplashActivity.this.N.equals("0")) {
                SplashActivity splashActivity = SplashActivity.this;
                int i2 = splashActivity.M + 1;
                splashActivity.M = i2;
                if (i2 == 2) {
                    splashActivity.N = "0";
                    Config.f12956c = Config.f12958e;
                    SplashActivity.this.new c().execute(new Void[0]);
                    return;
                } else {
                    if (i2 == 3) {
                        Log.d("XCIPTV_TAG", "SplashActivity - All Portals Login Failed-------");
                        SplashActivity.this.i();
                        return;
                    }
                    return;
                }
            }
            if (!SplashActivity.this.E.equals(DiskLruCache.VERSION_1) || !SplashActivity.this.F.equals("ACTIVE")) {
                Log.d("XCIPTV_TAG", "SplashActivity - Invalid License-----");
                SplashActivity.this.i();
                return;
            }
            Log.d("XCIPTV_TAG", "------Valid License-----");
            try {
                SharedPreferences.Editor editorEdit = SplashActivity.this.f12773e.edit();
                editorEdit.putString("appname", SplashActivity.this.C.getString("appname"));
                editorEdit.putString("appid", SplashActivity.this.C.getString("id"));
                editorEdit.putString("version_code", SplashActivity.this.C.getString("version_code"));
                editorEdit.putString("login_type", SplashActivity.this.C.getString("login_type"));
                editorEdit.putString("customerid", SplashActivity.this.C.getString("customerid"));
                editorEdit.putString("expire", SplashActivity.this.C.getString("expire"));
                editorEdit.putString("status_app", SplashActivity.this.C.getString("status"));
                editorEdit.putString("support_email", SplashActivity.this.C.getString("support_email"));
                editorEdit.putString("support_phone", SplashActivity.this.C.getString("support_phone"));
                editorEdit.putString("portal", SplashActivity.this.C.getString("portal"));
                editorEdit.putString("portal2", SplashActivity.this.C.getString("portal2"));
                editorEdit.putString("portal3", SplashActivity.this.C.getString("portal3"));
                editorEdit.putString("portal4", SplashActivity.this.C.getString("portal4"));
                editorEdit.putString("portal5", SplashActivity.this.C.getString("portal5"));
                editorEdit.putString("portal_name", SplashActivity.this.C.getString("portal_name"));
                editorEdit.putString("portal2_name", SplashActivity.this.C.getString("portal2_name"));
                editorEdit.putString("portal3_name", SplashActivity.this.C.getString("portal3_name"));
                editorEdit.putString("portal4_name", SplashActivity.this.C.getString("portal4_name"));
                editorEdit.putString("portal5_name", SplashActivity.this.C.getString("portal5_name"));
                editorEdit.putString("panel", SplashActivity.this.C.getString("panel"));
                editorEdit.putString("epg_mode", SplashActivity.this.C.getString("epg_mode"));
                String str2 = "(XC)";
                if (!SplashActivity.this.C.getString("panel").equals("xtreamcodes")) {
                    if (SplashActivity.this.C.getString("panel").equals("ezserver")) {
                        str2 = "(EZS)";
                    } else if (SplashActivity.this.C.getString("panel").equals("m3u")) {
                        str2 = "(M3U)";
                    }
                }
                if (Config.f12955b.equals("no")) {
                    editorEdit.putString("whichPanel", SplashActivity.this.C.getString("panel"));
                }
                if (Config.f12955b.equals("no")) {
                    if (SplashActivity.this.C.getString("portal").equals("0")) {
                        SplashActivity.this.f12770b.S("PANEL 1 " + str2);
                    } else {
                        SplashActivity.this.f12770b.l("PANEL 1 " + str2, Encrypt.c(SplashActivity.this.C.getString("portal")));
                    }
                    if (SplashActivity.this.C.getString("portal2").equals("0")) {
                        SplashActivity.this.f12770b.S("PANEL 2 " + str2);
                    } else {
                        SplashActivity.this.f12770b.l("PANEL 2 " + str2, Encrypt.c(SplashActivity.this.C.getString("portal2")));
                    }
                    if (SplashActivity.this.C.getString("portal3").equals("0")) {
                        SplashActivity.this.f12770b.S("PANEL 3 " + str2);
                    } else {
                        SplashActivity.this.f12770b.l("PANEL 3 " + str2, Encrypt.c(SplashActivity.this.C.getString("portal3")));
                    }
                    if (SplashActivity.this.C.getString("portal4").equals("0")) {
                        SplashActivity.this.f12770b.S("PANEL 4 " + str2);
                    } else {
                        SplashActivity.this.f12770b.l("PANEL 4 " + str2, Encrypt.c(SplashActivity.this.C.getString("portal4")));
                    }
                    if (SplashActivity.this.C.getString("portal5").equals("0")) {
                        SplashActivity.this.f12770b.S("PANEL 5 " + str2);
                    } else {
                        SplashActivity.this.f12770b.l("PANEL 5 " + str2, Encrypt.c(SplashActivity.this.C.getString("portal5")));
                    }
                }
                editorEdit.putString("portal_vod", SplashActivity.this.C.getString("portal_vod"));
                editorEdit.putString("portal_series", SplashActivity.this.C.getString("portal_series"));
                boolean zEquals = SplashActivity.this.C.getString("portal_vod").equals("no");
                String str3 = HttpUrl.FRAGMENT_ENCODE_SET;
                if (!zEquals || !SplashActivity.this.C.getString("portal_vod").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                    Config.E = SplashActivity.this.C.getString("portal_vod");
                }
                if (!SplashActivity.this.C.getString("portal_series").equals("no") || !SplashActivity.this.C.getString("portal_series").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                    Config.D = SplashActivity.this.C.getString("portal_series");
                }
                editorEdit.putString("apkurl", SplashActivity.this.C.getString("apkurl"));
                editorEdit.putString("backupurl", SplashActivity.this.C.getString("backupurl"));
                editorEdit.putString("logurl", SplashActivity.this.C.getString("logurl"));
                editorEdit.putString("apkautoupdate", SplashActivity.this.C.getString("apkautoupdate"));
                editorEdit.putString("btn_live", SplashActivity.this.C.getString("btn_live"));
                editorEdit.putString("btn_live2", SplashActivity.this.C.getString("btn_live2"));
                editorEdit.putString("btn_live3", SplashActivity.this.C.getString("btn_live3"));
                editorEdit.putString("btn_live4", SplashActivity.this.C.getString("btn_live4"));
                editorEdit.putString("btn_live5", SplashActivity.this.C.getString("btn_live5"));
                editorEdit.putString("btn_vod", SplashActivity.this.C.getString("btn_vod"));
                editorEdit.putString("btn_vod2", SplashActivity.this.C.getString("btn_vod2"));
                editorEdit.putString("btn_vod3", SplashActivity.this.C.getString("btn_vod3"));
                editorEdit.putString("btn_vod4", SplashActivity.this.C.getString("btn_vod4"));
                editorEdit.putString("btn_vod5", SplashActivity.this.C.getString("btn_vod5"));
                editorEdit.putString("btn_epg", SplashActivity.this.C.getString("btn_epg"));
                editorEdit.putString("btn_epg2", SplashActivity.this.C.getString("btn_epg2"));
                editorEdit.putString("btn_epg3", SplashActivity.this.C.getString("btn_epg3"));
                editorEdit.putString("btn_epg4", SplashActivity.this.C.getString("btn_epg4"));
                editorEdit.putString("btn_epg5", SplashActivity.this.C.getString("btn_epg5"));
                editorEdit.putString("btn_series", SplashActivity.this.C.getString("btn_series"));
                editorEdit.putString("btn_series2", SplashActivity.this.C.getString("btn_series2"));
                editorEdit.putString("btn_series3", SplashActivity.this.C.getString("btn_series3"));
                editorEdit.putString("btn_series4", SplashActivity.this.C.getString("btn_series4"));
                editorEdit.putString("btn_series5", SplashActivity.this.C.getString("btn_series5"));
                editorEdit.putString("btn_radio", SplashActivity.this.C.getString("btn_radio"));
                editorEdit.putString("btn_radio2", SplashActivity.this.C.getString("btn_radio2"));
                editorEdit.putString("btn_radio3", SplashActivity.this.C.getString("btn_radio3"));
                editorEdit.putString("btn_radio4", SplashActivity.this.C.getString("btn_radio4"));
                editorEdit.putString("btn_radio5", SplashActivity.this.C.getString("btn_radio5"));
                editorEdit.putString("btn_catchup", SplashActivity.this.C.getString("btn_catchup"));
                editorEdit.putString("btn_catchup2", SplashActivity.this.C.getString("btn_catchup2"));
                editorEdit.putString("btn_catchup3", SplashActivity.this.C.getString("btn_catchup3"));
                editorEdit.putString("btn_catchup4", SplashActivity.this.C.getString("btn_catchup4"));
                editorEdit.putString("btn_catchup5", SplashActivity.this.C.getString("btn_catchup5"));
                editorEdit.putString("btn_account", SplashActivity.this.C.getString("btn_account"));
                editorEdit.putString("btn_account2", SplashActivity.this.C.getString("btn_account2"));
                editorEdit.putString("btn_account3", SplashActivity.this.C.getString("btn_account3"));
                editorEdit.putString("btn_pr", SplashActivity.this.C.getString("btn_pr"));
                editorEdit.putString("btn_rec", SplashActivity.this.C.getString("btn_rec"));
                editorEdit.putString("btn_vpn", SplashActivity.this.C.getString("btn_vpn"));
                editorEdit.putString("btn_update", SplashActivity.this.C.getString("btn_update"));
                editorEdit.putString("btn_noti", SplashActivity.this.C.getString("btn_noti"));
                editorEdit.putString("btn_fav", SplashActivity.this.C.getString("btn_fav"));
                editorEdit.putString("btn_fav2", SplashActivity.this.C.getString("btn_fav2"));
                editorEdit.putString("btn_fav3", SplashActivity.this.C.getString("btn_fav3"));
                editorEdit.putString("btn_fav3", SplashActivity.this.C.getString("btn_fav3"));
                if (SplashActivity.this.C.getString("show_expire").isEmpty() || SplashActivity.this.C.getString("show_expire").equals(HttpUrl.FRAGMENT_ENCODE_SET) || SplashActivity.this.C.getString("show_expire").length() == 0) {
                    editorEdit.putString("show_expire", "no");
                } else {
                    editorEdit.putString("show_expire", SplashActivity.this.C.getString("show_expire"));
                }
                if (SplashActivity.this.C.getString("theme").isEmpty() || SplashActivity.this.C.getString("theme").equals(HttpUrl.FRAGMENT_ENCODE_SET) || SplashActivity.this.C.getString("theme").length() == 0) {
                    editorEdit.putString("theme", "no");
                } else {
                    Config.P = SplashActivity.this.C.getString("theme");
                }
                if (SplashActivity.this.C.getString("agent").isEmpty() || SplashActivity.this.C.getString("agent").equals(HttpUrl.FRAGMENT_ENCODE_SET) || SplashActivity.this.C.getString("agent").length() == 0) {
                    editorEdit.putString("agent", "no");
                } else {
                    editorEdit.putString("agent", SplashActivity.this.C.getString("agent"));
                }
                if (!SplashActivity.this.C.getString("agent").equals("no")) {
                    Config.f12962i = SplashActivity.this.C.getString("agent");
                }
                editorEdit.putString("filter_status", SplashActivity.this.C.getString("filter_status"));
                if (!SplashActivity.this.f12773e.contains("bg_epg_update")) {
                    editorEdit.putString("bjob", SplashActivity.this.C.getString("bjob"));
                }
                editorEdit.putString("epg_url", SplashActivity.this.C.getString("epg_url"));
                editorEdit.putString("ovpn_url", Encrypt.c(SplashActivity.this.C.getString("ovpn_url")));
                if (SplashActivity.this.f12773e.contains("bg_epg_update")) {
                    if (SplashActivity.this.f12773e.getString("bg_epg_update", null).equals("yes")) {
                        Config.J = "yes";
                    } else {
                        Config.J = "no";
                    }
                } else if (SplashActivity.this.C.getString("bjob").isEmpty() || SplashActivity.this.C.getString("bjob").equals(HttpUrl.FRAGMENT_ENCODE_SET) || SplashActivity.this.C.getString("bjob").length() == 0) {
                    Config.J = "no";
                } else {
                    Config.J = SplashActivity.this.C.getString("bjob");
                }
                editorEdit.putString("ms", SplashActivity.this.C.getString("ms"));
                editorEdit.putString("ms2", SplashActivity.this.C.getString("ms2"));
                editorEdit.putString("ms3", SplashActivity.this.C.getString("ms3"));
                editorEdit.putString("settings_app", SplashActivity.this.C.getString("settings_app"));
                editorEdit.putString("settings_account", SplashActivity.this.C.getString("settings_account"));
                editorEdit.putString("player", SplashActivity.this.C.getString("player"));
                if (!SplashActivity.this.f12773e.contains("whichplayer_tv")) {
                    if (SplashActivity.this.C.getString("player_tv").equals("EXO")) {
                        editorEdit.putString("whichplayer_tv", "EXO");
                    } else {
                        editorEdit.putString("whichplayer_tv", "VLC");
                    }
                }
                if (!SplashActivity.this.f12773e.contains("whichplayer_vod")) {
                    if (SplashActivity.this.C.getString("player_vod").equals("EXO")) {
                        editorEdit.putString("whichplayer_vod", "EXO");
                    } else {
                        editorEdit.putString("whichplayer_vod", "VLC");
                    }
                }
                if (!SplashActivity.this.f12773e.contains("whichplayer_series")) {
                    if (SplashActivity.this.C.getString("player_series").equals("EXO")) {
                        editorEdit.putString("whichplayer_series", "EXO");
                    } else {
                        editorEdit.putString("whichplayer_series", "VLC");
                    }
                }
                editorEdit.putString("message_enabled", SplashActivity.this.C.getString("message_enabled"));
                editorEdit.putString("announcement_enabled", SplashActivity.this.C.getString("announcement_enabled"));
                editorEdit.putString("updateuserinfo_enabled", SplashActivity.this.C.getString("updateuserinfo_enabled"));
                editorEdit.putString("whatsupcheck_enabled", SplashActivity.this.C.getString("whatsupcheck_enabled"));
                editorEdit.putString("btn_signup", SplashActivity.this.C.getString("btn_signup"));
                editorEdit.putString("btn_login_account", SplashActivity.this.C.getString("btn_login_account"));
                editorEdit.putString("btn_login_settings", SplashActivity.this.C.getString("btn_login_settings"));
                editorEdit.putString("stream_type", SplashActivity.this.C.getString("stream_type"));
                SplashActivity.this.D = SplashActivity.this.C.getString("stream_type");
                if (!SplashActivity.this.f12773e.contains("streamFormat") || SplashActivity.this.D.length() == 0) {
                    editorEdit.putString("streamFormat", SplashActivity.this.D);
                }
                editorEdit.putString("logs", SplashActivity.this.C.getString("logs"));
                editorEdit.putString("login_logo", SplashActivity.this.C.getString("login_logo"));
                editorEdit.putString("version", SplashActivity.this.S);
                editorEdit.putString("versioncode", String.valueOf(SplashActivity.this.R));
                if (!SplashActivity.this.f12773e.contains("language")) {
                    editorEdit.putString("language", SplashActivity.this.C.getString("app_language"));
                }
                if (!SplashActivity.this.f12773e.contains("load_last_channel")) {
                    editorEdit.putString("load_last_channel", SplashActivity.this.C.getString("load_last_channel"));
                }
                editorEdit.putString("admob_banner_id", SplashActivity.this.C.getString("admob_banner_id"));
                editorEdit.putString("admob_interstitial_id", SplashActivity.this.C.getString("admob_interstitial_id"));
                editorEdit.putString("mnt_message", SplashActivity.this.C.getString("mnt_message"));
                editorEdit.putString("mnt_status", SplashActivity.this.C.getString("mnt_status"));
                editorEdit.putString("mnt_expire", SplashActivity.this.C.getString("mnt_expire"));
                editorEdit.putString("show_cat_count", SplashActivity.this.C.getString("show_cat_count"));
                editorEdit.putString("activation_url", SplashActivity.this.C.getString("activation_url"));
                if (!SplashActivity.this.f12773e.contains("did")) {
                    editorEdit.putString("did", UUID.nameUUIDFromBytes(Methods.e(8).getBytes()).toString());
                }
                editorEdit.apply();
                try {
                    str3 = "VERSION.RELEASE : " + Build.VERSION.RELEASE + "\nVERSION.SDK.NUMBER : " + Build.VERSION.SDK_INT + "\nBOOTLOADER : " + Build.BOOTLOADER + "\nBRAND : " + Build.BRAND + "\nSERIAL : " + Build.SERIAL + "\nHARDWARE : " + Build.HARDWARE + "\nHOST : " + Build.HOST + "\nMANUFACTURER : " + Build.MANUFACTURER + "\nMODEL : " + Build.MODEL;
                } catch (Exception unused) {
                }
                Methods.a("--------Log Started\n" + Methods.M() + "\n" + Config.f12962i + "\n--------Device Details\n" + str3 + "\n--------App Default Configs\n" + ("DEFAULT PLAYER LIVE : " + SplashActivity.this.f12773e.getString("whichplayer_tv", null) + "\nDEFAULT PLAYER VODS : " + SplashActivity.this.f12773e.getString("whichplayer_vod", null) + "\nDEFAULT PLAYER SERIES : " + SplashActivity.this.f12773e.getString("whichplayer_series", null) + "\nDEFAULT STREAM TYPE : " + SplashActivity.this.f12773e.getString("stream_type", null) + "\nSHOW EXPIRATION : " + SplashActivity.this.C.getString("show_expire")) + "\n--------");
                SplashActivity.e(SplashActivity.this, SplashActivity.this.C.getString("mnt_status"), SplashActivity.this.C.getString("mnt_message"), SplashActivity.this.C.getString("mnt_expire"));
            } catch (JSONException unused2) {
            }
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) {
            Log.d("XCIPTV_TAG", "SplashActivity - License Check Running-----------");
            String strB = Encrypt.b(new c.f.a.n5.e().a(Config.f12956c + "ApiIPTV.php?tag=licV3&l=" + Methods.g(Config.a) + "&b=" + SplashActivity.this.f12774f.getPackageName() + "&a=" + Config.f12962i));
            if (strB == null) {
                SplashActivity splashActivity = SplashActivity.this;
                splashActivity.N = DiskLruCache.VERSION_1;
                return splashActivity.p;
            }
            try {
                SplashActivity.this.B = new JSONObject(strB);
                SplashActivity.this.E = SplashActivity.this.B.getString("success");
                SplashActivity.this.C = new JSONObject(SplashActivity.this.B.getString("app"));
                SplashActivity.this.F = SplashActivity.this.C.getString("status");
                return null;
            } catch (JSONException unused) {
                SplashActivity splashActivity2 = SplashActivity.this;
                splashActivity2.N = DiskLruCache.VERSION_1;
                return splashActivity2.p;
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }

        public c(a aVar) {
        }
    }

    public class d extends AsyncTask<Void, Void, Void> {
        public d(a aVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            String strA = Encrypt.a(SplashActivity.this.f12771c.f11752e);
            c.a.a.a.a.J("SplashActivity - ", strA, "XCIPTV_TAG");
            try {
                URL url = new URL(strA);
                URLConnection uRLConnectionOpenConnection = url.openConnection();
                uRLConnectionOpenConnection.connect();
                int contentLength = uRLConnectionOpenConnection.getContentLength();
                InputStream inputStreamOpenStream = url.openStream();
                File file = new File("/data/data/" + Config.f12959f);
                if (!file.exists()) {
                    file.mkdir();
                }
                FileOutputStream fileOutputStream = new FileOutputStream(file + "/tv_m3u.txt");
                byte[] bArr = new byte[1024];
                long j2 = 0;
                int i2 = 0;
                while (true) {
                    int i3 = inputStreamOpenStream.read(bArr);
                    if (i3 == -1) {
                        inputStreamOpenStream.close();
                        fileOutputStream.close();
                        return null;
                    }
                    j2 += (long) i3;
                    int i4 = (((int) j2) * 100) / contentLength;
                    if (i4 % 10 == 0 && i2 != i4) {
                        i2 = i4;
                    }
                    fileOutputStream.write(bArr, 0, i3);
                }
            } catch (FileNotFoundException unused) {
                SplashActivity.this.Q = true;
                Methods.F();
                return null;
            } catch (MalformedURLException unused2) {
                SplashActivity.this.Q = true;
                Methods.F();
                return null;
            } catch (IOException unused3) {
                SplashActivity.this.Q = true;
                Methods.F();
                return null;
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) {
            super.onPostExecute(r2);
            SplashActivity splashActivity = SplashActivity.this;
            if (splashActivity.Q) {
                splashActivity.i();
            } else {
                SplashActivity.b(splashActivity);
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class e extends AsyncTask<Void, Void, String> {
        public e(a aVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) throws Throwable {
            String str = SplashActivity.this.I + "/player_api.php?username=" + SplashActivity.this.G + "&password=" + SplashActivity.this.H;
            Log.d("XCIPTV_TAG", "SplashActivity - " + str);
            String strA = new c.f.a.n5.e().a(str);
            if (strA == null) {
                SplashActivity.this.p = "0";
                return "0";
            }
            try {
                SplashActivity.this.y = new JSONObject(strA);
                SplashActivity.this.z = new JSONObject(SplashActivity.this.y.getString("user_info"));
                SplashActivity.this.p = SplashActivity.this.z.getString("auth");
                SplashActivity.this.f12778j = SplashActivity.this.z.getString("status");
                if (SplashActivity.this.p.equals(DiskLruCache.VERSION_1) && SplashActivity.this.f12778j.equals("Active")) {
                    SplashActivity.this.A = new JSONObject(SplashActivity.this.y.getString("server_info"));
                    SplashActivity.this.f12777i = SplashActivity.this.z.getString("message");
                    SplashActivity.this.f12778j = SplashActivity.this.z.getString("status");
                    SplashActivity.this.k = SplashActivity.this.z.getString("exp_date");
                    SplashActivity.this.l = SplashActivity.this.z.getString("is_trial");
                    SplashActivity.this.m = SplashActivity.this.z.getString("active_cons");
                    SplashActivity.this.n = SplashActivity.this.z.getString("created_at");
                    SplashActivity.this.o = SplashActivity.this.z.getString("max_connections");
                    SplashActivity.this.q = SplashActivity.this.A.getString("url");
                    SplashActivity.this.r = SplashActivity.this.A.getString("port");
                    SplashActivity.this.s = SplashActivity.this.A.getString("https_port");
                    SplashActivity.this.t = SplashActivity.this.A.getString("server_protocol");
                    SplashActivity.this.u = SplashActivity.this.A.getString("rtmp_port");
                    SplashActivity.this.v = SplashActivity.this.A.getString("timezone");
                    SplashActivity.this.w = SplashActivity.this.A.getString("timestamp_now");
                    SplashActivity.this.x = SplashActivity.this.A.getString("time_now");
                    Methods.a("is_trial - " + SplashActivity.this.l + " | max_connections - " + SplashActivity.this.o + " | active_cons - " + SplashActivity.this.m + " | https_port - " + SplashActivity.this.s + " | server_protocol - " + SplashActivity.this.t + " | timezone - " + SplashActivity.this.v);
                }
                return null;
            } catch (JSONException unused) {
                SplashActivity.this.p = "0";
                return "0";
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) throws Throwable {
            super.onPostExecute(str);
            SplashActivity.this.f12772d.setVisibility(4);
            if (!SplashActivity.this.p.equals(DiskLruCache.VERSION_1)) {
                SplashActivity.this.i();
                return;
            }
            if (!SplashActivity.this.f12778j.equals("Active")) {
                SplashActivity.this.i();
                return;
            }
            if (!Encrypt.a(SplashActivity.this.f12771c.f11752e).equals(SplashActivity.this.I)) {
                Config.q = "yes";
            }
            SplashActivity splashActivity = SplashActivity.this;
            splashActivity.f12770b.u(Config.y, Encrypt.c(splashActivity.G), Encrypt.c(SplashActivity.this.H), Encrypt.c(SplashActivity.this.I));
            SharedPreferences.Editor editorEdit = SplashActivity.this.f12773e.edit();
            editorEdit.putString("message", SplashActivity.this.f12777i);
            editorEdit.putString("status_acc", SplashActivity.this.f12778j);
            editorEdit.putString("exp_date", SplashActivity.this.k);
            editorEdit.putString("is_trial", SplashActivity.this.l);
            editorEdit.putString("active_cons", SplashActivity.this.m);
            editorEdit.putString("created_at", SplashActivity.this.n);
            editorEdit.putString("max_connections", SplashActivity.this.o);
            editorEdit.putString("timezone", SplashActivity.this.v);
            editorEdit.putString("message", SplashActivity.this.f12777i);
            editorEdit.putString("is_trial", SplashActivity.this.l);
            editorEdit.putString("max_connections", SplashActivity.this.o);
            editorEdit.putString("exp_date", SplashActivity.this.k);
            editorEdit.putString("status_acc", SplashActivity.this.f12778j);
            editorEdit.apply();
            editorEdit.commit();
            Methods.a("is_trial - " + SplashActivity.this.l + " | max_connections - " + SplashActivity.this.o + " | active_cons - " + SplashActivity.this.m + " | timezone - " + SplashActivity.this.v);
            SplashActivity.b(SplashActivity.this);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            SplashActivity splashActivity = SplashActivity.this;
            if (splashActivity.L == 1) {
                splashActivity.I = Encrypt.a(splashActivity.f12771c.f11752e);
                SplashActivity splashActivity2 = SplashActivity.this;
                splashActivity2.G = Encrypt.a(splashActivity2.f12771c.f11750c);
                SplashActivity splashActivity3 = SplashActivity.this;
                splashActivity3.H = Encrypt.a(splashActivity3.f12771c.f11751d);
            }
            if (SplashActivity.this.f12773e.getString("login_type", null).equals("mac")) {
                SplashActivity splashActivity4 = SplashActivity.this;
                splashActivity4.G = splashActivity4.f12773e.getString("mac", null);
                SplashActivity splashActivity5 = SplashActivity.this;
                splashActivity5.H = splashActivity5.f12773e.getString("mac", null);
            }
        }
    }

    public class f extends AsyncTask<Void, Void, String> {
        public f(a aVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) throws Throwable {
            String str = SplashActivity.this.I + "/token/createtoken?userid=" + SplashActivity.this.G + "&password=" + SplashActivity.this.H;
            Log.d("XCIPTV_TAG", "SplashActivity - " + str);
            String strA = new c.f.a.n5.e().a(str);
            if (strA == null) {
                SplashActivity.this.P = "-2";
                return null;
            }
            SplashActivity.this.P = strA.replaceAll("token=", HttpUrl.FRAGMENT_ENCODE_SET);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) throws Throwable {
            super.onPostExecute(str);
            if (SplashActivity.this.P.length() <= 3) {
                SplashActivity.this.i();
                return;
            }
            c.a.a.a.a.L(c.a.a.a.a.u("SplashActivity - LOGIN Success ------------------------------"), SplashActivity.this.P, "XCIPTV_TAG");
            SplashActivity splashActivity = SplashActivity.this;
            splashActivity.f12770b.u(Config.y, Encrypt.c(splashActivity.G), Encrypt.c(SplashActivity.this.H), Encrypt.c(SplashActivity.this.I));
            SplashActivity splashActivity2 = SplashActivity.this;
            splashActivity2.f12773e = splashActivity2.f12774f.getSharedPreferences(Config.f12959f, 0);
            SharedPreferences.Editor editorEdit = SplashActivity.this.f12773e.edit();
            editorEdit.putString("token", Encrypt.c(SplashActivity.this.P));
            editorEdit.apply();
            editorEdit.commit();
            SplashActivity.b(SplashActivity.this);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            SplashActivity splashActivity = SplashActivity.this;
            if (splashActivity.L == 1) {
                splashActivity.I = Encrypt.a(splashActivity.f12771c.f11752e);
                SplashActivity splashActivity2 = SplashActivity.this;
                splashActivity2.G = Encrypt.a(splashActivity2.f12771c.f11750c);
                SplashActivity splashActivity3 = SplashActivity.this;
                splashActivity3.H = Encrypt.a(splashActivity3.f12771c.f11751d);
            }
        }
    }

    public static void a(SplashActivity splashActivity) {
        if (splashActivity == null) {
            throw null;
        }
        Log.d("XCIPTV_TAG", "SplashActivity - Datetime Check Running-----------");
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        String strP = c.a.a.a.a.p(simpleDateFormat);
        new Date();
        new Date();
        try {
            if (simpleDateFormat.parse(strP).after(simpleDateFormat.parse("08/15/2020 23:00:00"))) {
                splashActivity.l();
            } else {
                AlertDialog alertDialogCreate = new AlertDialog.Builder(splashActivity).create();
                alertDialogCreate.setTitle("Date and Time!");
                alertDialogCreate.setMessage("Please check Date and Time.");
                alertDialogCreate.setButton(-3, "OK", new w4(splashActivity));
                alertDialogCreate.show();
            }
        } catch (ParseException unused) {
        }
    }

    public static void b(SplashActivity splashActivity) {
        if (splashActivity == null) {
            throw null;
        }
        splashActivity.startActivity(new Intent(splashActivity, (Class<?>) CategoriesActivity.class));
        splashActivity.finish();
    }

    public static void e(SplashActivity splashActivity, String str, String str2, String str3) {
        if (splashActivity == null) {
            throw null;
        }
        if (str.toLowerCase().equals("active")) {
            Log.d("XCIPTV_TAG", "SplashActivity - Found maintenance -----");
            Intent intent = new Intent(splashActivity, (Class<?>) MaintenanceActivity.class);
            intent.putExtra("message", str2);
            intent.putExtra("expire", str3);
            splashActivity.startActivity(intent);
            splashActivity.finish();
            return;
        }
        Log.d("XCIPTV_TAG", "SplashActivity - No maintenance -----");
        Log.d("XCIPTV_TAG", "SplashActivity - Perform Login");
        StringBuilder sb = new StringBuilder();
        sb.append("SplashActivity - Config.XCIPTV_PROFILE-----");
        c.a.a.a.a.L(sb, Config.y, "XCIPTV_TAG");
        if (splashActivity.f12770b.C(Config.y).equals("no")) {
            splashActivity.i();
            return;
        }
        if (splashActivity.f12771c.f11750c.equals("signed-out")) {
            SQLiteDatabase writableDatabase = splashActivity.f12770b.getWritableDatabase();
            try {
                writableDatabase.delete("user_history", "username = ?", new String[]{"signed-out"});
                writableDatabase.close();
                splashActivity.i();
                return;
            } catch (Throwable th) {
                writableDatabase.close();
                throw th;
            }
        }
        if (Config.O.equals("xtreamcodes")) {
            splashActivity.new e(null).execute(new Void[0]);
            return;
        }
        if (Config.O.equals("ezserver")) {
            splashActivity.new f(null).execute(new Void[0]);
        } else if (Config.O.equals("m3u")) {
            splashActivity.new d(null).execute(new Void[0]);
        } else {
            splashActivity.new e(null).execute(new Void[0]);
        }
    }

    public static /* synthetic */ void k(t tVar) {
    }

    public final void g() {
        String str;
        String str2;
        try {
            ProfileManager profileManager = ProfileManager.getInstance(this.f12774f);
            this.U = profileManager;
            Collection<VpnProfile> profiles = profileManager.getProfiles();
            if ((profiles != null || profiles.size() != 0) && this.U.getProfileByName("ORVPN") != null) {
                this.U.removeProfile(this.f12774f, this.U.getProfileByName("ORVPN"));
            }
            this.U = ProfileManager.getInstance(this.f12774f);
            e0.m(new FileInputStream(this.T), this.f12774f, "ORVPN");
            if (Encrypt.a(this.f12773e.getString("ovpn_url", null)).equals("no")) {
                str = this.V.get(0).k;
                str2 = this.V.get(0).l;
            } else if (this.V.get(0).k.equals(HttpUrl.FRAGMENT_ENCODE_SET) || this.V.get(0).k == null) {
                str = this.V.get(0).m;
                str2 = this.V.get(0).n;
            } else {
                str = this.V.get(0).k;
                str2 = this.V.get(0).l;
            }
            if (this.V.get(0).f11769i.equals("up")) {
                Log.d("XCIPTV_TAG", "------------up----");
                ProfileManager profileManager2 = ProfileManager.getInstance(this.f12774f);
                this.U = profileManager2;
                VpnProfile profileByName = profileManager2.getProfileByName("ORVPN");
                profileByName.mUsername = str2;
                profileByName.mPassword = str;
                Intent intent = new Intent(getApplicationContext(), (Class<?>) LaunchVPN.class);
                intent.putExtra(LaunchVPN.EXTRA_KEY, profileByName.getUUID().toString());
                intent.setAction("android.intent.action.MAIN");
                startActivity(intent);
                return;
            }
            if (this.V.get(0).f11769i.equals("noup")) {
                Log.d("XCIPTV_TAG", "------------noup----");
                ProfileManager profileManager3 = ProfileManager.getInstance(this.f12774f);
                this.U = profileManager3;
                VpnProfile profileByName2 = profileManager3.getProfileByName("ORVPN");
                Intent intent2 = new Intent(getApplicationContext(), (Class<?>) LaunchVPN.class);
                intent2.putExtra(LaunchVPN.EXTRA_KEY, profileByName2.getUUID().toString());
                intent2.setAction("android.intent.action.MAIN");
                startActivity(intent2);
                return;
            }
            if (this.V.get(0).f11769i.equals("kp")) {
                Log.d("XCIPTV_TAG", "------------kp----");
                ProfileManager profileManager4 = ProfileManager.getInstance(this.f12774f);
                this.U = profileManager4;
                VpnProfile profileByName3 = profileManager4.getProfileByName("ORVPN");
                profileByName3.mKeyPassword = str;
                Intent intent3 = new Intent(getApplicationContext(), (Class<?>) LaunchVPN.class);
                intent3.putExtra(LaunchVPN.EXTRA_KEY, profileByName3.getUUID().toString());
                intent3.setAction("android.intent.action.MAIN");
                startActivity(intent3);
            }
        } catch (Exception unused) {
        }
    }

    public final void h() {
        if (!this.V.get(0).f11767g.contains("http://") && !this.V.get(0).f11767g.contains("https://")) {
            this.T = this.V.get(0).f11767g;
            g();
            return;
        }
        this.T = this.f12774f.getFilesDir().getAbsolutePath() + "/orvpn.ovpn";
        u.r0(getApplicationContext(), new c.a.b.v.f()).a(new c.f.a.n5.c(this.V.get(0).f11767g, new p.b() { // from class: c.f.a.v
            @Override // c.a.b.p.b
            public final void a(Object obj) {
                this.a.j((byte[]) obj);
            }
        }, new p.a() { // from class: c.f.a.u
            @Override // c.a.b.p.a
            public final void a(c.a.b.t tVar) {
                SplashActivity.k(tVar);
            }
        }, null));
    }

    public final void i() {
        SharedPreferences.Editor editorEdit = this.f12774f.getSharedPreferences(Config.f12959f, 0).edit();
        editorEdit.remove("tvvodseries_dl_time");
        editorEdit.remove("epg_dl_time");
        editorEdit.apply();
        Methods.E();
        startActivity(new Intent(this, (Class<?>) LoginActivity.class));
        finish();
    }

    public /* synthetic */ void j(byte[] bArr) {
        if (bArr != null) {
            try {
                FileOutputStream fileOutputStreamOpenFileOutput = openFileOutput("orvpn.ovpn", 0);
                fileOutputStreamOpenFileOutput.write(bArr);
                fileOutputStreamOpenFileOutput.close();
                Toast.makeText(this.f12774f, "Download complete.", 1).show();
                g();
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "UNABLE TO DOWNLOAD FILE");
                new c(null).execute(new Void[0]);
            }
        }
    }

    public final void l() {
        this.V = this.W.C("0", true);
        if (!Methods.b0(this.f12774f)) {
            Toast.makeText(this.f12774f, "NO INTERNET", 0).show();
            i();
            return;
        }
        if (VpnStatus.isVPNActive()) {
            new c(null).execute(new Void[0]);
            return;
        }
        if (!this.f12773e.contains("ovpn_auto")) {
            new c(null).execute(new Void[0]);
            return;
        }
        if (!this.f12773e.getString("ovpn_auto", null).equals("on")) {
            new c(null).execute(new Void[0]);
            return;
        }
        try {
            if (this.V.size() > 0) {
                h();
            } else {
                new c(null).execute(new Void[0]);
            }
        } catch (Exception unused) {
            new c(null).execute(new Void[0]);
        }
    }

    @Override // android.app.Activity
    @SuppressLint({"SourceLockedOrientationActivity"})
    public void onCreate(Bundle bundle) {
        setRequestedOrientation(0);
        super.onCreate(bundle);
        setContentView(R.layout.activity_splash);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = 1;
            getWindow().addFlags(67108864);
            getWindow().setAttributes(attributes);
        }
        Config.i0 = false;
        CategoriesActivity.i0 = false;
        getApplicationContext().getPackageName();
        Log.d("XCIPTV_TAG", "SplashActivity Started");
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int i2 = displayMetrics.heightPixels;
        this.f12773e = this.f12774f.getSharedPreferences(Config.f12959f, 0);
        this.f12770b = new c.f.a.g5.b(this);
        new h(this.f12774f);
        this.W = new c.f.a.g5.a(this.f12774f);
        this.K = (ImageView) findViewById(R.id.img_dev_by);
        ImageView imageView = (ImageView) findViewById(R.id.img_splash_logo);
        this.O = imageView;
        imageView.setVisibility(8);
        if (Config.x) {
            this.O.setVisibility(0);
        }
        this.J = (FrameLayout) findViewById(R.id.layout_footer);
        ProgressBar progressBar = (ProgressBar) findViewById(R.id.progress_bar);
        this.f12772d = progressBar;
        progressBar.setVisibility(0);
        this.f12775g = (FrameLayout) findViewById(R.id.layout_maintenance_sp);
        this.f12776h = (TextView) findViewById(R.id.txt_maintenence_sp);
        this.f12775g.setVisibility(8);
        try {
            PackageInfo packageInfo = this.f12774f.getPackageManager().getPackageInfo(this.f12774f.getPackageName(), 0);
            this.S = packageInfo.versionName;
            this.R = (int) (Build.VERSION.SDK_INT >= 28 ? packageInfo.getLongVersionCode() : packageInfo.versionCode);
        } catch (PackageManager.NameNotFoundException unused) {
            Log.d("XCIPTV_TAG", "SplashActivity - Unable to get Version Code and Version");
        }
        if (this.f12773e.contains("xciptv_profile")) {
            Config.y = this.f12773e.getString("xciptv_profile", null);
            if (this.f12773e.contains("whichPanel")) {
                StringBuilder sbU = c.a.a.a.a.u("SplashActivity - ");
                sbU.append(this.f12773e.getString("whichPanel", null));
                Log.d("XCIPTV_TAG", sbU.toString());
                Config.O = this.f12773e.getString("whichPanel", null);
            }
            if (this.f12770b.C(Config.y).equals("yes")) {
                this.f12771c = this.f12770b.U(Config.y);
            }
        }
        try {
            Log.d("XCIPTV_TAG", "SplashActivity -  GenerateKEY --" + Methods.K());
            SharedPreferences.Editor editorEdit = this.f12773e.edit();
            editorEdit.putString("enc_key", Methods.K());
            editorEdit.apply();
            editorEdit.commit();
        } catch (NoSuchAlgorithmException e2) {
            e2.printStackTrace();
        }
        if (Config.f12955b.equals("no") && Config.w.equals("no")) {
            this.K.setVisibility(8);
        }
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.J.getLayoutParams();
        layoutParams.height = (int) (((double) i2) / 6.75d);
        this.J.setLayoutParams(layoutParams);
        if (((UiModeManager) getSystemService("uimode")).getCurrentModeType() == 4) {
            Config.o = "TV";
            Log.d("XCIPTV_TAG", "SplashActivity - Running on a TV Device");
        } else {
            Config.o = "NON-TV";
            Log.d("XCIPTV_TAG", "SplashActivity - Running on a non-TV Device");
        }
        if (this.f12773e.contains("parental_contorl")) {
            Config.l = this.f12773e.getString("parental_contorl", null);
        } else {
            Config.l = "0000";
        }
        c.a.a.a.a.L(c.a.a.a.a.u("SplashActivity - Parental Control Password-------------"), Config.l, "XCIPTV_TAG");
        Config.f12956c = Config.f12957d;
        if (Methods.b0(this.f12774f)) {
            new Handler().postDelayed(new a(), 2000L);
            Log.d("XCIPTV_TAG", "SplashActivity - Network Available");
        } else {
            Methods.l("No Internet!", getString(R.string.please_check_internet_connection), this.f12774f);
        }
        Context context = this.f12774f;
        try {
            if (!Config.g0) {
                Config.g0 = true;
                new g(54321, context).e();
                Log.d("XCIPTV_TAG", "SplashActivity - XCIPTVWebServer Started");
            }
        } catch (IOException e3) {
            Log.d("XCIPTV_TAG", "SplashActivity - XCIPTVWebServer Start Exception" + e3);
        }
        if (Methods.I("wlan0")) {
            SharedPreferences.Editor editorEdit2 = this.f12773e.edit();
            editorEdit2.putString("mac", Methods.R("wlan0"));
            editorEdit2.apply();
        } else if (Methods.I("eth0")) {
            SharedPreferences.Editor editorEdit3 = this.f12773e.edit();
            editorEdit3.putString("mac", Methods.R("eth0"));
            editorEdit3.apply();
        } else {
            SharedPreferences.Editor editorEdit4 = this.f12773e.edit();
            editorEdit4.putString("mac", "00:00:00:00:00:00");
            editorEdit4.apply();
        }
        if (this.f12773e.contains("sleep_mode")) {
            Config.I = this.f12773e.getString("sleep_mode", null);
        }
        if (this.f12773e.contains("bg_epg_update")) {
            Config.J = this.f12773e.getString("bg_epg_update", null);
        }
        if (this.f12773e.contains("time_format")) {
            Config.M = this.f12773e.getString("time_format", null);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
    }

    @Override // android.app.Activity
    public void onStart() {
        super.onStart();
        VpnStatus.addStateListener(this);
    }

    @Override // android.app.Activity
    public void onStop() {
        super.onStop();
        VpnStatus.removeStateListener(this);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            getWindow().getDecorView().setSystemUiVisibility(3846);
        }
    }

    @Override // de.blinkt.openvpn.core.VpnStatus.StateListener
    public void setConnectedVPN(String str) {
    }

    @Override // de.blinkt.openvpn.core.VpnStatus.StateListener
    public void updateState(String str, String str2, int i2, ConnectionStatus connectionStatus, Intent intent) {
        Log.d("XCIPTV_TAG", "--------------------state----------" + str);
        Log.d("XCIPTV_TAG", "updateState: logmessge : " + str2);
        Log.d("XCIPTV_TAG", "updateState: connectionStatus : " + connectionStatus);
        if (this.X) {
            this.X = false;
            if (this.f12773e.contains("ovpn_auto") && this.f12773e.getString("ovpn_auto", null).equals("on")) {
                new Handler(Looper.getMainLooper()).postDelayed(new x4(this), 5000L);
            }
        }
        runOnUiThread(new b(str));
    }
}
