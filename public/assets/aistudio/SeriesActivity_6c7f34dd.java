package com.nathnetwork.xciptv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import c.f.a.g5.h;
import c.f.a.h1;
import c.f.a.i4;
import c.f.a.j5.l;
import c.f.a.n5.e;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.util.Config;
import com.one2bestxui.hdiptv.R;
import java.util.ArrayList;
import java.util.HashMap;
import okhttp3.HttpUrl;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class SeriesActivity extends Activity {
    public static c.f.a.g5.b V = null;
    public static c.f.a.g5.c W = null;
    public static h X = null;
    public static l Y = null;
    public static ListView Z = null;
    public static JSONArray a0 = null;
    public static JSONArray b0 = null;
    public static int c0 = 0;
    public static String d0 = null;
    public static String e0 = "";
    public String A;
    public String B;
    public String C;
    public String D;
    public String E;
    public String F;
    public String G;
    public String H;
    public String I;
    public String J;
    public FrameLayout K;
    public int L;
    public float M;
    public LinearLayout O;
    public ImageView P;
    public a U;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public SharedPreferences f12699c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public ProgressBar f12700d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public TextView f12701e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public TextView f12702f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public TextView f12703g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public TextView f12704h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public TextView f12705i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public TextView f12706j;
    public TextView k;
    public TextView l;
    public TextView m;
    public TextView n;
    public TextView o;
    public TextView p;
    public ImageView q;
    public JSONObject r;
    public ArrayList<HashMap<String, String>> s;
    public ArrayList<HashMap<String, String>> t;
    public h1 u;
    public String v;
    public String x;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Context f12698b = this;
    public String w = "8000";
    public int y = 1;
    public boolean z = false;
    public String N = "0";
    public JSONObject Q = new JSONObject();
    public String R = "arr";
    public int S = 0;
    public c.b.a.r.i.a T = new c.b.a.r.i.a(300, true);

    public class a extends BroadcastReceiver {
        public a() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Log.e("FirstReceiver", "FirstReceiver");
            if (intent.getAction().equals("SeriesActivity_finish_alert")) {
                SeriesActivity.this.finish();
            }
        }
    }

    public class b extends AsyncTask<Void, Void, Void> {
        public b(i4 i4Var) {
        }

        /* JADX WARN: Code duplicated, block: B:27:0x011d  */
        /* JADX WARN: Code duplicated, block: B:46:0x020a  */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            String string;
            String string2;
            String str = "info";
            SeriesActivity.this.s = new ArrayList<>();
            SeriesActivity.this.t = new ArrayList<>();
            SeriesActivity.a0 = new JSONArray();
            StringBuilder sbV = c.a.a.a.a.v(!Config.D.equals("no") ? Config.D : Encrypt.a(SeriesActivity.Y.f11752e), "/player_api.php?username=");
            c.a.a.a.a.K(SeriesActivity.Y.f11750c, sbV, "&password=");
            c.a.a.a.a.K(SeriesActivity.Y.f11751d, sbV, "&action=get_series_info&series_id=");
            sbV.append(SeriesActivity.this.B);
            String string3 = sbV.toString();
            Log.d("XCIPTV_TAG", string3);
            try {
                JSONObject jSONObject = new JSONObject(new e().a(string3));
                SeriesActivity.this.Q = jSONObject.getJSONObject("info");
                String str2 = "0";
                if (jSONObject.getString("episodes").startsWith("[")) {
                    SeriesActivity.this.R = "arr";
                    SeriesActivity.b0 = new JSONArray();
                    SeriesActivity.b0 = jSONObject.getJSONArray("episodes");
                    for (int i2 = 0; i2 < SeriesActivity.b0.length(); i2++) {
                        String string4 = SeriesActivity.b0.getJSONArray(i2).getJSONObject(0).getString("season");
                        HashMap<String, String> map = new HashMap<>();
                        map.put("season_no", string4);
                        SeriesActivity.this.t.add(map);
                        if (SeriesActivity.this.N.equals("0")) {
                            SeriesActivity.this.N = string4;
                        }
                    }
                    SeriesActivity.a0 = null;
                    SeriesActivity.a0 = new JSONArray();
                    SeriesActivity.a0 = SeriesActivity.b0.getJSONArray(SeriesActivity.this.S);
                    for (int i3 = 0; i3 < SeriesActivity.a0.length(); i3++) {
                        JSONObject jSONObject2 = SeriesActivity.a0.getJSONObject(i3);
                        try {
                            if (jSONObject2.has("info")) {
                                JSONObject jSONObject3 = jSONObject2.getJSONObject("info");
                                if (jSONObject3.has("plot")) {
                                    string2 = jSONObject3.getString("plot");
                                } else {
                                    string2 = HttpUrl.FRAGMENT_ENCODE_SET;
                                }
                            } else {
                                string2 = HttpUrl.FRAGMENT_ENCODE_SET;
                            }
                        } catch (Exception unused) {
                        }
                        Log.d("XCIPTV_TAG", "--------Season" + jSONObject2.getString("season"));
                        HashMap<String, String> map2 = new HashMap<>();
                        map2.put("id", jSONObject2.getString("id"));
                        map2.put("episode_num", jSONObject2.getString("episode_num"));
                        map2.put("title", jSONObject2.getString("title"));
                        map2.put("container_extension", jSONObject2.getString("container_extension"));
                        map2.put("season", jSONObject2.getString("season"));
                        map2.put("plot", string2);
                        map2.put("direct_source", jSONObject2.getString("direct_source"));
                        SeriesActivity.this.s.add(map2);
                    }
                } else {
                    SeriesActivity.this.R = "obj";
                    SeriesActivity.this.r = new JSONObject();
                    SeriesActivity.this.r = jSONObject.getJSONObject("episodes");
                    JSONArray jSONArrayNames = SeriesActivity.this.r.names();
                    int i4 = 0;
                    while (i4 < jSONArrayNames.length()) {
                        String string5 = jSONArrayNames.get(i4).toString();
                        HashMap<String, String> map3 = new HashMap<>();
                        map3.put("season_no", string5);
                        JSONArray jSONArray = jSONArrayNames;
                        SeriesActivity.this.t.add(map3);
                        if (SeriesActivity.this.N.equals(str2)) {
                            SeriesActivity.this.N = string5;
                        }
                        SeriesActivity.a0 = null;
                        SeriesActivity.a0 = new JSONArray();
                        SeriesActivity.a0 = SeriesActivity.this.r.getJSONArray(string5);
                        int i5 = 0;
                        while (i5 < SeriesActivity.a0.length()) {
                            JSONObject jSONObject4 = SeriesActivity.a0.getJSONObject(i5);
                            String str3 = str2;
                            if (SeriesActivity.this.N.equals(jSONObject4.getString("season"))) {
                                try {
                                    if (jSONObject4.has(str)) {
                                        JSONObject jSONObject5 = jSONObject4.getJSONObject(str);
                                        if (jSONObject5.has("plot")) {
                                            string = jSONObject5.getString("plot");
                                        } else {
                                            string = HttpUrl.FRAGMENT_ENCODE_SET;
                                        }
                                    } else {
                                        string = HttpUrl.FRAGMENT_ENCODE_SET;
                                    }
                                } catch (Exception unused2) {
                                }
                                HashMap<String, String> map4 = new HashMap<>();
                                map4.put("id", jSONObject4.getString("id"));
                                map4.put("episode_num", jSONObject4.getString("episode_num"));
                                map4.put("title", jSONObject4.getString("title"));
                                map4.put("container_extension", jSONObject4.getString("container_extension"));
                                map4.put("season", jSONObject4.getString("season"));
                                map4.put("plot", string);
                                map4.put("direct_source", jSONObject4.getString("direct_source"));
                                SeriesActivity.this.s.add(map4);
                            }
                            i5++;
                            str2 = str3;
                            str = str;
                        }
                        i4++;
                        jSONArrayNames = jSONArray;
                    }
                }
                Log.d("XCIPTV_TAG", String.valueOf(SeriesActivity.a0));
                return null;
            } catch (JSONException unused3) {
                return null;
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            try {
                String string = SeriesActivity.this.Q.getJSONArray("backdrop_path").get(0).toString();
                if (string.length() > 10) {
                    try {
                        c.b.a.h hVarG = c.b.a.b.d(SeriesActivity.this.f12698b).k(string).g();
                        hVarG.A(c.b.a.n.p.e.c.b(SeriesActivity.this.T));
                        hVarG.k(R.drawable.bg2).f(R.drawable.bg2).y(SeriesActivity.this.P);
                    } catch (Exception unused) {
                        Log.d("XCIPTV_TAG", "Picasso Crashed");
                    }
                }
            } catch (JSONException unused2) {
            }
            SeriesActivity.this.f12700d.setVisibility(8);
            SeriesActivity seriesActivity = SeriesActivity.this;
            SeriesActivity seriesActivity2 = SeriesActivity.this;
            seriesActivity.u = new h1(seriesActivity2, seriesActivity2.s);
            SeriesActivity.Z.setAdapter((ListAdapter) SeriesActivity.this.u);
            SeriesActivity.Z.requestFocus();
            SeriesActivity.a(SeriesActivity.this);
            SeriesActivity.b(SeriesActivity.this);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            SeriesActivity.this.f12700d.setVisibility(0);
        }
    }

    @SuppressLint({"StaticFieldLeak"})
    public class c extends AsyncTask<Void, Void, Void> {
        public c(i4 i4Var) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) throws Throwable {
            SeriesActivity seriesActivity = SeriesActivity.this;
            seriesActivity.s = null;
            seriesActivity.s = new ArrayList<>();
            SeriesActivity.a0 = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(SeriesActivity.Y.f11752e, sb, "/server/get_series_episode?token=");
            sb.append(Encrypt.a(SeriesActivity.this.f12699c.getString("token", null)));
            sb.append("&name=");
            sb.append(SeriesActivity.this.A);
            sb.append("&index=");
            sb.append(SeriesActivity.this.y);
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            Log.d("XCIPTV_TAG", strReplaceAll);
            String strA = new e().a(strReplaceAll);
            if (strA.length() != 0) {
                String[] strArrSplit = strA.split("\\n");
                for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                    HashMap<String, String> mapY = c.a.a.a.a.y("id", HttpUrl.FRAGMENT_ENCODE_SET, "episode_num", HttpUrl.FRAGMENT_ENCODE_SET);
                    mapY.put("title", strArrSplit[i2]);
                    mapY.put("container_extension", HttpUrl.FRAGMENT_ENCODE_SET);
                    mapY.put("season", String.valueOf(SeriesActivity.this.y));
                    StringBuilder sbU = c.a.a.a.a.u((SeriesActivity.this.x + ":" + SeriesActivity.this.w + "/").replaceAll(" ", HttpUrl.FRAGMENT_ENCODE_SET));
                    sbU.append(strArrSplit[i2]);
                    sbU.append("?u=");
                    c.a.a.a.a.K(SeriesActivity.Y.f11750c, sbU, ":p=");
                    sbU.append(Encrypt.a(SeriesActivity.Y.f11751d));
                    mapY.put("direct_source", sbU.toString().replaceAll("\n", HttpUrl.FRAGMENT_ENCODE_SET).replace("\r", HttpUrl.FRAGMENT_ENCODE_SET).replaceAll(" ", "%20"));
                    SeriesActivity.this.s.add(mapY);
                }
                int i3 = Integer.parseInt(SeriesActivity.this.J);
                SeriesActivity seriesActivity2 = SeriesActivity.this;
                seriesActivity2.t = null;
                seriesActivity2.t = new ArrayList<>();
                for (int i4 = 1; i4 < i3 + 1; i4++) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("season_no", String.valueOf(i4));
                    SeriesActivity.this.t.add(map);
                }
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            SeriesActivity.this.f12700d.setVisibility(8);
            SeriesActivity seriesActivity = SeriesActivity.this;
            SeriesActivity seriesActivity2 = SeriesActivity.this;
            seriesActivity.u = new h1(seriesActivity2, seriesActivity2.s);
            SeriesActivity.Z.setAdapter((ListAdapter) SeriesActivity.this.u);
            SeriesActivity.Z.requestFocus();
            SeriesActivity seriesActivity3 = SeriesActivity.this;
            if (seriesActivity3.z) {
                return;
            }
            SeriesActivity.a(seriesActivity3);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            SeriesActivity.this.f12700d.setVisibility(0);
            String[] strArrSplit = Encrypt.a(SeriesActivity.Y.f11752e).split(":");
            SeriesActivity.this.x = strArrSplit[0] + ":" + strArrSplit[1];
            SeriesActivity seriesActivity = SeriesActivity.this;
            seriesActivity.w = seriesActivity.f12699c.getString("streamingPort", null);
        }
    }

    @SuppressLint({"StaticFieldLeak"})
    public class d extends AsyncTask<Void, Void, Void> {
        public d(i4 i4Var) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            SeriesActivity.this.s = new ArrayList<>();
            SeriesActivity.this.t = new ArrayList<>();
            SeriesActivity.a0 = new JSONArray();
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(SeriesActivity.Y.f11752e, sb, "/server/get_series_profile?token=");
            sb.append(Encrypt.a(SeriesActivity.this.f12699c.getString("token", null)));
            sb.append("&name=");
            sb.append(SeriesActivity.this.A);
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            Log.d("XCIPTV_TAG", strReplaceAll);
            try {
                String[] strArrSplit = new e().a(strReplaceAll).split("\\n");
                SeriesActivity.this.I = strArrSplit[2].replaceAll("img=", HttpUrl.FRAGMENT_ENCODE_SET);
                SeriesActivity.this.H = strArrSplit[3].replaceAll("rating=", HttpUrl.FRAGMENT_ENCODE_SET);
                SeriesActivity.this.C = strArrSplit[4].replaceAll("description=", HttpUrl.FRAGMENT_ENCODE_SET);
                SeriesActivity.this.v = strArrSplit[5].replaceAll("season_no=", HttpUrl.FRAGMENT_ENCODE_SET);
                SeriesActivity.this.G = strArrSplit[6].replaceAll("released_date=", HttpUrl.FRAGMENT_ENCODE_SET);
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "EZS Sereis Profile Exception");
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            SeriesActivity.this.f12700d.setVisibility(8);
            if (SeriesActivity.this.I.toLowerCase().contains("file")) {
                SeriesActivity seriesActivity = SeriesActivity.this;
                seriesActivity.I = seriesActivity.I.replaceAll("file:/", HttpUrl.FRAGMENT_ENCODE_SET);
                SeriesActivity.this.I = Encrypt.a(SeriesActivity.Y.f11752e) + SeriesActivity.this.I;
            }
            try {
                c.b.a.h hVarB = c.b.a.b.d(SeriesActivity.this.f12698b).k(SeriesActivity.this.I).b();
                hVarB.A(c.b.a.n.p.e.c.b(SeriesActivity.this.T));
                hVarB.k(R.drawable.bg2).f(R.drawable.bg2).y(SeriesActivity.this.P);
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "Picasso Crashed");
            }
            SeriesActivity seriesActivity2 = SeriesActivity.this;
            seriesActivity2.f12702f.setText(seriesActivity2.C);
            SeriesActivity seriesActivity3 = SeriesActivity.this;
            seriesActivity3.f12705i.setText(seriesActivity3.F);
            SeriesActivity seriesActivity4 = SeriesActivity.this;
            seriesActivity4.k.setText(seriesActivity4.H);
            SeriesActivity seriesActivity5 = SeriesActivity.this;
            seriesActivity5.f12706j.setText(seriesActivity5.G);
            SeriesActivity.b(SeriesActivity.this);
            SeriesActivity.this.new c(null).execute(new Void[0]);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            SeriesActivity.this.f12700d.setVisibility(0);
        }
    }

    public static void a(SeriesActivity seriesActivity) {
        seriesActivity.z = true;
        float f2 = seriesActivity.M;
        int i2 = (int) (10.0f * f2);
        int i3 = (int) (f2 * 35.0f);
        for (int i4 = 0; i4 < seriesActivity.t.size(); i4++) {
            Button button = new Button(seriesActivity.f12698b);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
            layoutParams.setMargins(0, 0, i2, 0);
            layoutParams.height = i3;
            button.setLayoutParams(layoutParams);
            button.setTextSize(15.0f);
            button.setPadding(i2, 0, i2, 0);
            button.setBackground(b.h.f.a.d(seriesActivity.f12698b, R.drawable.btn));
            button.setGravity(17);
            button.setText("SEASON " + seriesActivity.t.get(i4).get("season_no"));
            if (seriesActivity.R.equals("arr")) {
                button.setTag(String.valueOf(i4));
            } else {
                button.setTag(seriesActivity.t.get(i4).get("season_no"));
            }
            seriesActivity.O.addView(button);
            button.setOnClickListener(new i4(seriesActivity));
        }
    }

    public static void b(SeriesActivity seriesActivity) {
        if (seriesActivity.D.length() == 0) {
            seriesActivity.l.setVisibility(8);
            seriesActivity.f12703g.setVisibility(8);
        }
        if (seriesActivity.E.length() == 0) {
            seriesActivity.m.setVisibility(8);
            seriesActivity.f12704h.setVisibility(8);
        }
        if (seriesActivity.F.length() == 0) {
            seriesActivity.n.setVisibility(8);
            seriesActivity.f12705i.setVisibility(8);
        }
        if (seriesActivity.C.length() == 0) {
            seriesActivity.f12702f.setVisibility(8);
        }
        if (seriesActivity.G.length() == 0) {
            seriesActivity.o.setVisibility(8);
            seriesActivity.f12706j.setVisibility(8);
        }
    }

    @Override // android.app.Activity
    @SuppressLint({"SourceLockedOrientationActivity"})
    public void onCreate(Bundle bundle) {
        String str;
        super.onCreate(bundle);
        setRequestedOrientation(0);
        setContentView(R.layout.activity_series);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = 1;
            getWindow().addFlags(67108864);
            getWindow().setAttributes(attributes);
        }
        this.f12700d = (ProgressBar) findViewById(R.id.progress_bar);
        this.f12701e = (TextView) findViewById(R.id.txt_name);
        this.f12702f = (TextView) findViewById(R.id.txt_plot);
        this.f12703g = (TextView) findViewById(R.id.txt_cast);
        this.f12704h = (TextView) findViewById(R.id.txt_director);
        this.f12705i = (TextView) findViewById(R.id.txt_genre);
        this.f12706j = (TextView) findViewById(R.id.txt_releaseDate);
        this.k = (TextView) findViewById(R.id.txt_rating);
        this.l = (TextView) findViewById(R.id.txt_cast_label);
        this.m = (TextView) findViewById(R.id.txt_director_label);
        this.n = (TextView) findViewById(R.id.txt_genre_label);
        this.o = (TextView) findViewById(R.id.txt_releaseDate_label);
        this.p = (TextView) findViewById(R.id.txt_rating_lablel);
        this.K = (FrameLayout) findViewById(R.id.layout_cover);
        this.P = (ImageView) findViewById(R.id.img_backdrop);
        this.f12700d.setVisibility(0);
        this.q = (ImageView) findViewById(R.id.img_cover);
        Z = (ListView) findViewById(R.id.listview_episode);
        this.f12699c = this.f12698b.getSharedPreferences(Config.f12959f, 0);
        V = new c.f.a.g5.b(this.f12698b);
        W = new c.f.a.g5.c(this.f12698b);
        X = new h(this.f12698b);
        Y = V.U(Config.y);
        Bundle extras = getIntent().getExtras();
        String string = extras.getString("name");
        this.A = string;
        e0 = string;
        d0 = extras.getString("cover");
        this.B = extras.getString("series_id");
        this.C = extras.getString("plot");
        this.D = extras.getString("cast");
        this.E = extras.getString("director");
        this.F = extras.getString("genre");
        this.G = extras.getString("releaseDate");
        this.H = extras.getString("rating");
        extras.getString("youtube_trailer");
        this.J = extras.getString("episode_run_time");
        this.f12701e.setText(this.A.toUpperCase());
        this.f12702f.setText(this.C);
        this.f12703g.setText(this.D);
        this.f12704h.setText(this.E);
        this.f12706j.setText(this.G);
        if (this.H.equals(HttpUrl.FRAGMENT_ENCODE_SET) || (str = this.H) == null) {
            this.p.setVisibility(8);
            this.k.setVisibility(8);
        } else {
            this.k.setText(str);
        }
        this.f12705i.setText(this.F);
        this.O = (LinearLayout) findViewById(R.id.layout_season_buttons);
        c.f.a.n5.d dVar = new c.f.a.n5.d((Activity) this.f12698b);
        this.L = (int) dVar.f11892b;
        this.M = dVar.a();
        int i2 = this.L;
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.q.getLayoutParams();
        float f2 = this.M;
        layoutParams.width = (int) ((i2 / 7) * f2);
        layoutParams.height = (int) (((int) (((double) (i2 / 7)) * 1.5d)) * f2);
        layoutParams.setMargins(0, 0, 0, 0);
        this.q.setLayoutParams(layoutParams);
        IntentFilter intentFilter = new IntentFilter("SeriesActivity_finish_alert");
        a aVar = new a();
        this.U = aVar;
        registerReceiver(aVar, intentFilter);
        if (d0.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
            c.b.a.h hVarG = c.b.a.b.d(this.f12698b).j(Integer.valueOf(R.drawable.xciptv_vod)).g();
            hVarG.A(c.b.a.n.p.e.c.b(this.T));
            hVarG.y(this.q);
        } else {
            try {
                String strReplaceAll = d0.replaceAll(" ", "%20");
                d0 = strReplaceAll;
                d0 = strReplaceAll.replaceAll("\\\\", HttpUrl.FRAGMENT_ENCODE_SET);
                c.b.a.h hVarG2 = c.b.a.b.d(this.f12698b).k(d0).g();
                hVarG2.A(c.b.a.n.p.e.c.b(this.T));
                hVarG2.k(R.drawable.xciptv_vod).f(R.drawable.xciptv_vod).y(this.q);
            } catch (Exception unused) {
                Log.d("XCIPTV_TAG", "Picasso Crashed");
            }
        }
        if (Config.O.equals("xtreamcodes")) {
            new b(null).execute(new Void[0]);
        } else {
            new d(null).execute(new Void[0]);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(this.U);
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Z.invalidateViews();
    }
}
