package com.nathnetwork.xciptv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.method.PasswordTransformationMethod;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import c.f.a.k1;
import c.f.a.l1;
import c.f.a.m1;
import c.f.a.n1;
import c.f.a.o1;
import c.f.a.p1;
import c.f.a.q1;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;
import okhttp3.HttpUrl;
import okhttp3.internal.cache.DiskLruCache;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class LoginActivity extends Activity {
    public static Button p0;
    public static Button q0;
    public static EditText r0;
    public static EditText s0;
    public static EditText t0;
    public FrameLayout A;
    public ImageView B;
    public o C;
    public String D;
    public String E;
    public String F;
    public int G;
    public ImageView H;
    public Button K;
    public ImageView L;
    public ImageView M;
    public ImageView N;
    public ImageView O;
    public ImageView P;
    public ImageView Q;
    public ImageView R;
    public ImageView S;
    public FrameLayout T;
    public FrameLayout U;
    public TextView V;
    public ImageButton X;
    public TextView Z;
    public TextView a0;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public c.f.a.g5.b f12437b;
    public TextView b0;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public c.f.a.j5.l f12438c;
    public FrameLayout c0;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public SharedPreferences f12439d;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public ProgressDialog f12441f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public String f12442g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public String f12443h;
    public String h0;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public String f12444i;
    public String i0;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public String f12445j;
    public String k;
    public String l;
    public String m;
    public String n;
    public JSONObject n0;
    public String o;
    public String p;
    public String q;
    public String r;
    public String s;
    public String t;
    public String u;
    public String v;
    public String w;
    public JSONObject x;
    public JSONObject y;
    public JSONObject z;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public Context f12440e = this;
    public String I = HttpUrl.FRAGMENT_ENCODE_SET;
    public boolean J = false;
    public String W = "(XC)";
    public boolean Y = false;
    public boolean d0 = false;
    public boolean e0 = false;
    public boolean f0 = false;
    public String g0 = HttpUrl.FRAGMENT_ENCODE_SET;
    public String j0 = "a";
    public String k0 = "Default";
    public String l0 = HttpUrl.FRAGMENT_ENCODE_SET;
    public String m0 = HttpUrl.FRAGMENT_ENCODE_SET;
    public BroadcastReceiver o0 = new g();

    public class a implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12446b;

        public a(AlertDialog alertDialog) {
            this.f12446b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("PANEL 1 ");
            sbU.append(LoginActivity.this.W);
            LoginActivity.b(loginActivity, sbU.toString());
            LoginActivity.this.g();
            this.f12446b.dismiss();
        }
    }

    public class b implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12448b;

        public b(AlertDialog alertDialog) {
            this.f12448b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("PANEL 2 ");
            sbU.append(LoginActivity.this.W);
            LoginActivity.b(loginActivity, sbU.toString());
            LoginActivity.this.g();
            this.f12448b.dismiss();
        }
    }

    public class c implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12450b;

        public c(AlertDialog alertDialog) {
            this.f12450b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("PANEL 3 ");
            sbU.append(LoginActivity.this.W);
            LoginActivity.b(loginActivity, sbU.toString());
            LoginActivity.this.g();
            this.f12450b.dismiss();
        }
    }

    public class d implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12452b;

        public d(AlertDialog alertDialog) {
            this.f12452b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("PANEL 4 ");
            sbU.append(LoginActivity.this.W);
            LoginActivity.b(loginActivity, sbU.toString());
            LoginActivity.this.g();
            this.f12452b.dismiss();
        }
    }

    public class e implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12454b;

        public e(AlertDialog alertDialog) {
            this.f12454b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("PANEL 5 ");
            sbU.append(LoginActivity.this.W);
            LoginActivity.b(loginActivity, sbU.toString());
            LoginActivity.this.g();
            this.f12454b.dismiss();
        }
    }

    public class f implements View.OnClickListener {
        public f() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(LoginActivity.this, (Class<?>) OpenVPNActivity.class);
            LoginActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            LoginActivity.this.startActivity(intent);
        }
    }

    public class g extends BroadcastReceiver {

        public class a implements Runnable {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ Intent f12457b;

            public a(Intent intent) {
                this.f12457b = intent;
            }

            @Override // java.lang.Runnable
            public void run() {
                if (this.f12457b.hasExtra("commandText")) {
                    LoginActivity.c(LoginActivity.this, this.f12457b.getStringExtra("commandText"));
                }
            }
        }

        public g() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            LoginActivity.this.runOnUiThread(new a(intent));
        }
    }

    public class h implements View.OnClickListener {
        public h() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            LoginActivity loginActivity = LoginActivity.this;
            if (loginActivity.Y) {
                loginActivity.X.setBackgroundResource(R.drawable.show_pass);
                LoginActivity.t0.setTransformationMethod(new PasswordTransformationMethod());
                LoginActivity.this.Y = false;
            } else {
                loginActivity.X.setBackgroundResource(R.drawable.show_pass_close);
                LoginActivity.t0.setTransformationMethod(null);
                LoginActivity.this.Y = true;
            }
        }
    }

    public class i implements View.OnFocusChangeListener {
        public i() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) LoginActivity.this.X.getLayoutParams();
                LoginActivity loginActivity = LoginActivity.this;
                int i2 = loginActivity.G;
                layoutParams.height = i2 * 50;
                layoutParams.width = i2 * 50;
                loginActivity.X.setLayoutParams(layoutParams);
                return;
            }
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) LoginActivity.this.X.getLayoutParams();
            LoginActivity loginActivity2 = LoginActivity.this;
            int i3 = loginActivity2.G;
            layoutParams2.height = i3 * 35;
            layoutParams2.width = i3 * 35;
            loginActivity2.X.setLayoutParams(layoutParams2);
        }
    }

    public class j implements View.OnClickListener {
        public j() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            String string;
            if (LoginActivity.this.f12439d.getString("login_type", null).equals("activation")) {
                LoginActivity.s0.setText(LoginActivity.t0.getText().toString());
            } else if (LoginActivity.this.f12439d.getString("login_type", null).equals("mac")) {
                LoginActivity.s0.setText(LoginActivity.this.f12439d.getString("mac", null));
                LoginActivity.t0.setText(LoginActivity.this.f12439d.getString("mac", null));
            }
            if (!Methods.b0(LoginActivity.this.f12440e)) {
                Methods.l("No Internet!", LoginActivity.this.getString(R.string.please_check_internet_connection), LoginActivity.this.f12440e);
                return;
            }
            if (LoginActivity.this.f12439d.getString("login_type", null).equals("activationXOR")) {
                if (c.a.a.a.a.N(LoginActivity.t0)) {
                    LoginActivity.t0.setError(LoginActivity.this.f12440e.getString(R.string.xc_password_empty));
                    return;
                }
                SharedPreferences.Editor editorEdit = LoginActivity.this.f12439d.edit();
                editorEdit.putString("xco_activation_cod", Encrypt.c(LoginActivity.t0.getText().toString()));
                editorEdit.apply();
                editorEdit.commit();
                LoginActivity.this.new q(null).execute(new Void[0]);
                return;
            }
            if (Config.f12955b.equals("yes") && c.a.a.a.a.N(LoginActivity.r0)) {
                LoginActivity.r0.setError(LoginActivity.this.f12440e.getString(R.string.xc_server_empty));
                LoginActivity.r0.requestFocus();
                return;
            }
            if (Config.O.equals("m3u")) {
                LoginActivity.s0.setText("m3u");
                LoginActivity.t0.setText("m3u");
            }
            if (c.a.a.a.a.N(LoginActivity.s0)) {
                LoginActivity.s0.setError(LoginActivity.this.f12440e.getString(R.string.xc_server_empty));
                return;
            }
            if (c.a.a.a.a.N(LoginActivity.t0)) {
                LoginActivity.t0.setError(LoginActivity.this.f12440e.getString(R.string.xc_password_empty));
                return;
            }
            if (Config.f12955b.equals("yes")) {
                LoginActivity.this.D = LoginActivity.s0.getText().toString();
                LoginActivity.this.E = LoginActivity.t0.getText().toString();
                LoginActivity.this.F = LoginActivity.r0.getText().toString();
                StringBuilder sbU = c.a.a.a.a.u("Default ");
                sbU.append(LoginActivity.this.W);
                string = sbU.toString();
            } else {
                LoginActivity.this.D = LoginActivity.s0.getText().toString();
                LoginActivity.this.E = LoginActivity.t0.getText().toString();
                if (Config.y.contains("PANEL 1")) {
                    StringBuilder sbU2 = c.a.a.a.a.u("PANEL 1 ");
                    sbU2.append(LoginActivity.this.W);
                    string = sbU2.toString();
                    LoginActivity loginActivity = LoginActivity.this;
                    loginActivity.F = loginActivity.f12439d.getString("portal", null);
                } else if (Config.y.contains("PANEL 2")) {
                    StringBuilder sbU3 = c.a.a.a.a.u("PANEL 2 ");
                    sbU3.append(LoginActivity.this.W);
                    string = sbU3.toString();
                    LoginActivity loginActivity2 = LoginActivity.this;
                    loginActivity2.F = loginActivity2.f12439d.getString("portal2", null);
                } else if (Config.y.contains("PANEL 3")) {
                    StringBuilder sbU4 = c.a.a.a.a.u("PANEL 3 ");
                    sbU4.append(LoginActivity.this.W);
                    string = sbU4.toString();
                    LoginActivity loginActivity3 = LoginActivity.this;
                    loginActivity3.F = loginActivity3.f12439d.getString("portal3", null);
                } else if (LoginActivity.this.f12439d.contains("xciptv_profile")) {
                    string = LoginActivity.this.f12439d.getString("xciptv_profile", null);
                    Config.y = string;
                    if (LoginActivity.this.f12437b.C(string).equals("yes")) {
                        LoginActivity loginActivity4 = LoginActivity.this;
                        loginActivity4.f12438c = loginActivity4.f12437b.U(Config.y);
                        LoginActivity loginActivity5 = LoginActivity.this;
                        loginActivity5.F = Encrypt.a(loginActivity5.f12438c.f11752e);
                    } else {
                        LoginActivity loginActivity6 = LoginActivity.this;
                        loginActivity6.F = loginActivity6.f12439d.getString("portal", null);
                    }
                } else {
                    StringBuilder sbU5 = c.a.a.a.a.u("PANEL 1 ");
                    sbU5.append(LoginActivity.this.W);
                    string = sbU5.toString();
                    LoginActivity loginActivity7 = LoginActivity.this;
                    loginActivity7.F = loginActivity7.f12439d.getString("portal", null);
                }
            }
            LoginActivity.d(LoginActivity.this, string);
        }
    }

    public class k implements View.OnClickListener {
        public k() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!Methods.b0(LoginActivity.this.f12440e)) {
                Methods.l("No Internet!", LoginActivity.this.getString(R.string.please_check_internet_connection), LoginActivity.this.f12440e);
                return;
            }
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(LoginActivity.this.f12439d.getString("btn_signup", null)));
            if (intent.resolveActivity(LoginActivity.this.getPackageManager()) != null) {
                LoginActivity.this.startActivity(intent);
            }
        }
    }

    public class l implements View.OnClickListener {
        public l() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Config.f12955b.equals("no")) {
                LoginActivity.this.h();
                return;
            }
            LoginActivity loginActivity = LoginActivity.this;
            View viewInflate = LayoutInflater.from(loginActivity.f12440e).inflate(R.layout.xciptv_dialog_select_panel, (ViewGroup) null);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(loginActivity.f12440e).create();
            Button button = (Button) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.btn_xc_ld);
            Button button2 = (Button) viewInflate.findViewById(R.id.btn_ezs_ld);
            Button button3 = (Button) viewInflate.findViewById(R.id.btn_m3u_ld);
            Button button4 = (Button) viewInflate.findViewById(R.id.btn_ac_ld);
            Button button5 = (Button) viewInflate.findViewById(R.id.btn_vpn);
            loginActivity.L = (ImageView) viewInflate.findViewById(R.id.img_xc_selected);
            loginActivity.M = (ImageView) viewInflate.findViewById(R.id.img_ezs_selected);
            loginActivity.N = (ImageView) viewInflate.findViewById(R.id.img_m3u_selected);
            loginActivity.j();
            button.setOnClickListener(new n1(loginActivity, alertDialogCreate));
            button2.setOnClickListener(new o1(loginActivity, alertDialogCreate));
            button3.setOnClickListener(new p1(loginActivity, alertDialogCreate));
            button4.setOnClickListener(new k1(loginActivity, alertDialogCreate));
            button5.setOnClickListener(new l1(loginActivity));
            alertDialogCreate.show();
        }
    }

    public class m implements View.OnFocusChangeListener {
        public m() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) LoginActivity.this.K.getLayoutParams();
                LoginActivity loginActivity = LoginActivity.this;
                int i2 = loginActivity.G;
                layoutParams.height = i2 * 60;
                layoutParams.width = i2 * 60;
                loginActivity.K.setLayoutParams(layoutParams);
                return;
            }
            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) LoginActivity.this.K.getLayoutParams();
            LoginActivity loginActivity2 = LoginActivity.this;
            int i3 = loginActivity2.G;
            layoutParams2.height = i3 * 50;
            layoutParams2.width = i3 * 50;
            loginActivity2.K.setLayoutParams(layoutParams2);
        }
    }

    public class n extends AsyncTask<Void, Void, String> {
        public n(h hVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) throws Throwable {
            String strA;
            String str = LoginActivity.this.F + "/token/createtoken?userid=" + LoginActivity.this.D + "&password=" + LoginActivity.this.E;
            Log.d("Get Login URL: ", str);
            try {
                strA = new c.f.a.n5.e().a(str);
                if (strA == null) {
                    try {
                        LoginActivity.this.I = "-2";
                        return null;
                    } catch (Exception unused) {
                        LoginActivity.this.I = "-2";
                        LoginActivity.this.I = strA.replaceAll("token=", HttpUrl.FRAGMENT_ENCODE_SET);
                        return null;
                    }
                }
            } catch (Exception unused2) {
                strA = HttpUrl.FRAGMENT_ENCODE_SET;
            }
            LoginActivity.this.I = strA.replaceAll("token=", HttpUrl.FRAGMENT_ENCODE_SET);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) throws Throwable {
            super.onPostExecute(str);
            if (LoginActivity.this.f12441f.isShowing()) {
                LoginActivity.this.f12441f.dismiss();
            }
            if (LoginActivity.this.I.length() <= 3) {
                if (LoginActivity.this.f12439d.getString("login_type", null).equals("login")) {
                    Methods.l("Failed!", LoginActivity.this.getString(R.string.login_failed), LoginActivity.this.f12440e);
                    return;
                } else if (LoginActivity.this.f12439d.getString("login_type", null).equals("activation")) {
                    Methods.l("Failed!", "Invalid Activation Code!", LoginActivity.this.f12440e);
                    return;
                } else {
                    if (LoginActivity.this.f12439d.getString("login_type", null).equals("mac")) {
                        Methods.l("Failed!", "Your device is not active. Please contact support and provide MAC address.", LoginActivity.this.f12440e);
                        return;
                    }
                    return;
                }
            }
            c.a.a.a.a.L(c.a.a.a.a.u("LOGIN Success ------------------------------"), LoginActivity.this.I, "XCIPTV_TAG");
            LoginActivity.this.f12437b.u(Config.y, Encrypt.c(LoginActivity.s0.getText().toString()), Encrypt.c(LoginActivity.t0.getText().toString()), Encrypt.c(LoginActivity.this.F));
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12439d = loginActivity.f12440e.getSharedPreferences(Config.f12959f, 0);
            SharedPreferences.Editor editorEdit = LoginActivity.this.f12439d.edit();
            editorEdit.putString("token", Encrypt.c(LoginActivity.this.I));
            editorEdit.putString("xciptv_profile", Config.y);
            editorEdit.putString("whichPanel", "ezserver");
            editorEdit.apply();
            editorEdit.commit();
            LoginActivity.this.startActivity(new Intent(LoginActivity.this, (Class<?>) CategoriesActivity.class));
            LoginActivity.this.finish();
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12441f.setMessage(loginActivity.f12440e.getString(R.string.xc_please_wait));
            LoginActivity.this.f12441f.setCancelable(false);
            LoginActivity.this.f12441f.show();
        }
    }

    public class o extends BroadcastReceiver {
        public o() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Log.e("FirstReceiver", "FirstReceiver");
            if (intent.getAction().equals("finish_alert_login")) {
                LoginActivity.this.finish();
            }
        }
    }

    public class p extends AsyncTask<Void, Void, String> {
        public p(h hVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) throws Throwable {
            String str = LoginActivity.this.F + "/player_api.php?username=" + LoginActivity.this.D + "&password=" + LoginActivity.this.E;
            Log.d("XCIPTV_TAG", str);
            String strA = new c.f.a.n5.e().a(str);
            if (strA == null) {
                LoginActivity.this.n = "0";
                return "0";
            }
            try {
                LoginActivity.this.x = new JSONObject(strA);
                LoginActivity.this.y = new JSONObject(LoginActivity.this.x.getString("user_info"));
                LoginActivity.this.n = LoginActivity.this.y.getString("auth");
                LoginActivity.this.f12443h = LoginActivity.this.y.getString("status");
                if (LoginActivity.this.n.equals(DiskLruCache.VERSION_1) && LoginActivity.this.f12443h.equals("Active")) {
                    LoginActivity.this.z = new JSONObject(LoginActivity.this.x.getString("server_info"));
                    LoginActivity.this.f12442g = LoginActivity.this.y.getString("message");
                    LoginActivity.this.f12443h = LoginActivity.this.y.getString("status");
                    LoginActivity.this.f12444i = LoginActivity.this.y.getString("exp_date");
                    LoginActivity.this.f12445j = LoginActivity.this.y.getString("is_trial");
                    LoginActivity.this.k = LoginActivity.this.y.getString("active_cons");
                    LoginActivity.this.l = LoginActivity.this.y.getString("created_at");
                    LoginActivity.this.m = LoginActivity.this.y.getString("max_connections");
                    LoginActivity.this.o = LoginActivity.this.z.getString("url");
                    LoginActivity.this.p = LoginActivity.this.z.getString("port");
                    LoginActivity.this.q = LoginActivity.this.z.getString("https_port");
                    LoginActivity.this.r = LoginActivity.this.z.getString("server_protocol");
                    LoginActivity.this.s = LoginActivity.this.z.getString("rtmp_port");
                    LoginActivity.this.t = LoginActivity.this.z.getString("timezone");
                    LoginActivity.this.u = LoginActivity.this.z.getString("timestamp_now");
                    LoginActivity.this.v = LoginActivity.this.z.getString("time_now");
                }
                return null;
            } catch (JSONException unused) {
                LoginActivity.this.n = "0";
                return "0";
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) throws Throwable {
            super.onPostExecute(str);
            if (LoginActivity.this.f12441f.isShowing()) {
                LoginActivity.this.f12441f.dismiss();
            }
            if (!LoginActivity.this.n.equals(DiskLruCache.VERSION_1)) {
                if (LoginActivity.this.f12439d.getString("login_type", null).equals("login")) {
                    Methods.l("Failed!", LoginActivity.this.getString(R.string.login_failed), LoginActivity.this.f12440e);
                    return;
                } else if (LoginActivity.this.f12439d.getString("login_type", null).equals("activation")) {
                    Methods.l("Failed!", "Invalid Activation Code!", LoginActivity.this.f12440e);
                    return;
                } else {
                    if (LoginActivity.this.f12439d.getString("login_type", null).equals("mac")) {
                        Methods.l("Failed!", "Your device is not active. Please contact support and provide MAC address.", LoginActivity.this.f12440e);
                        return;
                    }
                    return;
                }
            }
            if (!LoginActivity.this.f12443h.equals("Active")) {
                Methods.l("Expired!", LoginActivity.this.getString(R.string.account_expired), LoginActivity.this.f12440e);
                return;
            }
            LoginActivity.this.f12437b.u(Config.y, Encrypt.c(LoginActivity.s0.getText().toString()), Encrypt.c(LoginActivity.t0.getText().toString()), Encrypt.c(LoginActivity.this.F));
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12439d = loginActivity.f12440e.getSharedPreferences(Config.f12959f, 0);
            SharedPreferences.Editor editorEdit = LoginActivity.this.f12439d.edit();
            editorEdit.putString("message", LoginActivity.this.f12442g);
            editorEdit.putString("status_acc", LoginActivity.this.f12443h);
            editorEdit.putString("exp_date", LoginActivity.this.f12444i);
            editorEdit.putString("is_trial", LoginActivity.this.f12445j);
            editorEdit.putString("active_cons", LoginActivity.this.k);
            editorEdit.putString("created_at", LoginActivity.this.l);
            editorEdit.putString("max_connections", LoginActivity.this.m);
            editorEdit.putString("timezone", LoginActivity.this.t);
            editorEdit.putString("message", LoginActivity.this.f12442g);
            editorEdit.putString("is_trial", LoginActivity.this.f12445j);
            editorEdit.putString("max_connections", LoginActivity.this.m);
            editorEdit.putString("exp_date", LoginActivity.this.f12444i);
            editorEdit.putString("status_acc", LoginActivity.this.f12443h);
            editorEdit.putString("xciptv_profile", Config.y);
            editorEdit.putString("whichPanel", "xtreamcodes");
            editorEdit.apply();
            editorEdit.commit();
            LoginActivity.this.startActivity(new Intent(LoginActivity.this, (Class<?>) SplashActivity.class));
            LoginActivity.this.finish();
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12441f.setMessage(loginActivity.f12440e.getString(R.string.xc_please_wait));
            LoginActivity.this.f12441f.setCancelable(false);
            LoginActivity.this.f12441f.show();
        }
    }

    public class q extends AsyncTask<Void, Void, Void> {
        public q() {
        }

        /* JADX WARN: Code duplicated, block: B:101:0x0229 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:117:0x0338 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:126:0x0104 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:128:0x01c4 A[EDGE_INSN: B:128:0x01c4->B:29:0x01c4 BREAK  A[LOOP:2: B:110:0x01a9->B:28:0x01af], SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:133:? A[RETURN, SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:16:0x00ff  */
        /* JADX WARN: Code duplicated, block: B:18:0x0103  */
        /* JADX WARN: Code duplicated, block: B:24:0x019a  */
        /* JADX WARN: Code duplicated, block: B:25:0x019f A[Catch: all -> 0x01d7, IOException -> 0x01df, TRY_ENTER, TRY_LEAVE, TryCatch #13 {IOException -> 0x01df, all -> 0x01d7, blocks: (B:22:0x016a, B:25:0x019f), top: B:120:0x016a }] */
        /* JADX WARN: Code duplicated, block: B:28:0x01af A[Catch: IOException -> 0x01e1, all -> 0x032f, LOOP:2: B:110:0x01a9->B:28:0x01af, LOOP_END, TryCatch #5 {IOException -> 0x01e1, blocks: (B:26:0x01a9, B:28:0x01af, B:29:0x01c4, B:31:0x01ca, B:32:0x01cf), top: B:110:0x01a9 }] */
        /* JADX WARN: Code duplicated, block: B:31:0x01ca A[Catch: IOException -> 0x01e1, all -> 0x032f, TryCatch #5 {IOException -> 0x01e1, blocks: (B:26:0x01a9, B:28:0x01af, B:29:0x01c4, B:31:0x01ca, B:32:0x01cf), top: B:110:0x01a9 }] */
        /* JADX WARN: Code duplicated, block: B:43:0x01e8  */
        /* JADX WARN: Code duplicated, block: B:52:0x0203 A[LOOP:1: B:50:0x01fd->B:52:0x0203, LOOP_END] */
        /* JADX WARN: Code duplicated, block: B:57:0x0243 A[Catch: JSONException -> 0x0273, TryCatch #0 {JSONException -> 0x0273, blocks: (B:55:0x0229, B:57:0x0243, B:58:0x0251, B:60:0x025d, B:61:0x026b), top: B:101:0x0229 }] */
        /* JADX WARN: Code duplicated, block: B:58:0x0251 A[Catch: JSONException -> 0x0273, TryCatch #0 {JSONException -> 0x0273, blocks: (B:55:0x0229, B:57:0x0243, B:58:0x0251, B:60:0x025d, B:61:0x026b), top: B:101:0x0229 }] */
        /* JADX WARN: Code duplicated, block: B:60:0x025d A[Catch: JSONException -> 0x0273, TryCatch #0 {JSONException -> 0x0273, blocks: (B:55:0x0229, B:57:0x0243, B:58:0x0251, B:60:0x025d, B:61:0x026b), top: B:101:0x0229 }] */
        /* JADX WARN: Code duplicated, block: B:61:0x026b A[Catch: JSONException -> 0x0273, TRY_LEAVE, TryCatch #0 {JSONException -> 0x0273, blocks: (B:55:0x0229, B:57:0x0243, B:58:0x0251, B:60:0x025d, B:61:0x026b), top: B:101:0x0229 }] */
        /* JADX WARN: Code duplicated, block: B:67:0x027b  */
        /* JADX WARN: Code duplicated, block: B:69:0x0289  */
        /* JADX WARN: Code duplicated, block: B:72:0x02c4 A[Catch: JSONException -> 0x02da, TryCatch #7 {JSONException -> 0x02da, blocks: (B:70:0x0294, B:72:0x02c4, B:75:0x02cf, B:76:0x02d4), top: B:115:0x0294 }] */
        /* JADX WARN: Code duplicated, block: B:76:0x02d4 A[Catch: JSONException -> 0x02da, TRY_LEAVE, TryCatch #7 {JSONException -> 0x02da, blocks: (B:70:0x0294, B:72:0x02c4, B:75:0x02cf, B:76:0x02d4), top: B:115:0x0294 }] */
        /* JADX WARN: Code duplicated, block: B:79:0x02e0  */
        /* JADX WARN: Code duplicated, block: B:81:0x02eb  */
        /* JADX WARN: Code duplicated, block: B:90:0x0333  */
        /* JADX WARN: Instruction removed from duplicated block: B:28:0x01af, please report this as an issue */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) throws Throwable {
            byte[] bytes;
            byte[] bytes2;
            int length;
            char[] cArr;
            int i2;
            int i3;
            int i4;
            HttpURLConnection httpURLConnection;
            BufferedReader bufferedReader;
            BufferedReader bufferedReader2;
            String string;
            String str;
            StringBuilder sb;
            int i5;
            String string2;
            String str2;
            InputStream inputStream;
            StringBuffer stringBuffer;
            String line;
            String string3 = LoginActivity.this.f12439d.getString("activation_url", null);
            JSONObject jSONObject = new JSONObject();
            String strA = Encrypt.a(LoginActivity.this.f12439d.getString("xco_activation_cod", null));
            try {
                try {
                    try {
                        if (LoginActivity.this.j0.equals("a")) {
                            jSONObject.put("mode", "active");
                            jSONObject.put("code", strA);
                            jSONObject.put("mac", LoginActivity.this.f12439d.getString("mac", null));
                            jSONObject.put("sn", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("chipid", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("model", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("firmware_ver", HttpUrl.FRAGMENT_ENCODE_SET);
                        } else {
                            if (!LoginActivity.this.j0.equals("c")) {
                                if (LoginActivity.this.j0.equals("l")) {
                                    jSONObject.put("mode", "channel");
                                    jSONObject.put("code", strA);
                                    jSONObject.put("mac", LoginActivity.this.f12439d.getString("mac", null));
                                    jSONObject.put("sn", HttpUrl.FRAGMENT_ENCODE_SET);
                                    jSONObject.put("chipid", HttpUrl.FRAGMENT_ENCODE_SET);
                                    jSONObject.put("model", HttpUrl.FRAGMENT_ENCODE_SET);
                                    jSONObject.put("firmware_ver", HttpUrl.FRAGMENT_ENCODE_SET);
                                    jSONObject.put("cat_id", LoginActivity.this.i0);
                                    jSONObject.put("from", "0");
                                    jSONObject.put("lenght", DiskLruCache.VERSION_1);
                                }
                                String strValueOf = String.valueOf(jSONObject);
                                String str3 = Config.f12961h;
                                bytes = strValueOf.getBytes();
                                bytes2 = str3.getBytes();
                                length = bytes2.length;
                                cArr = new char[bytes.length];
                                i3 = 0;
                                i4 = 0;
                                for (byte b2 : bytes) {
                                    if (i3 == length) {
                                        i3 = 0;
                                    }
                                    cArr[i4] = (char) (b2 ^ bytes2[i3]);
                                    i3++;
                                    i4++;
                                }
                                String strK = c.a.a.a.a.k("json=", new String(Base64.encode(new String(cArr).getBytes(), 2)).replaceAll("\\+", "!").replaceAll("/", ")").replaceAll("=", "("));
                                URL url = new URL(string3);
                                Log.d("XCIPTV_TAG", "WebServiceAdapterPost" + String.valueOf(url));
                                httpURLConnection = (HttpURLConnection) url.openConnection();
                                httpURLConnection.setRequestMethod("POST");
                                httpURLConnection.setReadTimeout(35000);
                                httpURLConnection.setConnectTimeout(40000);
                                httpURLConnection.setDoOutput(true);
                                OutputStream outputStream = httpURLConnection.getOutputStream();
                                outputStream.write(strK.getBytes());
                                outputStream.flush();
                                outputStream.close();
                                inputStream = httpURLConnection.getInputStream();
                                stringBuffer = new StringBuffer();
                                if (inputStream == null) {
                                    httpURLConnection.disconnect();
                                    string = null;
                                } else {
                                    bufferedReader2 = new BufferedReader(new InputStreamReader(inputStream));
                                    while (true) {
                                        try {
                                            try {
                                                line = bufferedReader2.readLine();
                                                if (line != null) {
                                                    break;
                                                }
                                                stringBuffer.append(line + "\n");
                                            } catch (IOException unused) {
                                                Log.d("XCIPTV_TAG", "---------WebServicesAdapter IOException-----------");
                                                if (httpURLConnection != null) {
                                                    httpURLConnection.disconnect();
                                                }
                                                string = null;
                                                if (bufferedReader2 != null) {
                                                }
                                                str = Config.f12961h;
                                                sb = new StringBuilder();
                                                for (i5 = 0; i5 < string.length(); i5++) {
                                                    sb.append((char) (string.charAt(i5) ^ str.charAt(i5 % str.length())));
                                                }
                                                string2 = sb.toString();
                                                if (!LoginActivity.this.j0.equals("a")) {
                                                    if (LoginActivity.this.j0.equals("c")) {
                                                        String strReplaceAll = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                                                        try {
                                                            LoginActivity.this.n0 = null;
                                                            LoginActivity.this.n0 = new JSONObject(strReplaceAll);
                                                            LoginActivity.this.h0 = LoginActivity.this.n0.getString("name");
                                                            LoginActivity.this.i0 = LoginActivity.this.n0.getString("id");
                                                            if (LoginActivity.this.h0 != null) {
                                                                LoginActivity.this.e0 = false;
                                                            } else {
                                                                LoginActivity.this.e0 = false;
                                                            }
                                                            return null;
                                                        } catch (JSONException unused2) {
                                                            LoginActivity.this.e0 = false;
                                                            return null;
                                                        }
                                                    }
                                                    if (LoginActivity.this.j0.equals("l")) {
                                                        return null;
                                                    }
                                                    String strReplaceAll2 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                                                    try {
                                                        LoginActivity.this.n0 = null;
                                                        LoginActivity.this.n0 = new JSONObject(strReplaceAll2);
                                                        String[] strArrSplit = LoginActivity.this.n0.getString("url").split("live")[1].split("/");
                                                        LoginActivity.this.l0 = strArrSplit[1];
                                                        LoginActivity.this.m0 = strArrSplit[2];
                                                        LoginActivity.this.f0 = true;
                                                        return null;
                                                    } catch (JSONException unused3) {
                                                        LoginActivity.this.f0 = false;
                                                        return null;
                                                    }
                                                }
                                                try {
                                                    LoginActivity.this.n0 = null;
                                                    LoginActivity.this.n0 = new JSONObject(string2);
                                                    if (LoginActivity.this.n0.has("status")) {
                                                        LoginActivity.this.g0 = LoginActivity.this.n0.getString("status");
                                                    } else if (LoginActivity.this.n0.has("statrs")) {
                                                        LoginActivity.this.g0 = LoginActivity.this.n0.getString("statrs");
                                                    } else {
                                                        str2 = "error";
                                                        try {
                                                            LoginActivity.this.g0 = str2;
                                                        } catch (JSONException unused4) {
                                                            LoginActivity.this.g0 = str2;
                                                            return null;
                                                        }
                                                    }
                                                    return null;
                                                } catch (JSONException unused5) {
                                                    str2 = "error";
                                                }
                                            }
                                        } catch (Throwable th) {
                                            th = th;
                                            bufferedReader = bufferedReader2;
                                            if (httpURLConnection != null) {
                                                httpURLConnection.disconnect();
                                            }
                                            if (bufferedReader != null) {
                                                try {
                                                    bufferedReader.close();
                                                } catch (IOException unused6) {
                                                    Log.d("------", "final IOException e");
                                                }
                                            }
                                            throw th;
                                        }
                                    }
                                    if (stringBuffer.length() == 0) {
                                        Log.d("------", "buffer.length() == 0");
                                    }
                                    string = stringBuffer.toString();
                                    httpURLConnection.disconnect();
                                    try {
                                        bufferedReader2.close();
                                    } catch (IOException unused7) {
                                        Log.d("------", "final IOException e");
                                    }
                                }
                                str = Config.f12961h;
                                sb = new StringBuilder();
                                while (i5 < string.length()) {
                                    sb.append((char) (string.charAt(i5) ^ str.charAt(i5 % str.length())));
                                }
                                string2 = sb.toString();
                                if (!LoginActivity.this.j0.equals("a")) {
                                    LoginActivity.this.n0 = null;
                                    LoginActivity.this.n0 = new JSONObject(string2);
                                    if (LoginActivity.this.n0.has("status")) {
                                        LoginActivity.this.g0 = LoginActivity.this.n0.getString("status");
                                    } else if (LoginActivity.this.n0.has("statrs")) {
                                        LoginActivity.this.g0 = LoginActivity.this.n0.getString("statrs");
                                    } else {
                                        str2 = "error";
                                        LoginActivity.this.g0 = str2;
                                    }
                                    return null;
                                }
                                if (LoginActivity.this.j0.equals("c")) {
                                    String strReplaceAll3 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                                    LoginActivity.this.n0 = null;
                                    LoginActivity.this.n0 = new JSONObject(strReplaceAll3);
                                    LoginActivity.this.h0 = LoginActivity.this.n0.getString("name");
                                    LoginActivity.this.i0 = LoginActivity.this.n0.getString("id");
                                    if (LoginActivity.this.h0 != null || LoginActivity.this.h0.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                                        LoginActivity.this.e0 = false;
                                    } else {
                                        LoginActivity.this.e0 = true;
                                    }
                                    return null;
                                }
                                if (LoginActivity.this.j0.equals("l")) {
                                    return null;
                                }
                                String strReplaceAll4 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                                LoginActivity.this.n0 = null;
                                LoginActivity.this.n0 = new JSONObject(strReplaceAll4);
                                String[] strArrSplit2 = LoginActivity.this.n0.getString("url").split("live")[1].split("/");
                                LoginActivity.this.l0 = strArrSplit2[1];
                                LoginActivity.this.m0 = strArrSplit2[2];
                                LoginActivity.this.f0 = true;
                                return null;
                            }
                            jSONObject.put("mode", "category");
                            jSONObject.put("code", strA);
                            jSONObject.put("mac", LoginActivity.this.f12439d.getString("mac", null));
                            jSONObject.put("sn", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("chipid", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("model", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("firmware_ver", HttpUrl.FRAGMENT_ENCODE_SET);
                            jSONObject.put("cat_type", "live");
                        }
                        httpURLConnection.setRequestMethod("POST");
                        httpURLConnection.setReadTimeout(35000);
                        httpURLConnection.setConnectTimeout(40000);
                        httpURLConnection.setDoOutput(true);
                        OutputStream outputStream2 = httpURLConnection.getOutputStream();
                        outputStream2.write(strK.getBytes());
                        outputStream2.flush();
                        outputStream2.close();
                        inputStream = httpURLConnection.getInputStream();
                        stringBuffer = new StringBuffer();
                        if (inputStream == null) {
                            httpURLConnection.disconnect();
                            string = null;
                        } else {
                            bufferedReader2 = new BufferedReader(new InputStreamReader(inputStream));
                            while (true) {
                                line = bufferedReader2.readLine();
                                if (line != null) {
                                    break;
                                    break;
                                }
                                stringBuffer.append(line + "\n");
                            }
                            if (stringBuffer.length() == 0) {
                                Log.d("------", "buffer.length() == 0");
                            }
                            string = stringBuffer.toString();
                            httpURLConnection.disconnect();
                            bufferedReader2.close();
                        }
                    } catch (IOException unused8) {
                        bufferedReader2 = null;
                        Log.d("XCIPTV_TAG", "---------WebServicesAdapter IOException-----------");
                        if (httpURLConnection != null) {
                            httpURLConnection.disconnect();
                        }
                        string = null;
                        if (bufferedReader2 != null) {
                            bufferedReader2.close();
                        }
                        str = Config.f12961h;
                        sb = new StringBuilder();
                        while (i5 < string.length()) {
                            sb.append((char) (string.charAt(i5) ^ str.charAt(i5 % str.length())));
                        }
                        string2 = sb.toString();
                        if (!LoginActivity.this.j0.equals("a")) {
                            LoginActivity.this.n0 = null;
                            LoginActivity.this.n0 = new JSONObject(string2);
                            if (LoginActivity.this.n0.has("status")) {
                                LoginActivity.this.g0 = LoginActivity.this.n0.getString("status");
                            } else if (LoginActivity.this.n0.has("statrs")) {
                                LoginActivity.this.g0 = LoginActivity.this.n0.getString("statrs");
                            } else {
                                str2 = "error";
                                LoginActivity.this.g0 = str2;
                            }
                            return null;
                        }
                        if (LoginActivity.this.j0.equals("c")) {
                            String strReplaceAll5 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                            LoginActivity.this.n0 = null;
                            LoginActivity.this.n0 = new JSONObject(strReplaceAll5);
                            LoginActivity.this.h0 = LoginActivity.this.n0.getString("name");
                            LoginActivity.this.i0 = LoginActivity.this.n0.getString("id");
                            if (LoginActivity.this.h0 != null) {
                                LoginActivity.this.e0 = false;
                            } else {
                                LoginActivity.this.e0 = false;
                            }
                            return null;
                        }
                        if (LoginActivity.this.j0.equals("l")) {
                            return null;
                        }
                        String strReplaceAll6 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                        LoginActivity.this.n0 = null;
                        LoginActivity.this.n0 = new JSONObject(strReplaceAll6);
                        String[] strArrSplit3 = LoginActivity.this.n0.getString("url").split("live")[1].split("/");
                        LoginActivity.this.l0 = strArrSplit3[1];
                        LoginActivity.this.m0 = strArrSplit3[2];
                        LoginActivity.this.f0 = true;
                        return null;
                    } catch (Throwable th2) {
                        th = th2;
                        bufferedReader = null;
                        if (httpURLConnection != null) {
                            httpURLConnection.disconnect();
                        }
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }
                        throw th;
                    }
                    URL url2 = new URL(string3);
                    Log.d("XCIPTV_TAG", "WebServiceAdapterPost" + String.valueOf(url2));
                    httpURLConnection = (HttpURLConnection) url2.openConnection();
                } catch (IOException unused9) {
                    httpURLConnection = null;
                } catch (Throwable th3) {
                    th = th3;
                    httpURLConnection = null;
                }
            } catch (JSONException unused10) {
            }
            String strValueOf2 = String.valueOf(jSONObject);
            String str4 = Config.f12961h;
            bytes = strValueOf2.getBytes();
            bytes2 = str4.getBytes();
            length = bytes2.length;
            cArr = new char[bytes.length];
            i3 = 0;
            i4 = 0;
            while (i2 < r6) {
                if (i3 == length) {
                    i3 = 0;
                }
                cArr[i4] = (char) (b2 ^ bytes2[i3]);
                i3++;
                i4++;
            }
            String strK2 = c.a.a.a.a.k("json=", new String(Base64.encode(new String(cArr).getBytes(), 2)).replaceAll("\\+", "!").replaceAll("/", ")").replaceAll("=", "("));
            str = Config.f12961h;
            sb = new StringBuilder();
            while (i5 < string.length()) {
                sb.append((char) (string.charAt(i5) ^ str.charAt(i5 % str.length())));
            }
            string2 = sb.toString();
            if (!LoginActivity.this.j0.equals("a")) {
                LoginActivity.this.n0 = null;
                LoginActivity.this.n0 = new JSONObject(string2);
                if (LoginActivity.this.n0.has("status")) {
                    LoginActivity.this.g0 = LoginActivity.this.n0.getString("status");
                } else if (LoginActivity.this.n0.has("statrs")) {
                    LoginActivity.this.g0 = LoginActivity.this.n0.getString("statrs");
                } else {
                    str2 = "error";
                    LoginActivity.this.g0 = str2;
                }
                return null;
            }
            if (LoginActivity.this.j0.equals("c")) {
                String strReplaceAll7 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
                LoginActivity.this.n0 = null;
                LoginActivity.this.n0 = new JSONObject(strReplaceAll7);
                LoginActivity.this.h0 = LoginActivity.this.n0.getString("name");
                LoginActivity.this.i0 = LoginActivity.this.n0.getString("id");
                if (LoginActivity.this.h0 != null) {
                    LoginActivity.this.e0 = false;
                } else {
                    LoginActivity.this.e0 = false;
                }
                return null;
            }
            if (LoginActivity.this.j0.equals("l")) {
                return null;
            }
            String strReplaceAll8 = string2.split(",\\{")[0].replaceAll("\\[", HttpUrl.FRAGMENT_ENCODE_SET);
            LoginActivity.this.n0 = null;
            LoginActivity.this.n0 = new JSONObject(strReplaceAll8);
            String[] strArrSplit4 = LoginActivity.this.n0.getString("url").split("live")[1].split("/");
            LoginActivity.this.l0 = strArrSplit4[1];
            LoginActivity.this.m0 = strArrSplit4[2];
            LoginActivity.this.f0 = true;
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r9) {
            super.onPostExecute(r9);
            if (LoginActivity.this.j0.equals("a")) {
                if (LoginActivity.this.g0.toLowerCase().equals("active")) {
                    LoginActivity loginActivity = LoginActivity.this;
                    loginActivity.d0 = true;
                    loginActivity.j0 = "c";
                } else if (LoginActivity.this.g0.equals("100")) {
                    Log.d("XCIPTV_TAG", "The Code is active for the first time./ The Code is active.");
                    LoginActivity loginActivity2 = LoginActivity.this;
                    loginActivity2.d0 = true;
                    loginActivity2.j0 = "c";
                } else if (LoginActivity.this.g0.equals("102")) {
                    Methods.l("Invalid Code!", "This Code is Suspended.", LoginActivity.this.f12440e);
                    LoginActivity loginActivity3 = LoginActivity.this;
                    loginActivity3.d0 = false;
                    loginActivity3.j0 = "a";
                } else if (LoginActivity.this.g0.equals("103")) {
                    Methods.l("Invalid Code!", "This Code Not Found.", LoginActivity.this.f12440e);
                    LoginActivity loginActivity4 = LoginActivity.this;
                    loginActivity4.d0 = false;
                    loginActivity4.j0 = "a";
                } else if (LoginActivity.this.g0.equals("104")) {
                    Methods.l("Invalid Code!", "This Code is Expired.", LoginActivity.this.f12440e);
                    LoginActivity loginActivity5 = LoginActivity.this;
                    loginActivity5.d0 = false;
                    loginActivity5.j0 = "a";
                } else if (LoginActivity.this.g0.equals("error")) {
                    Methods.l("Error!", "Unable to Activate. Please contact support.", LoginActivity.this.f12440e);
                    LoginActivity loginActivity6 = LoginActivity.this;
                    loginActivity6.d0 = false;
                    loginActivity6.j0 = "a";
                } else {
                    Log.d("XCIPTV_TAG", LoginActivity.this.g0);
                    LoginActivity loginActivity7 = LoginActivity.this;
                    Methods.l("Error!", loginActivity7.g0, loginActivity7.f12440e);
                    LoginActivity loginActivity8 = LoginActivity.this;
                    loginActivity8.d0 = false;
                    loginActivity8.j0 = "a";
                }
                LoginActivity loginActivity9 = LoginActivity.this;
                if (loginActivity9.d0) {
                    loginActivity9.d0 = false;
                    loginActivity9.j0 = "c";
                    loginActivity9.new q().execute(new Void[0]);
                    return;
                } else {
                    Methods.l("Error!", "Unable to Activate. Please contact support.", loginActivity9.f12440e);
                    if (LoginActivity.this.f12441f.isShowing()) {
                        LoginActivity.this.f12441f.dismiss();
                        return;
                    }
                    return;
                }
            }
            if (LoginActivity.this.j0.equals("c")) {
                LoginActivity loginActivity10 = LoginActivity.this;
                if (loginActivity10.e0) {
                    loginActivity10.e0 = false;
                    loginActivity10.j0 = "l";
                    loginActivity10.new q().execute(new Void[0]);
                    return;
                } else {
                    if (loginActivity10.f12441f.isShowing()) {
                        LoginActivity.this.f12441f.dismiss();
                    }
                    LoginActivity loginActivity11 = LoginActivity.this;
                    loginActivity11.f("Activation Failed! Please contact support.", loginActivity11.f12440e);
                    return;
                }
            }
            if (LoginActivity.this.j0.equals("l")) {
                LoginActivity loginActivity12 = LoginActivity.this;
                if (loginActivity12.f0) {
                    LoginActivity.s0.setText(loginActivity12.l0);
                    LoginActivity.t0.setText(LoginActivity.this.m0);
                    LoginActivity loginActivity13 = LoginActivity.this;
                    loginActivity13.D = loginActivity13.l0;
                    loginActivity13.E = loginActivity13.m0;
                    if (Config.y.contains("PANEL 1")) {
                        LoginActivity loginActivity14 = LoginActivity.this;
                        StringBuilder sbU = c.a.a.a.a.u("PANEL 1 ");
                        sbU.append(LoginActivity.this.W);
                        loginActivity14.k0 = sbU.toString();
                        LoginActivity loginActivity15 = LoginActivity.this;
                        loginActivity15.F = loginActivity15.f12439d.getString("portal", null);
                    } else if (Config.y.contains("PANEL 2")) {
                        LoginActivity loginActivity16 = LoginActivity.this;
                        StringBuilder sbU2 = c.a.a.a.a.u("PANEL 2 ");
                        sbU2.append(LoginActivity.this.W);
                        loginActivity16.k0 = sbU2.toString();
                        LoginActivity loginActivity17 = LoginActivity.this;
                        loginActivity17.F = loginActivity17.f12439d.getString("portal2", null);
                    } else if (Config.y.contains("PANEL 3")) {
                        LoginActivity loginActivity18 = LoginActivity.this;
                        StringBuilder sbU3 = c.a.a.a.a.u("PANEL 3 ");
                        sbU3.append(LoginActivity.this.W);
                        loginActivity18.k0 = sbU3.toString();
                        LoginActivity loginActivity19 = LoginActivity.this;
                        loginActivity19.F = loginActivity19.f12439d.getString("portal3", null);
                    } else if (LoginActivity.this.f12439d.contains("xciptv_profile")) {
                        String string = LoginActivity.this.f12439d.getString("xciptv_profile", null);
                        Config.y = string;
                        LoginActivity loginActivity20 = LoginActivity.this;
                        loginActivity20.k0 = string;
                        if (loginActivity20.f12437b.C(string).equals("yes")) {
                            LoginActivity loginActivity21 = LoginActivity.this;
                            loginActivity21.f12438c = loginActivity21.f12437b.U(Config.y);
                            LoginActivity loginActivity22 = LoginActivity.this;
                            loginActivity22.F = Encrypt.a(loginActivity22.f12438c.f11752e);
                        } else {
                            LoginActivity loginActivity23 = LoginActivity.this;
                            loginActivity23.F = loginActivity23.f12439d.getString("portal", null);
                        }
                    } else {
                        LoginActivity loginActivity24 = LoginActivity.this;
                        StringBuilder sbU4 = c.a.a.a.a.u("PANEL 1 ");
                        sbU4.append(LoginActivity.this.W);
                        loginActivity24.k0 = sbU4.toString();
                        LoginActivity loginActivity25 = LoginActivity.this;
                        loginActivity25.F = loginActivity25.f12439d.getString("portal", null);
                    }
                    new Handler().postDelayed(new q1(this), 8000L);
                }
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            if (LoginActivity.this.f12441f.isShowing()) {
                return;
            }
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12441f.setMessage(loginActivity.f12440e.getString(R.string.xc_please_wait));
            LoginActivity.this.f12441f.setCancelable(false);
            LoginActivity.this.f12441f.show();
        }

        public q(h hVar) {
        }
    }

    public class r extends AsyncTask<Void, Void, Void> {
        public r(h hVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            String string = LoginActivity.r0.getText().toString();
            Log.d("XCIPTV_TAG", string);
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(string).openConnection();
                httpURLConnection.setRequestProperty("User-Agent", "Android Application:" + Config.f12962i);
                httpURLConnection.setRequestProperty("Connection", "close");
                httpURLConnection.setConnectTimeout(30000);
                httpURLConnection.connect();
                if (httpURLConnection.getResponseCode() != 200) {
                    return null;
                }
                Log.d("XCIPTV_TAG", "LoginActivity - getResponseCode == 200");
                LoginActivity.this.J = false;
                return null;
            } catch (FileNotFoundException unused) {
                LoginActivity.this.J = true;
                return null;
            } catch (MalformedURLException unused2) {
                LoginActivity.this.J = true;
                return null;
            } catch (IOException unused3) {
                LoginActivity.this.J = true;
                return null;
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r5) throws Throwable {
            super.onPostExecute(r5);
            if (LoginActivity.this.f12441f.isShowing()) {
                LoginActivity.this.f12441f.dismiss();
            }
            LoginActivity loginActivity = LoginActivity.this;
            if (loginActivity.J) {
                Methods.l("M3U Failed", loginActivity.getString(R.string.unable_to_open_m3u_url), LoginActivity.this.f12440e);
                return;
            }
            SharedPreferences.Editor editorEdit = loginActivity.f12439d.edit();
            editorEdit.putString("xciptv_profile", Config.y);
            editorEdit.putString("whichPanel", "m3u");
            editorEdit.apply();
            editorEdit.commit();
            LoginActivity.this.f12437b.u(Config.y, Encrypt.c(LoginActivity.s0.getText().toString()), Encrypt.c(LoginActivity.t0.getText().toString()), Encrypt.c(LoginActivity.r0.getText().toString()));
            LoginActivity.this.startActivity(new Intent(LoginActivity.this, (Class<?>) CategoriesActivity.class));
            LoginActivity.this.finish();
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            LoginActivity loginActivity = LoginActivity.this;
            loginActivity.f12441f.setMessage(loginActivity.f12440e.getString(R.string.xc_please_wait));
            LoginActivity.this.f12441f.setCancelable(false);
            LoginActivity.this.f12441f.show();
        }
    }

    public static void a(LoginActivity loginActivity, String str) {
        if (loginActivity == null) {
            throw null;
        }
        r0.setText(HttpUrl.FRAGMENT_ENCODE_SET);
        s0.setText(HttpUrl.FRAGMENT_ENCODE_SET);
        t0.setText(HttpUrl.FRAGMENT_ENCODE_SET);
        Config.O = str;
        c.a.a.a.a.C(loginActivity.f12439d, "whichPanel", str);
    }

    public static void b(LoginActivity loginActivity, String str) {
        SharedPreferences sharedPreferences = loginActivity.f12440e.getSharedPreferences(Config.f12959f, 0);
        loginActivity.f12439d = sharedPreferences;
        c.a.a.a.a.C(sharedPreferences, "xciptv_profile", str);
        Config.y = str;
    }

    public static void c(LoginActivity loginActivity, String str) {
        if (loginActivity == null) {
            throw null;
        }
        if (r0.isFocused()) {
            r0.setText(str);
            s0.requestFocus();
        } else if (s0.isFocused()) {
            s0.setText(str);
            t0.requestFocus();
        } else if (t0.isFocused()) {
            t0.setText(str);
            p0.requestFocus();
        }
    }

    public static void d(LoginActivity loginActivity, String str) {
        SharedPreferences.Editor editorEdit = loginActivity.f12439d.edit();
        if (loginActivity.f12439d.contains("tvvodseries_dl_time")) {
            editorEdit.remove("tvvodseries_dl_time").commit();
        }
        editorEdit.apply();
        editorEdit.commit();
        loginActivity.f12437b.I();
        if (loginActivity.f12439d.contains("whichPanel")) {
            Config.O = loginActivity.f12439d.getString("whichPanel", null);
        }
        if (Config.O.equals("xtreamcodes")) {
            loginActivity.new p(null).execute(new Void[0]);
        } else if (Config.O.equals("ezserver")) {
            loginActivity.new n(null).execute(new Void[0]);
        } else if (Config.O.equals("m3u")) {
            loginActivity.new r(null).execute(new Void[0]);
        } else {
            loginActivity.new p(null).execute(new Void[0]);
        }
        Config.y = str;
        editorEdit.putString("xciptv_profile", str);
        editorEdit.apply();
        editorEdit.commit();
    }

    public void f(String str, Context context) {
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(context).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText("OK");
        button.setOnClickListener(new m1(this, alertDialogCreate));
        alertDialogCreate.show();
    }

    public final void g() {
        if (!this.f12439d.contains("xciptv_profile")) {
            if (Config.f12955b.equals("no")) {
                StringBuilder sbU = c.a.a.a.a.u("PANEL 1 ");
                sbU.append(this.W);
                Config.y = sbU.toString();
                SharedPreferences.Editor editorEdit = this.f12439d.edit();
                StringBuilder sbU2 = c.a.a.a.a.u("PANEL 1 ");
                sbU2.append(this.W);
                editorEdit.putString("xciptv_profile", sbU2.toString());
                editorEdit.apply();
                editorEdit.commit();
                return;
            }
            return;
        }
        Config.y = this.f12439d.getString("xciptv_profile", null);
        if (this.f12439d.contains("whichPanel")) {
            Config.O = this.f12439d.getString("whichPanel", null);
        } else {
            Config.O = "xtreamcodes";
        }
        if (this.f12437b.C(Config.y).equals("yes")) {
            c.f.a.j5.l lVarU = this.f12437b.U(Config.y);
            this.f12438c = lVarU;
            r0.setText(Encrypt.a(lVarU.f11752e));
            s0.setText(Encrypt.a(this.f12438c.f11750c));
            if (!this.f12439d.getString("login_type", null).equals("activationXOR")) {
                t0.setText(Encrypt.a(this.f12438c.f11751d));
            } else if (this.f12439d.contains("xco_activation_cod")) {
                t0.setText(Encrypt.a(this.f12439d.getString("xco_activation_cod", null)));
            } else {
                t0.setText(Encrypt.a(this.f12438c.f11751d));
            }
        }
    }

    public final void h() {
        View viewInflate = LayoutInflater.from(this.f12440e).inflate(R.layout.xciptv_dialog_select_panel_branded, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12440e).create();
        Button button = (Button) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.btn_panel1);
        Button button2 = (Button) viewInflate.findViewById(R.id.btn_panel2);
        Button button3 = (Button) viewInflate.findViewById(R.id.btn_panel3);
        Button button4 = (Button) viewInflate.findViewById(R.id.btn_panel4);
        Button button5 = (Button) viewInflate.findViewById(R.id.btn_panel5);
        Button button6 = (Button) viewInflate.findViewById(R.id.btn_vpn);
        button6.setVisibility(8);
        if (this.f12439d.getString("btn_vpn", null).toLowerCase().equals("yes")) {
            button6.setVisibility(0);
        }
        button.setText(this.f12439d.getString("portal_name", null));
        button2.setText(this.f12439d.getString("portal2_name", null));
        button3.setText(this.f12439d.getString("portal3_name", null));
        button4.setText(this.f12439d.getString("portal4_name", null));
        button5.setText(this.f12439d.getString("portal5_name", null));
        this.O = (ImageView) viewInflate.findViewById(R.id.img_p1_selected);
        this.P = (ImageView) viewInflate.findViewById(R.id.img_p2_selected);
        this.Q = (ImageView) viewInflate.findViewById(R.id.img_p3_selected);
        this.R = (ImageView) viewInflate.findViewById(R.id.img_p4_selected);
        this.S = (ImageView) viewInflate.findViewById(R.id.img_p5_selected);
        if (this.f12439d.getString("portal", null).equals("0")) {
            button.setVisibility(8);
            this.O.setVisibility(8);
        }
        if (this.f12439d.getString("portal2", null).equals("0")) {
            button2.setVisibility(8);
            this.P.setVisibility(8);
        }
        if (this.f12439d.getString("portal3", null).equals("0")) {
            button3.setVisibility(8);
            this.Q.setVisibility(8);
        }
        if (this.f12439d.getString("portal4", null).equals("0")) {
            button4.setVisibility(8);
            this.R.setVisibility(8);
        }
        if (this.f12439d.getString("portal5", null).equals("0")) {
            button5.setVisibility(8);
            this.S.setVisibility(8);
        }
        button.setOnClickListener(new a(alertDialogCreate));
        button2.setOnClickListener(new b(alertDialogCreate));
        button3.setOnClickListener(new c(alertDialogCreate));
        if (Config.y.contains("PANEL 1")) {
            this.O.setAlpha(1.0f);
            this.P.setAlpha(0.0f);
            this.Q.setAlpha(0.0f);
            this.R.setAlpha(0.0f);
            this.S.setAlpha(0.0f);
        } else if (Config.y.contains("PANEL 2")) {
            this.O.setAlpha(0.0f);
            this.P.setAlpha(1.0f);
            this.Q.setAlpha(0.0f);
            this.R.setAlpha(0.0f);
            this.S.setAlpha(0.0f);
        } else if (Config.y.contains("PANEL 3")) {
            this.O.setAlpha(0.0f);
            this.P.setAlpha(0.0f);
            this.Q.setAlpha(1.0f);
            this.R.setAlpha(0.0f);
            this.S.setAlpha(0.0f);
        } else if (Config.y.contains("PANEL 4")) {
            this.O.setAlpha(0.0f);
            this.P.setAlpha(0.0f);
            this.Q.setAlpha(0.0f);
            this.R.setAlpha(1.0f);
            this.S.setAlpha(0.0f);
        } else if (Config.y.contains("PANEL 5")) {
            this.O.setAlpha(0.0f);
            this.P.setAlpha(0.0f);
            this.Q.setAlpha(0.0f);
            this.R.setAlpha(0.0f);
            this.S.setAlpha(1.0f);
        }
        button4.setOnClickListener(new d(alertDialogCreate));
        button5.setOnClickListener(new e(alertDialogCreate));
        button6.setOnClickListener(new f());
        alertDialogCreate.show();
    }

    public final void i() {
        if (Config.O.equals("xtreamcodes")) {
            if (this.f12439d.getString("login_type", null).equals("login")) {
                this.V.setText(R.string.xc_compatible_api);
                this.T.setVisibility(0);
                this.U.setVisibility(0);
                r0.setHint("Enter XC API URL");
                return;
            }
            if (this.f12439d.getString("login_type", null).equals("activation")) {
                this.V.setText(R.string.enter_activation_code);
                this.A.setVisibility(8);
                this.T.setVisibility(8);
                this.U.setVisibility(0);
                t0.setHint("Activation Code");
                p0.setText("Activate");
                return;
            }
            if (this.f12439d.getString("login_type", null).equals("mac")) {
                this.c0.setVisibility(0);
                this.V.setVisibility(8);
                this.A.setVisibility(8);
                this.T.setVisibility(8);
                this.U.setVisibility(8);
                p0.setText("Refresh");
                return;
            }
            if (this.f12439d.getString("login_type", null).equals("activationXOR")) {
                this.V.setText(R.string.enter_activation_code);
                this.A.setVisibility(8);
                this.T.setVisibility(8);
                this.U.setVisibility(0);
                t0.setHint("Activation Code");
                p0.setText("Activate");
                return;
            }
            return;
        }
        if (!Config.O.equals("ezserver")) {
            if (Config.O.equals("m3u")) {
                this.V.setText(R.string.m3u_stream_address);
                this.T.setVisibility(8);
                this.U.setVisibility(8);
                r0.setHint("Enter M3U URL");
                return;
            }
            return;
        }
        if (this.f12439d.getString("login_type", null).equals("login")) {
            this.V.setText(R.string.ezserver_api);
            this.T.setVisibility(0);
            this.U.setVisibility(0);
            r0.setHint("Enter EZServer API URL");
            return;
        }
        if (this.f12439d.getString("login_type", null).equals("activation")) {
            this.V.setText(R.string.enter_activation_code);
            this.A.setVisibility(8);
            this.T.setVisibility(8);
            this.U.setVisibility(0);
            t0.setHint("Activation Code");
            p0.setText("Activate");
            return;
        }
        if (this.f12439d.getString("login_type", null).equals("mac")) {
            this.c0.setVisibility(0);
            this.V.setVisibility(8);
            this.A.setVisibility(8);
            this.T.setVisibility(8);
            this.U.setVisibility(8);
            p0.setText("Refresh");
        }
    }

    public final void j() {
        if (Config.O.equals("xtreamcodes")) {
            this.L.setAlpha(1.0f);
            this.M.setAlpha(0.0f);
            this.N.setAlpha(0.0f);
        } else if (Config.O.equals("ezserver")) {
            this.L.setAlpha(0.0f);
            this.M.setAlpha(1.0f);
            this.N.setAlpha(0.0f);
        } else if (Config.O.equals("m3u")) {
            this.L.setAlpha(0.0f);
            this.M.setAlpha(0.0f);
            this.N.setAlpha(1.0f);
        }
        i();
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_login);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = 1;
            getWindow().addFlags(67108864);
            getWindow().setAttributes(attributes);
        }
        IntentFilter intentFilter = new IntentFilter("finish_alert_login");
        o oVar = new o();
        this.C = oVar;
        registerReceiver(oVar, intentFilter);
        Log.d("XCIPTV_TAG", "-------------LoginActivity----------------");
        DisplayMetrics displayMetrics = this.f12440e.getResources().getDisplayMetrics();
        int i2 = displayMetrics.heightPixels;
        this.G = displayMetrics.densityDpi / 160;
        this.f12439d = this.f12440e.getSharedPreferences(Config.f12959f, 0);
        this.f12437b = new c.f.a.g5.b(this);
        this.f12437b = new c.f.a.g5.b(this.f12440e);
        new c.f.a.g5.h(this.f12440e);
        this.f12441f = new ProgressDialog(this);
        this.A = (FrameLayout) findViewById(R.id.layout_portal_url);
        FrameLayout frameLayout = (FrameLayout) findViewById(R.id.layout_mac_activation);
        this.c0 = frameLayout;
        frameLayout.setVisibility(8);
        this.Z = (TextView) findViewById(R.id.txt_mac_address);
        this.a0 = (TextView) findViewById(R.id.txt_support_line1);
        this.b0 = (TextView) findViewById(R.id.txt_support_line2);
        this.Z.setText(this.f12439d.getString("mac", null));
        this.a0.setText(this.f12439d.getString("support_email", null));
        this.b0.setText(this.f12439d.getString("support_phone", null));
        EditText editText = (EditText) findViewById(R.id.ed_server);
        r0 = editText;
        editText.setFocusable(true);
        r0.requestFocus();
        s0 = (EditText) findViewById(R.id.ed_username);
        t0 = (EditText) findViewById(R.id.ed_password);
        p0 = (Button) findViewById(R.id.btn_login);
        Button button = (Button) findViewById(R.id.btn_signup);
        q0 = button;
        button.setVisibility(8);
        this.H = (ImageView) findViewById(R.id.img_login_logo);
        ImageView imageView = (ImageView) findViewById(R.id.img_server_logo);
        this.B = imageView;
        imageView.bringToFront();
        this.K = (Button) findViewById(R.id.btn_select_panel);
        this.T = (FrameLayout) findViewById(R.id.layout_username_holder);
        this.U = (FrameLayout) findViewById(R.id.layout_password_holder);
        this.V = (TextView) findViewById(R.id.txt_panel_selected_desc);
        this.X = (ImageButton) findViewById(R.id.btn_show_password);
        if (Config.f12955b.equals("no")) {
            this.A.setVisibility(8);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.A.getLayoutParams();
            layoutParams.height = 1;
            this.A.setLayoutParams(layoutParams);
            this.V.setVisibility(8);
        }
        if (this.f12439d.contains("whichPanel")) {
            String string = this.f12439d.getString("whichPanel", null);
            Config.O = string;
            if (string.equals("xtreamcodes")) {
                this.W = "(XC)";
            } else if (Config.O.equals("ezserver")) {
                this.W = "(EZS)";
            } else if (Config.O.equals("m3u")) {
                this.W = "(M3U)";
            } else {
                this.W = "(XC)";
            }
        } else {
            Config.O = "xtreamcodes";
            this.W = "(XC)";
        }
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.X.getLayoutParams();
        int i3 = this.G;
        layoutParams2.height = i3 * 35;
        layoutParams2.width = i3 * 35;
        this.X.setLayoutParams(layoutParams2);
        if (this.f12439d.getString("login_type", null).equals("activationXOR")) {
            this.X.setVisibility(8);
        }
        this.X.setOnClickListener(new h());
        this.X.setOnFocusChangeListener(new i());
        p0.setOnClickListener(new j());
        q0.setOnClickListener(new k());
        this.K.setOnClickListener(new l());
        this.K.setOnFocusChangeListener(new m());
        if (this.f12439d.contains("btn_signup")) {
            this.w = this.f12439d.getString("btn_signup", null);
            c.a.a.a.a.L(c.a.a.a.a.u("---------------btn signup -- "), this.w, "XCIPTV_TAG");
            if (this.w.equals("no") || this.w.length() == 0) {
                q0.setVisibility(8);
            } else {
                q0.setVisibility(0);
            }
        }
        sendBroadcast(new Intent("finish_alert"));
        g();
        i();
        if (Config.f12955b.equals("no") && !this.f12439d.getString("portal2", null).equals("0")) {
            h();
        }
        if (this.f12439d.getString("btn_login_settings", null).equals("yes")) {
            this.K.setVisibility(0);
        } else {
            this.K.setVisibility(8);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(this.C);
        Config.e0 = false;
        if (this.o0.isOrderedBroadcast()) {
            b.p.a.a.a(this).d(this.o0);
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Config.e0 = true;
        r0.setFocusable(true);
        if (!this.o0.isOrderedBroadcast()) {
            c.a.a.a.a.G("LoginActivity", b.p.a.a.a(this), this.o0);
        }
        Configuration configuration = getBaseContext().getResources().getConfiguration();
        Locale locale = new Locale(this.f12439d.getString("language", null));
        Locale.setDefault(locale);
        configuration.locale = locale;
        getBaseContext().getResources().updateConfiguration(configuration, getBaseContext().getResources().getDisplayMetrics());
    }

    @Override // android.app.Activity
    public void onStop() {
        super.onStop();
        Config.e0 = false;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            getWindow().getDecorView().setSystemUiVisibility(3846);
        }
    }
}
