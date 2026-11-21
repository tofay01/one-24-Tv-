package com.nathnetwork.xciptv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.RemoteException;
import android.os.StatFs;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import c.e.b.c.i.a.ao2;
import c.e.b.c.i.a.ao2.a;
import c.e.b.c.i.a.gb;
import c.e.b.c.i.a.nl2;
import c.e.b.c.i.a.qn;
import c.e.b.c.i.a.xa;
import com.google.android.gms.ads.AdView;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.epg.EPGActivityXMLTV;
import com.nathnetwork.xciptv.services.EZServerEPGJobService;
import com.nathnetwork.xciptv.services.OTRServices;
import com.nathnetwork.xciptv.services.XCEPGJobService;
import com.nathnetwork.xciptv.updatecontents.EZServerUpdateContents;
import com.nathnetwork.xciptv.updatecontents.M3UUpdateContents;
import com.nathnetwork.xciptv.updatecontents.XCUpdateContents;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import de.blinkt.openvpn.core.VpnStatus;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import okhttp3.HttpUrl;
import okhttp3.internal.cache.DiskLruCache;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class CategoriesActivity extends Activity {
    public static String d0;
    public static int e0;
    public static int f0;
    public static int g0;
    public static int h0;
    public static boolean i0;
    public TextView A;
    public TextView B;
    public TextView C;
    public SimpleDateFormat D;
    public ArrayList<HashMap<String, String>> E;
    public String R;
    public k0 T;
    public JSONArray Z;
    public FrameLayout a0;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public SharedPreferences f12348b;
    public AdView b0;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public SharedPreferences.Editor f12349c;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public ImageButton f12351e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public ImageButton f12352f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public ImageButton f12353g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public ImageButton f12354h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public ImageButton f12355i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public ImageButton f12356j;
    public ImageButton k;
    public ImageButton l;
    public ImageButton m;
    public ImageButton n;
    public ImageButton o;
    public ImageButton p;
    public ImageButton q;
    public ImageButton r;
    public ImageButton s;
    public ImageButton t;
    public c.f.a.g5.b u;
    public c.f.a.j5.l v;
    public c.f.a.g5.h w;
    public c.f.a.g5.e x;
    public FrameLayout y;
    public ImageView z;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public Context f12350d = this;
    public ArrayList<c.f.a.j5.f> F = new ArrayList<>();
    public String G = HttpUrl.FRAGMENT_ENCODE_SET;
    public int H = 0;
    public int I = 0;
    public int J = 0;
    public int K = 0;
    public int L = 0;
    public int M = 0;
    public int N = 0;
    public int O = 0;
    public int P = 0;
    public int Q = 0;
    public String S = HttpUrl.FRAGMENT_ENCODE_SET;
    public String U = "0";
    public String V = HttpUrl.FRAGMENT_ENCODE_SET;
    public boolean W = false;
    public ArrayList<HashMap<String, String>> X = new ArrayList<>();
    public ArrayList<HashMap<String, String>> Y = new ArrayList<>();
    public BroadcastReceiver c0 = new z();

    public class a implements View.OnFocusChangeListener {
        public a() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12353g.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12353g.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12353g.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12353g.setLayoutParams(layoutParams2);
        }
    }

    public class a0 implements c.e.b.c.a.x.c {
        public a0() {
        }

        @Override // c.e.b.c.a.x.c
        public void a(c.e.b.c.a.x.b bVar) {
        }
    }

    public class b implements View.OnClickListener {
        public b() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "TV";
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class b0 extends c.e.b.c.a.c {
        public b0() {
        }

        @Override // c.e.b.c.a.c
        public void a() {
        }

        @Override // c.e.b.c.a.c
        public void b(int i2) {
        }

        @Override // c.e.b.c.a.c
        public void e() {
        }

        @Override // c.e.b.c.a.c
        public void f() {
        }

        @Override // c.e.b.c.a.c
        public void g() {
            Log.d("XCIPTV_TAG", "AdMob onAdOpened");
            if (Config.f12955b.equals("yes")) {
                if (!Config.r0) {
                    Config.r0 = true;
                    return;
                }
                CategoriesActivity.this.b0.removeAllViews();
                CategoriesActivity.this.a0.setVisibility(8);
                CategoriesActivity.this.z.setVisibility(0);
            }
        }

        @Override // c.e.b.c.a.c, c.e.b.c.i.a.dk2
        public void m() {
            Log.d("XCIPTV_TAG", "AdMob onAdClicked");
        }
    }

    public class c implements View.OnFocusChangeListener {
        public c() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.r.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                layoutParams.height = categoriesActivity.M;
                layoutParams.width = (int) ((((double) CategoriesActivity.e0) / 1.5d) * 1.15d);
                categoriesActivity.r.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.r.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            layoutParams2.height = categoriesActivity2.J;
            layoutParams2.width = (int) (((double) CategoriesActivity.e0) / 1.5d);
            categoriesActivity2.r.setLayoutParams(layoutParams2);
        }
    }

    public class c0 implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12360b;

        public c0(AlertDialog alertDialog) {
            this.f12360b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.f12360b.dismiss();
        }
    }

    public class d implements View.OnClickListener {
        public d() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!Methods.W(CategoriesActivity.this.f12350d)) {
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                StringBuilder sb = new StringBuilder();
                c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
                sb.append(Config.f12960g);
                sb.append(" ");
                sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
                categoriesActivity.b(sb.toString());
                return;
            }
            if (!CategoriesActivity.this.f12348b.contains("new_layout")) {
                Config.f12963j = "RADIO";
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            if (CategoriesActivity.this.f12348b.getString("new_layout", null).equals("yes")) {
                CategoriesActivity.this.startActivity(new Intent(CategoriesActivity.this, (Class<?>) ORPlayerHomeActivity.class));
                return;
            }
            Config.f12963j = "RADIO";
            Intent intent2 = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
            CategoriesActivity.this.startActivity(intent2);
            intent2.putExtra("forFavorNot", "no");
            intent2.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent2);
        }
    }

    public class d0 implements View.OnClickListener {
        public d0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "TV";
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) EPGActivityXMLTV.class);
                CategoriesActivity.this.startActivity(intent);
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class e implements View.OnFocusChangeListener {
        public e() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12354h.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12354h.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12354h.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12354h.setLayoutParams(layoutParams2);
        }
    }

    public class e0 implements View.OnFocusChangeListener {
        public e0() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12356j.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.Q;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12356j.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12356j.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.P;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12356j.setLayoutParams(layoutParams2);
        }
    }

    public class f implements View.OnClickListener {
        public f() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) SettingsMenuActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class f0 implements View.OnClickListener {
        public f0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "VOD";
                Config.r = 0;
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class g implements View.OnFocusChangeListener {
        public g() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12355i.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12355i.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12355i.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12355i.setLayoutParams(layoutParams2);
        }
    }

    public class g0 implements View.OnFocusChangeListener {
        public g0() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12352f.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.M;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12352f.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12352f.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.J;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12352f.setLayoutParams(layoutParams2);
        }
    }

    public class h implements View.OnClickListener {
        public h() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) UsersHistoryActivity.class);
            CategoriesActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class h0 implements View.OnClickListener {
        public h0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "SERIES";
                Config.r = 0;
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class i implements View.OnFocusChangeListener {
        public i() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.l.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.l.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.l.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.l.setLayoutParams(layoutParams2);
        }
    }

    public class i0 implements View.OnFocusChangeListener {
        public i0() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.k.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.M;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.k.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.k.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.J;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.k.setLayoutParams(layoutParams2);
        }
    }

    public class j implements View.OnClickListener {
        public j() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) MultiScreenActivityEXO.class);
            CategoriesActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class j0 implements View.OnClickListener {
        public j0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "CATCHUP";
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class k implements View.OnClickListener {
        public k() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Methods.W(CategoriesActivity.this.f12350d)) {
                Config.f12963j = "TV";
                Config.r = 0;
                Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
                CategoriesActivity.this.startActivity(intent);
                intent.putExtra("forFavorNot", "no");
                intent.addFlags(67108864);
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.A(CategoriesActivity.this.f12350d, R.string.xc_you_need_to_allow, sb, " ");
            sb.append(Config.f12960g);
            sb.append(" ");
            sb.append(CategoriesActivity.this.f12350d.getString(R.string.xc_alert_write_permission));
            categoriesActivity.b(sb.toString());
        }
    }

    public class k0 extends BroadcastReceiver {
        public k0() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Log.e("FirstReceiver", "FirstReceiver");
            if (intent.getAction().equals("finish_alert")) {
                CategoriesActivity.this.finish();
            }
        }
    }

    public class l implements View.OnFocusChangeListener {
        public l() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.m.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.m.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.m.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.m.setLayoutParams(layoutParams2);
        }
    }

    public class l0 extends AsyncTask<Void, Void, Void> {
        public l0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            CategoriesActivity.this.E = new ArrayList<>();
            Config.N = new JSONArray();
            CategoriesActivity.this.F.clear();
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            categoriesActivity.F = categoriesActivity.w.g0("default", Config.z);
            for (int i2 = 0; i2 < CategoriesActivity.this.F.size(); i2++) {
                if (Config.m.equals("locked")) {
                    CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
                    if (!categoriesActivity2.x.u(categoriesActivity2.F.get(i2).f11714h, "TV", Config.z).equals("yes")) {
                        HashMap<String, String> map = new HashMap<>();
                        map.put("num", CategoriesActivity.this.F.get(i2).a);
                        map.put("name", CategoriesActivity.this.F.get(i2).f11708b);
                        map.put("stream_type", CategoriesActivity.this.F.get(i2).f11709c);
                        map.put("stream_id", CategoriesActivity.this.F.get(i2).f11710d);
                        map.put("stream_icon", CategoriesActivity.this.F.get(i2).f11711e);
                        map.put("epg_channel_id", CategoriesActivity.this.F.get(i2).f11712f);
                        map.put("added", CategoriesActivity.this.F.get(i2).f11713g);
                        map.put("category_id", CategoriesActivity.this.F.get(i2).f11714h);
                        map.put("custom_sid", CategoriesActivity.this.F.get(i2).f11715i);
                        map.put("tv_archive", CategoriesActivity.this.F.get(i2).f11716j);
                        map.put("direct_source", CategoriesActivity.this.F.get(i2).k);
                        map.put("tv_archive_duration", CategoriesActivity.this.F.get(i2).l);
                        CategoriesActivity.this.E.add(map);
                    }
                } else {
                    HashMap<String, String> map2 = new HashMap<>();
                    map2.put("num", CategoriesActivity.this.F.get(i2).a);
                    map2.put("name", CategoriesActivity.this.F.get(i2).f11708b);
                    map2.put("stream_type", CategoriesActivity.this.F.get(i2).f11709c);
                    map2.put("stream_id", CategoriesActivity.this.F.get(i2).f11710d);
                    map2.put("stream_icon", CategoriesActivity.this.F.get(i2).f11711e);
                    map2.put("epg_channel_id", CategoriesActivity.this.F.get(i2).f11712f);
                    map2.put("added", CategoriesActivity.this.F.get(i2).f11713g);
                    map2.put("category_id", CategoriesActivity.this.F.get(i2).f11714h);
                    map2.put("custom_sid", CategoriesActivity.this.F.get(i2).f11715i);
                    map2.put("tv_archive", CategoriesActivity.this.F.get(i2).f11716j);
                    map2.put("direct_source", CategoriesActivity.this.F.get(i2).k);
                    map2.put("tv_archive_duration", CategoriesActivity.this.F.get(i2).l);
                    CategoriesActivity.this.E.add(map2);
                }
            }
            Config.N = new JSONArray((Collection) CategoriesActivity.this.E);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r3) {
            super.onPostExecute(r3);
            CategoriesActivity.this.new o0(null).execute(new Void[0]);
            if (Config.K.equals("yes") && !CategoriesActivity.d(CategoriesActivity.this.f12350d, c.e.b.d.j.AppCompatTheme_windowMinWidthMinor)) {
                CategoriesActivity.f(CategoriesActivity.this.f12350d);
            }
            Log.d("XCIPTV_TAG", "CategoriesActivity - XCIPTV_FAV_LIST Completed");
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class m implements View.OnClickListener {
        public m() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ChannelListActivity.class);
            CategoriesActivity.this.startActivity(intent);
            intent.putExtra("forFavorNot", "yes");
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class m0 extends AsyncTask<Void, Void, Void> {
        public m0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            new ArrayList();
            ArrayList<HashMap<String, String>> arrayListX = c.e.b.c.i.a.e0.x(CategoriesActivity.this.f12350d);
            Config.v = null;
            Config.v = new JSONArray((Collection) arrayListX);
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            if (categoriesActivity.W) {
                categoriesActivity.X = c.e.b.c.i.a.e0.y(categoriesActivity.f12350d, false, "all", "default", "0");
            } else {
                categoriesActivity.X = c.e.b.c.i.a.e0.y(categoriesActivity.f12350d, false, "all", "default", Config.S[4]);
            }
            Config.s = null;
            Config.s = new JSONArray((Collection) CategoriesActivity.this.X);
            for (int i2 = 0; i2 < Config.s.length(); i2++) {
                try {
                    JSONObject jSONObject = Config.s.getJSONObject(i2);
                    if (CategoriesActivity.this.W) {
                        if (jSONObject.getString("name").toLowerCase().equals(Config.k0.toLowerCase())) {
                            String string = jSONObject.getString("category_id");
                            Config.m0 = string;
                            Config.l0 = CategoriesActivity.this.w.r0(string);
                            CategoriesActivity.this.Y = c.e.b.c.i.a.e0.y(CategoriesActivity.this.f12350d, false, "all", "default", Config.m0);
                            CategoriesActivity.this.Z = null;
                            CategoriesActivity.this.Z = new JSONArray((Collection) CategoriesActivity.this.Y);
                            for (int i3 = 0; i3 < CategoriesActivity.this.Z.length(); i3++) {
                                JSONObject jSONObject2 = CategoriesActivity.this.Z.getJSONObject(i3);
                                if (jSONObject2.getString("name").toLowerCase().equals(Config.k0.toLowerCase())) {
                                    Config.p0 = String.valueOf(i3);
                                    Config.n0 = jSONObject.getString("stream_id");
                                    if (jSONObject2.getString("direct_source").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                                        Config.o0 = Encrypt.a(CategoriesActivity.this.v.f11752e) + "/live/" + Encrypt.a(CategoriesActivity.this.v.f11750c) + "/" + Encrypt.a(CategoriesActivity.this.v.f11751d) + "/" + jSONObject2.getString("stream_id") + "." + CategoriesActivity.this.f12348b.getString("streamFormat", null);
                                    } else {
                                        Config.o0 = jSONObject2.getString("direct_source");
                                    }
                                }
                            }
                        }
                    } else if (jSONObject.getString("name").equals(Config.S[3])) {
                        Config.T = i2;
                    }
                } catch (JSONException unused) {
                }
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r9) {
            super.onPostExecute(r9);
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            if (categoriesActivity.W) {
                Config.f12963j = "TV";
                categoriesActivity.W = false;
                Intent intent = new Intent(CategoriesActivity.this.f12350d, (Class<?>) ChannelListActivity.class);
                intent.putExtra("forFavorNot", "no");
                CategoriesActivity.this.startActivity(intent);
                return;
            }
            String[] strArr = Config.S;
            Config.f12963j = "TV";
            Config.k = strArr[5];
            Intent intent2 = new Intent(categoriesActivity.f12350d, (Class<?>) PlayStreamEPGActivity.class);
            if (strArr[1].equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                StringBuilder sb = new StringBuilder();
                c.a.a.a.a.K(categoriesActivity.v.f11752e, sb, "/live/");
                c.a.a.a.a.K(categoriesActivity.v.f11750c, sb, "/");
                StringBuilder sbU = c.a.a.a.a.u(c.a.a.a.a.n(categoriesActivity.v.f11751d, sb, "/"));
                sbU.append(strArr[2]);
                sbU.append(".");
                intent2.putExtra("streamurl", c.a.a.a.a.e(categoriesActivity.f12348b, "streamFormat", null, sbU));
            } else {
                intent2.putExtra("streamurl", strArr[1]);
            }
            intent2.putExtra("name", strArr[3]);
            intent2.putExtra("stream_id", strArr[2]);
            intent2.putExtra("position", String.valueOf(Config.T));
            categoriesActivity.f12350d.startActivity(intent2);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            if (categoriesActivity.W) {
                Config.j0 = categoriesActivity.f12348b.getString("last_profile", null);
                Config.k0 = CategoriesActivity.this.f12348b.getString("last_channel_name", null);
            }
        }
    }

    public class n implements View.OnFocusChangeListener {
        public n() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.n.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.O;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.n.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.n.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.N;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.n.setLayoutParams(layoutParams2);
        }
    }

    public class n0 extends AsyncTask<Void, Void, String> {
        public n0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) {
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(CategoriesActivity.this.v.f11752e, sb, "/server/query_user_days_left?token=");
            sb.append(Encrypt.a(CategoriesActivity.this.f12348b.getString("token", null)));
            String string = sb.toString();
            try {
                c.f.a.n5.e eVar = new c.f.a.n5.e();
                CategoriesActivity.this.G = eVar.a(string);
                String str = CategoriesActivity.this.G;
            } catch (Exception unused) {
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            String str2 = categoriesActivity.G;
            if (str2 != null) {
                categoriesActivity.G = str2.replaceAll("daysleft=", HttpUrl.FRAGMENT_ENCODE_SET);
                CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
                categoriesActivity2.G = categoriesActivity2.G.replaceAll(" ", HttpUrl.FRAGMENT_ENCODE_SET);
                CategoriesActivity categoriesActivity3 = CategoriesActivity.this;
                categoriesActivity3.G = categoriesActivity3.G.trim();
                int i2 = Integer.parseInt(CategoriesActivity.this.G);
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEE, MMM dd, yyyy");
                Date date = null;
                try {
                    date = simpleDateFormat.parse(c.a.a.a.a.p(simpleDateFormat));
                } catch (ParseException unused) {
                }
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                calendar.add(11, i2 * 24);
                TextView textView = CategoriesActivity.this.A;
                StringBuilder sbU = c.a.a.a.a.u("Expire: ");
                sbU.append(simpleDateFormat.format(calendar.getTime()));
                textView.setText(sbU.toString());
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class o implements View.OnClickListener {
        public o() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!CategoriesActivity.this.U.equals(DiskLruCache.VERSION_1)) {
                CategoriesActivity.this.b("No Notifications!");
                return;
            }
            CategoriesActivity categoriesActivity = CategoriesActivity.this;
            StringBuilder sbU = c.a.a.a.a.u("Message!\n");
            sbU.append(CategoriesActivity.this.V);
            categoriesActivity.b(sbU.toString());
        }
    }

    public class o0 extends AsyncTask<Void, Void, Void> {
        public o0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            if (!Methods.X() || Config.p != 0) {
                return null;
            }
            if (!Methods.X()) {
                Log.d("XCIPTV_TAG", "CategoriesActivity - cat_epg.xml File Not Exist......");
                return null;
            }
            Log.d("XCIPTV_TAG", "CategoriesActivity - cat_epg.xml File Exist......");
            Config.h0 = new ArrayList();
            Config.h0 = c.f.a.h5.i.a().a;
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r1) {
            super.onPostExecute(r1);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class p implements View.OnFocusChangeListener {
        public p() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.o.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.I;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.o.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.o.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.H;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.o.setLayoutParams(layoutParams2);
        }
    }

    public class q implements View.OnClickListener {
        public q() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) RecordsActivity.class);
            CategoriesActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class r implements View.OnFocusChangeListener {
        public r() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.p.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.I;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.p.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.p.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.H;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.p.setLayoutParams(layoutParams2);
        }
    }

    public class s implements View.OnClickListener {
        public s() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            CategoriesActivity.this.e();
        }
    }

    public class t implements View.OnFocusChangeListener {
        public t() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.q.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.I;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.q.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.q.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.H;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.q.setLayoutParams(layoutParams2);
        }
    }

    public class u implements View.OnClickListener {
        public u() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) OpenVPNActivity.class);
            CategoriesActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class v implements View.OnFocusChangeListener {
        public v() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.f12351e.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.L;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.f12351e.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.f12351e.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.K;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.f12351e.setLayoutParams(layoutParams2);
        }
    }

    public class w implements View.OnFocusChangeListener {
        public w() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.s.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.I;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.s.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.s.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.H;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.s.setLayoutParams(layoutParams2);
        }
    }

    public class x implements View.OnClickListener {
        public x() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intent intent = new Intent(CategoriesActivity.this, (Class<?>) ProgramRemindersActivity.class);
            CategoriesActivity.this.startActivity(intent);
            intent.addFlags(67108864);
            CategoriesActivity.this.startActivity(intent);
        }
    }

    public class y implements View.OnFocusChangeListener {
        public y() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) CategoriesActivity.this.t.getLayoutParams();
                CategoriesActivity categoriesActivity = CategoriesActivity.this;
                int i2 = categoriesActivity.I;
                layoutParams.height = i2;
                layoutParams.width = i2;
                categoriesActivity.t.setLayoutParams(layoutParams);
                return;
            }
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) CategoriesActivity.this.t.getLayoutParams();
            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
            int i3 = categoriesActivity2.H;
            layoutParams2.height = i3;
            layoutParams2.width = i3;
            categoriesActivity2.t.setLayoutParams(layoutParams2);
        }
    }

    public class z extends BroadcastReceiver {

        public class a implements Runnable {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ Intent f12391b;

            public a(Intent intent) {
                this.f12391b = intent;
            }

            @Override // java.lang.Runnable
            public void run() {
                if (this.f12391b.hasExtra("what")) {
                    String stringExtra = this.f12391b.getStringExtra("what");
                    if (stringExtra.equals("msg")) {
                        if (!this.f12391b.getStringExtra("success").equals(DiskLruCache.VERSION_1)) {
                            CategoriesActivity categoriesActivity = CategoriesActivity.this;
                            categoriesActivity.U = "0";
                            categoriesActivity.o.setBackgroundResource(R.drawable.cat_notification_no);
                            return;
                        } else {
                            CategoriesActivity categoriesActivity2 = CategoriesActivity.this;
                            categoriesActivity2.U = DiskLruCache.VERSION_1;
                            categoriesActivity2.V = this.f12391b.getStringExtra("msg_txt");
                            CategoriesActivity.this.o.setBackgroundResource(R.drawable.cat_notification_yes);
                            return;
                        }
                    }
                    if (!stringExtra.equals("pr") || CategoriesActivity.this.isFinishing()) {
                        return;
                    }
                    CategoriesActivity categoriesActivity3 = CategoriesActivity.this;
                    String stringExtra2 = this.f12391b.getStringExtra("title");
                    String stringExtra3 = this.f12391b.getStringExtra("desc");
                    String stringExtra4 = this.f12391b.getStringExtra("time");
                    View viewInflate = LayoutInflater.from(categoriesActivity3.f12350d).inflate(R.layout.xciptv_dialog_program_reminder_popup, (ViewGroup) null);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(categoriesActivity3.f12350d).create();
                    TextView textView = (TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title);
                    TextView textView2 = (TextView) viewInflate.findViewById(R.id.txt_desc);
                    TextView textView3 = (TextView) viewInflate.findViewById(R.id.txt_time);
                    textView.setText(stringExtra2);
                    textView2.setText(stringExtra3);
                    textView3.setText(stringExtra4);
                    Button button = (Button) viewInflate.findViewById(R.id.button_yes);
                    button.setOnClickListener(new c.f.a.d0(categoriesActivity3, alertDialogCreate));
                    ((Button) viewInflate.findViewById(R.id.button_no)).setOnClickListener(new c.f.a.e0(categoriesActivity3, alertDialogCreate));
                    button.setFocusable(true);
                    button.requestFocus();
                    alertDialogCreate.show();
                }
            }
        }

        public z() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            CategoriesActivity.this.runOnUiThread(new a(intent));
        }
    }

    public static boolean d(Context context, int i2) {
        Iterator<JobInfo> it = ((JobScheduler) context.getSystemService("jobscheduler")).getAllPendingJobs().iterator();
        while (it.hasNext()) {
            if (it.next().getId() == i2) {
                return true;
            }
        }
        return false;
    }

    public static void f(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Config.f12959f, 0);
        if (sharedPreferences.contains("whichPanel")) {
            Config.O = sharedPreferences.getString("whichPanel", null);
        }
        if (sharedPreferences.contains("bg_epg_update")) {
            if (Config.K.equals("yes")) {
                Config.J = "yes";
            } else {
                Config.J = sharedPreferences.getString("bg_epg_update", null);
            }
        }
        if (Config.J.equals("yes")) {
            if (Config.O.equals("xtreamcodes")) {
                if (((JobScheduler) context.getSystemService("jobscheduler")).schedule(new JobInfo.Builder(c.e.b.d.j.AppCompatTheme_windowMinWidthMinor, new ComponentName(context, (Class<?>) XCEPGJobService.class)).setRequiresCharging(true).setRequiredNetworkType(1).setPersisted(true).setPeriodic(3600000L).build()) == 1) {
                    Log.d("XCIPTV_TAG", "CategoriesActivity - Job scheduled");
                    return;
                } else {
                    Log.d("XCIPTV_TAG", "CategoriesActivity - Job scheduling failed");
                    return;
                }
            }
            if (Config.O.equals("ezserver")) {
                if (((JobScheduler) context.getSystemService("jobscheduler")).schedule(new JobInfo.Builder(c.e.b.d.j.AppCompatTheme_windowMinWidthMinor, new ComponentName(context, (Class<?>) EZServerEPGJobService.class)).setRequiresCharging(true).setRequiredNetworkType(1).setPersisted(true).setPeriodic(3600000L).build()) == 1) {
                    Log.d("XCIPTV_TAG", "CategoriesActivity - Job scheduled");
                } else {
                    Log.d("XCIPTV_TAG", "CategoriesActivity - Job scheduling failed");
                }
            }
        }
    }

    public final void b(String str) {
        View viewInflate = LayoutInflater.from(this.f12350d).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12350d).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText(this.f12350d.getString(R.string.xc_ok));
        button.setOnClickListener(new c0(alertDialogCreate));
        alertDialogCreate.show();
    }

    public final void c() {
        int iJ;
        if (Config.O.equals("ezserver")) {
            this.f12351e.setVisibility(0);
            this.f12356j.setVisibility(8);
            this.f12352f.setVisibility(0);
            this.k.setVisibility(0);
            this.f12354h.setVisibility(8);
            this.f12353g.setVisibility(8);
            this.l.setVisibility(0);
            this.m.setVisibility(0);
            this.n.setVisibility(0);
            this.r.setVisibility(8);
            this.z.setVisibility(8);
        } else if (Config.O.equals("m3u")) {
            this.f12351e.setVisibility(8);
            this.f12356j.setVisibility(8);
            this.f12352f.setVisibility(8);
            this.k.setVisibility(8);
            this.f12354h.setVisibility(8);
            this.f12353g.setVisibility(8);
            this.l.setVisibility(0);
            this.m.setVisibility(0);
            this.n.setVisibility(0);
            this.r.setVisibility(0);
            this.z.setVisibility(8);
        }
        if (!this.f12348b.contains("whichplayer")) {
            Config.n = this.f12348b.getString("player", null);
        } else if (this.f12348b.getString("whichplayer", null).equals("EXO")) {
            Config.n = "EXO";
        } else {
            Config.n = "VLC";
        }
        c.a.a.a.a.L(c.a.a.a.a.u("CategoriesActivity - Player--- "), Config.n, "XCIPTV_TAG");
        if (this.f12348b.contains("video_resize")) {
            this.f12348b.getString("video_resize", null);
        }
        if (this.f12348b.getString("XCIPTV_WHICH_PORTAL_SELECTED", null).equals(DiskLruCache.VERSION_1)) {
            if (this.f12348b.getString("btn_live", null).equals("No")) {
                this.f12351e.setVisibility(8);
            } else {
                this.f12351e.setVisibility(0);
            }
            if (this.f12348b.getString("btn_epg", null).equals("No")) {
                this.f12356j.setVisibility(8);
            } else {
                this.f12356j.setVisibility(0);
            }
            if (this.f12348b.getString("btn_vod", null).equals("No")) {
                this.f12352f.setVisibility(8);
            } else {
                this.f12352f.setVisibility(0);
            }
            if (this.f12348b.getString("btn_series", null).equals("No")) {
                this.k.setVisibility(8);
            } else {
                this.k.setVisibility(0);
            }
            if (this.f12348b.getString("btn_radio", null).equals("No")) {
                this.f12354h.setVisibility(8);
            } else {
                this.f12354h.setVisibility(0);
            }
            if (this.f12348b.getString("btn_catchup", null).equals("No")) {
                this.f12353g.setVisibility(8);
            } else {
                this.f12353g.setVisibility(0);
            }
            if (this.f12348b.getString("btn_account", null).equals("no")) {
                this.l.setVisibility(8);
            } else {
                this.l.setVisibility(0);
            }
            if (this.f12348b.getString("ms", null).equals("no")) {
                this.m.setVisibility(8);
            } else {
                this.m.setVisibility(0);
            }
            if (this.f12348b.getString("btn_fav", null).equals("no")) {
                this.n.setVisibility(8);
            } else {
                this.n.setVisibility(0);
            }
        } else if (this.f12348b.getString("XCIPTV_WHICH_PORTAL_SELECTED", null).equals("2")) {
            if (this.f12348b.getString("btn_live2", null).equals("No")) {
                this.f12351e.setVisibility(8);
            } else {
                this.f12351e.setVisibility(0);
            }
            if (this.f12348b.getString("btn_epg2", null).equals("No")) {
                this.f12356j.setVisibility(8);
            } else {
                this.f12356j.setVisibility(0);
            }
            if (this.f12348b.getString("btn_vod2", null).equals("No")) {
                this.f12352f.setVisibility(8);
            } else {
                this.f12352f.setVisibility(0);
            }
            if (this.f12348b.getString("btn_series2", null).equals("No")) {
                this.k.setVisibility(8);
            } else {
                this.k.setVisibility(0);
            }
            if (this.f12348b.getString("btn_radio2", null).equals("No")) {
                this.f12354h.setVisibility(8);
            } else {
                this.f12354h.setVisibility(0);
            }
            if (this.f12348b.getString("btn_catchup2", null).equals("No")) {
                this.f12353g.setVisibility(8);
            } else {
                this.f12353g.setVisibility(0);
            }
            if (this.f12348b.getString("btn_account", null).equals("no")) {
                this.l.setVisibility(8);
            } else {
                this.l.setVisibility(0);
            }
            if (this.f12348b.getString("ms", null).equals("no")) {
                this.m.setVisibility(8);
            } else {
                this.m.setVisibility(0);
            }
            if (this.f12348b.getString("btn_fav", null).equals("no")) {
                this.n.setVisibility(8);
            } else {
                this.n.setVisibility(0);
            }
        } else if (this.f12348b.getString("XCIPTV_WHICH_PORTAL_SELECTED", null).equals("3")) {
            if (this.f12348b.getString("btn_live3", null).equals("No")) {
                this.f12351e.setVisibility(8);
            } else {
                this.f12351e.setVisibility(0);
            }
            if (this.f12348b.getString("btn_epg3", null).equals("No")) {
                this.f12356j.setVisibility(8);
            } else {
                this.f12356j.setVisibility(0);
            }
            if (this.f12348b.getString("btn_vod3", null).equals("No")) {
                this.f12352f.setVisibility(8);
            } else {
                this.f12352f.setVisibility(0);
            }
            if (this.f12348b.getString("btn_series3", null).equals("No")) {
                this.k.setVisibility(8);
            } else {
                this.k.setVisibility(0);
            }
            if (this.f12348b.getString("btn_radio3", null).equals("No")) {
                this.f12354h.setVisibility(8);
            } else {
                this.f12354h.setVisibility(0);
            }
            if (this.f12348b.getString("btn_catchup3", null).equals("No")) {
                this.f12353g.setVisibility(8);
            } else {
                this.f12353g.setVisibility(0);
            }
            if (this.f12348b.getString("btn_account", null).equals("no")) {
                this.l.setVisibility(8);
            } else {
                this.l.setVisibility(0);
            }
            if (this.f12348b.getString("ms", null).equals("no")) {
                this.m.setVisibility(8);
            } else {
                this.m.setVisibility(0);
            }
            if (this.f12348b.getString("btn_fav", null).equals("no")) {
                this.n.setVisibility(8);
            } else {
                this.n.setVisibility(0);
            }
        } else if (this.f12348b.getString("XCIPTV_WHICH_PORTAL_SELECTED", null).equals("4")) {
            if (this.f12348b.getString("btn_live4", null).equals("No")) {
                this.f12351e.setVisibility(8);
            } else {
                this.f12351e.setVisibility(0);
            }
            if (this.f12348b.getString("btn_epg4", null).equals("No")) {
                this.f12356j.setVisibility(8);
            } else {
                this.f12356j.setVisibility(0);
            }
            if (this.f12348b.getString("btn_vod4", null).equals("No")) {
                this.f12352f.setVisibility(8);
            } else {
                this.f12352f.setVisibility(0);
            }
            if (this.f12348b.getString("btn_series4", null).equals("No")) {
                this.k.setVisibility(8);
            } else {
                this.k.setVisibility(0);
            }
            if (this.f12348b.getString("btn_radio4", null).equals("No")) {
                this.f12354h.setVisibility(8);
            } else {
                this.f12354h.setVisibility(0);
            }
            if (this.f12348b.getString("btn_catchup4", null).equals("No")) {
                this.f12353g.setVisibility(8);
            } else {
                this.f12353g.setVisibility(0);
            }
            if (this.f12348b.getString("btn_account", null).equals("no")) {
                this.l.setVisibility(8);
            } else {
                this.l.setVisibility(0);
            }
            if (this.f12348b.getString("ms", null).equals("no")) {
                this.m.setVisibility(8);
            } else {
                this.m.setVisibility(0);
            }
            if (this.f12348b.getString("btn_fav", null).equals("no")) {
                this.n.setVisibility(8);
            } else {
                this.n.setVisibility(0);
            }
        } else if (this.f12348b.getString("XCIPTV_WHICH_PORTAL_SELECTED", null).equals("5")) {
            if (this.f12348b.getString("btn_live5", null).equals("No")) {
                this.f12351e.setVisibility(8);
            } else {
                this.f12351e.setVisibility(0);
            }
            if (this.f12348b.getString("btn_epg5", null).equals("No")) {
                this.f12356j.setVisibility(8);
            } else {
                this.f12356j.setVisibility(0);
            }
            if (this.f12348b.getString("btn_vod5", null).equals("No")) {
                this.f12352f.setVisibility(8);
            } else {
                this.f12352f.setVisibility(0);
            }
            if (this.f12348b.getString("btn_series5", null).equals("No")) {
                this.k.setVisibility(8);
            } else {
                this.k.setVisibility(0);
            }
            if (this.f12348b.getString("btn_radio5", null).equals("No")) {
                this.f12354h.setVisibility(8);
            } else {
                this.f12354h.setVisibility(0);
            }
            if (this.f12348b.getString("btn_catchup5", null).equals("No")) {
                this.f12353g.setVisibility(8);
            } else {
                this.f12353g.setVisibility(0);
            }
            if (this.f12348b.getString("btn_account", null).equals("no")) {
                this.l.setVisibility(8);
            } else {
                this.l.setVisibility(0);
            }
            if (this.f12348b.getString("ms", null).equals("no")) {
                this.m.setVisibility(8);
            } else {
                this.m.setVisibility(0);
            }
            if (this.f12348b.getString("btn_fav", null).equals("no")) {
                this.n.setVisibility(8);
            } else {
                this.n.setVisibility(0);
            }
        }
        if (Config.f12955b.equals("yes")) {
            this.f12351e.setVisibility(0);
            this.f12356j.setVisibility(0);
            this.f12352f.setVisibility(0);
            this.k.setVisibility(0);
            this.f12354h.setVisibility(0);
            this.f12353g.setVisibility(0);
            this.l.setVisibility(0);
            this.m.setVisibility(0);
            this.n.setVisibility(0);
            this.r.setVisibility(8);
        } else if (Config.O.equals("xtreamcodes")) {
            String string = this.f12348b.getString("exp_date", null);
            this.S = string;
            if (string.equals("null") || this.S.isEmpty() || this.S.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                this.S = "No Expiration";
            } else {
                this.S = Methods.w(this.f12348b.getString("exp_date", null));
            }
            if (this.f12348b.getString("show_expire", null).equals("yes")) {
                TextView textView = this.A;
                StringBuilder sbU = c.a.a.a.a.u("Expire: ");
                sbU.append(this.S);
                textView.setText(sbU.toString());
            } else {
                this.A.setVisibility(8);
            }
        }
        if (Config.O.equals("ezserver")) {
            this.A.setVisibility(0);
            new n0(null).execute(new Void[0]);
        }
        if (Config.q0) {
            if (this.f12348b.contains("admob_banner_id")) {
                if (!this.f12348b.getString("admob_banner_id", null).equals("no")) {
                    this.a0.setVisibility(0);
                    final a0 a0Var = new a0();
                    final ao2 ao2VarE = ao2.e();
                    synchronized (ao2VarE.f6100b) {
                        if (ao2VarE.f6102d) {
                            ao2.e().a.add(a0Var);
                        } else if (ao2VarE.f6103e) {
                            ao2VarE.a();
                        } else {
                            ao2VarE.f6102d = true;
                            ao2.e().a.add(a0Var);
                            try {
                                if (xa.f10416b == null) {
                                    xa.f10416b = new xa();
                                }
                                xa.f10416b.b(this, null);
                                ao2VarE.d(this);
                                ao2VarE.f6101c.o4(ao2VarE.new a(null));
                                ao2VarE.f6101c.d1(new gb());
                                ao2VarE.f6101c.V();
                                ao2VarE.f6101c.y8(null, new c.e.b.c.f.b(new Runnable(ao2VarE, this) { // from class: c.e.b.c.i.a.zn2

                                    /* JADX INFO: renamed from: b, reason: collision with root package name */
                                    public final ao2 f10840b;

                                    /* JADX INFO: renamed from: c, reason: collision with root package name */
                                    public final Context f10841c;

                                    {
                                        this.f10840b = ao2VarE;
                                        this.f10841c = this;
                                    }

                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        ao2 ao2Var = this.f10840b;
                                        Context context = this.f10841c;
                                        synchronized (ao2Var.f6100b) {
                                            if (ao2Var.f6104f != null) {
                                                return;
                                            }
                                            ao2Var.f6104f = new vh(context, new ml2(nl2.f8674j.f8675b, context, new gb()).b(context, false));
                                        }
                                    }
                                }));
                                if (ao2VarE.f6105g.a != -1 || ao2VarE.f6105g.f5286b != -1) {
                                    try {
                                        ao2VarE.f6101c.N1(new c.e.b.c.i.a.f(ao2VarE.f6105g));
                                    } catch (RemoteException e2) {
                                        c.e.b.c.i.a.e0.f2("Unable to set request configuration parcel.", e2);
                                    }
                                }
                                c.e.b.c.i.a.a0.a(this);
                                if (!((Boolean) nl2.f8674j.f8679f.a(c.e.b.c.i.a.a0.y2)).booleanValue() && !ao2VarE.b().endsWith("0")) {
                                    c.e.b.c.i.a.e0.A2("Google Mobile Ads SDK initialization functionality unavailable for this session. Ad requests can be made at any time.");
                                    ao2VarE.f6106h = new c.e.b.c.a.x.b(ao2VarE) { // from class: c.e.b.c.i.a.bo2
                                    };
                                    qn.f9133b.post(new Runnable(ao2VarE, a0Var) { // from class: c.e.b.c.i.a.co2

                                        /* JADX INFO: renamed from: b, reason: collision with root package name */
                                        public final ao2 f6512b;

                                        /* JADX INFO: renamed from: c, reason: collision with root package name */
                                        public final c.e.b.c.a.x.c f6513c;

                                        {
                                            this.f6512b = ao2VarE;
                                            this.f6513c = a0Var;
                                        }

                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            this.f6513c.a(this.f6512b.f6106h);
                                        }
                                    });
                                }
                            } catch (RemoteException e3) {
                                c.e.b.c.i.a.e0.j2("MobileAdsSettingManager initialization failed", e3);
                            }
                        }
                    }
                    this.b0 = (AdView) findViewById(R.id.adView);
                    this.b0.a(new c.e.b.c.a.e.a().a());
                    this.b0.setAdListener(new b0());
                } else if (Config.f12955b.equals("yes")) {
                    this.z.setVisibility(0);
                }
            }
        } else if (Config.f12955b.equals("yes")) {
            this.z.setVisibility(0);
        }
        if (!this.f12348b.contains("tvvodseries_dl_time") || Config.q.equals("yes")) {
            e();
        } else {
            try {
                Date date = this.D.parse(this.R);
                Date date2 = this.D.parse(this.f12348b.getString("tvvodseries_dl_time", null));
                Log.d("XCIPTV_TAG", "-----tvvodseries_dl_time----" + this.f12348b.getString("tvvodseries_dl_time", null));
                Log.d("XCIPTV_TAG", "-----now----" + this.R);
                iJ = Methods.j(date2, date);
            } catch (ParseException unused) {
                iJ = 0;
            }
            if (iJ > 12) {
                e();
            } else {
                StringBuilder sbU2 = c.a.a.a.a.u("CategoriesActivity - TV VOD Sereis - Content updated less than 6 hrs ago.");
                sbU2.append(String.valueOf(iJ));
                Log.v("XCIPTV_TAG", sbU2.toString());
                if (this.f12348b.contains("load_last_channel") && this.f12348b.getString("load_last_channel", null).equals("yes")) {
                    if (this.f12348b.contains("last_profile")) {
                        if (this.f12348b.getString("last_profile", null).equals(Config.y) && !i0 && this.f12348b.contains("last_channel_name")) {
                            Config.i0 = true;
                            i0 = true;
                            this.W = true;
                            new m0(null).execute(new Void[0]);
                        }
                    } else if (!i0 && this.f12348b.contains("last_channel_name")) {
                        Config.i0 = true;
                        i0 = true;
                        this.W = true;
                        new m0(null).execute(new Void[0]);
                    }
                }
            }
        }
        this.f12351e.requestFocus();
    }

    public final void e() {
        if (this.f12348b.contains("whichPanel")) {
            Config.O = this.f12348b.getString("whichPanel", null);
        }
        if (Config.p != 0) {
            Toast.makeText(this.f12350d, "Background Update Process is running!", 1).show();
            return;
        }
        if (Config.O.equals("xtreamcodes")) {
            Methods.m(this.f12350d, "no");
            startActivity(new Intent(this, (Class<?>) XCUpdateContents.class));
        } else if (Config.O.equals("ezserver")) {
            startActivity(new Intent(this, (Class<?>) EZServerUpdateContents.class));
        } else if (Config.O.equals("m3u")) {
            startActivity(new Intent(this, (Class<?>) M3UUpdateContents.class));
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        View viewInflate = LayoutInflater.from(this.f12350d).inflate(R.layout.xciptv_dialog, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12350d).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(R.string.are_you_sure_you_want_to_exit);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText(this.f12350d.getString(R.string.xc_yes));
        button.setOnClickListener(new c.f.a.b0(this, alertDialogCreate));
        Button button2 = (Button) viewInflate.findViewById(R.id.button_no);
        button2.setText(this.f12350d.getString(R.string.xc_no));
        button2.setOnClickListener(new c.f.a.c0(this, alertDialogCreate));
        alertDialogCreate.show();
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Configuration configuration = getResources().getConfiguration();
        configuration.fontScale = 1.0f;
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        displayMetrics.scaledDensity = configuration.fontScale * displayMetrics.density;
        getBaseContext().getResources().updateConfiguration(configuration, displayMetrics);
        if (Config.P.equals("theme_1")) {
            setContentView(R.layout.activity_categories_theme_1);
        } else if (Config.P.equals("theme_2")) {
            setContentView(R.layout.activity_categories_theme_2);
        } else if (Config.P.equals("theme_3")) {
            setContentView(R.layout.activity_categories_theme_3);
        } else {
            setContentView(R.layout.activity_categories);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = 1;
            getWindow().addFlags(67108864);
            getWindow().setAttributes(attributes);
        }
        IntentFilter intentFilter = new IntentFilter("finish_alert");
        k0 k0Var = new k0();
        this.T = k0Var;
        registerReceiver(k0Var, intentFilter);
        this.f12348b = this.f12350d.getSharedPreferences(Config.f12959f, 0);
        d0 = getApplicationContext().getPackageName();
        SharedPreferences.Editor editorEdit = this.f12348b.edit();
        this.f12349c = editorEdit;
        editorEdit.putString("bi", Encrypt.c(d0));
        this.f12349c.apply();
        this.f12349c.commit();
        this.u = new c.f.a.g5.b(this.f12350d);
        this.x = new c.f.a.g5.e(this.f12350d);
        if (this.f12348b.contains("xciptv_profile")) {
            Config.y = this.f12348b.getString("xciptv_profile", null);
        }
        this.w = new c.f.a.g5.h(this.f12350d);
        new c.f.a.g5.c(this.f12350d);
        ImageView imageView = (ImageView) findViewById(R.id.img_foolter_logo);
        this.z = imageView;
        imageView.setVisibility(8);
        FrameLayout frameLayout = (FrameLayout) findViewById(R.id.layout_admob_banner);
        this.a0 = frameLayout;
        frameLayout.setVisibility(8);
        this.b0 = (AdView) findViewById(R.id.adView);
        this.f12355i = (ImageButton) findViewById(R.id.btn_settings_ct);
        this.f12356j = (ImageButton) findViewById(R.id.btn_epg_ct);
        this.f12351e = (ImageButton) findViewById(R.id.btn_tv_ct);
        this.f12352f = (ImageButton) findViewById(R.id.btn_movies_ct);
        this.k = (ImageButton) findViewById(R.id.btn_series_ct);
        this.f12354h = (ImageButton) findViewById(R.id.btn_radio_ct);
        this.f12353g = (ImageButton) findViewById(R.id.btn_vod_ct);
        this.l = (ImageButton) findViewById(R.id.btn_accounts);
        this.m = (ImageButton) findViewById(R.id.btn_multiscreen);
        this.n = (ImageButton) findViewById(R.id.btn_favorites);
        this.p = (ImageButton) findViewById(R.id.btn_records);
        this.o = (ImageButton) findViewById(R.id.btn_noti_ct);
        this.q = (ImageButton) findViewById(R.id.btn_update);
        this.s = (ImageButton) findViewById(R.id.btn_vpn);
        this.t = (ImageButton) findViewById(R.id.btn_pr);
        this.r = (ImageButton) findViewById(R.id.btn_all_streams);
        this.f12356j.setVisibility(8);
        this.f12351e.setVisibility(8);
        this.f12352f.setVisibility(8);
        this.k.setVisibility(8);
        this.f12354h.setVisibility(8);
        this.f12353g.setVisibility(8);
        this.l.setVisibility(8);
        this.m.setVisibility(8);
        this.n.setVisibility(8);
        this.r.setVisibility(8);
        this.A = (TextView) findViewById(R.id.txt_expire);
        this.B = (TextView) findViewById(R.id.txt_date_ch);
        this.C = (TextView) findViewById(R.id.txt_time_ch);
        this.y = (FrameLayout) findViewById(R.id.layout_footer);
        if (this.f12348b.contains("time_format") && this.f12348b.getString("time_format", null).equals("24")) {
            Config.M = "24";
        }
        if (this.f12348b.contains("btn_pr") && this.f12348b.getString("btn_pr", null).equals("no")) {
            this.t.setVisibility(8);
        }
        if (this.f12348b.contains("btn_rec") && this.f12348b.getString("btn_rec", null).equals("no")) {
            this.p.setVisibility(8);
        }
        if (this.f12348b.contains("btn_vpn") && this.f12348b.getString("btn_vpn", null).equals("no")) {
            this.s.setVisibility(8);
        }
        if (this.f12348b.contains("btn_noti") && this.f12348b.getString("btn_noti", null).equals("no")) {
            this.o.setVisibility(8);
        }
        if (this.f12348b.contains("btn_update") && this.f12348b.getString("btn_update", null).equals("no")) {
            this.q.setVisibility(8);
        }
        if (!Config.O.equals("m3u")) {
            c.f.a.j5.l lVarU = this.u.U(Config.y);
            this.v = lVarU;
            Config.z = lVarU.a;
            String str = lVarU.f11752e;
            Config.A = str;
            Config.B = lVarU.f11750c;
            Config.C = lVarU.f11751d;
            String strA = Encrypt.a(str);
            this.f12349c = this.f12348b.edit();
            if (!this.f12348b.contains("XCIPTV_WHICH_PORTAL_SELECTED")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", DiskLruCache.VERSION_1);
            } else if (this.f12348b.getString("portal", null).equals(strA) && this.v.f11749b.contains("PANEL 1")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", DiskLruCache.VERSION_1);
            } else if (this.f12348b.getString("portal2", null).equals(strA) && this.v.f11749b.contains("PANEL 2")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", "2");
            } else if (this.f12348b.getString("portal3", null).equals(strA) && this.v.f11749b.contains("PANEL 3")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", "3");
            } else if (this.f12348b.getString("portal3", null).equals(strA) && this.v.f11749b.contains("PANEL 4")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", "4");
            } else if (this.f12348b.getString("portal3", null).equals(strA) && this.v.f11749b.contains("PANEL 5")) {
                this.f12349c.putString("XCIPTV_WHICH_PORTAL_SELECTED", "5");
            }
            this.f12349c.apply();
            this.f12349c.commit();
        }
        DisplayMetrics displayMetrics2 = this.f12350d.getResources().getDisplayMetrics();
        e0 = displayMetrics2.heightPixels;
        f0 = displayMetrics2.widthPixels;
        int i2 = displayMetrics2.densityDpi / 160;
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics2);
        g0 = displayMetrics2.heightPixels;
        h0 = displayMetrics2.widthPixels;
        int i3 = e0 / 9;
        ImageView imageView2 = (ImageView) findViewById(R.id.img_logo);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) imageView2.getLayoutParams();
        int i4 = e0;
        layoutParams.height = (int) (((double) (i4 / 3)) * 0.5d);
        layoutParams.width = (int) (((double) (i4 / 3)) * 0.5d);
        layoutParams.setMargins(0, (int) (((double) (i4 / 3)) * 0.12d), 0, 0);
        imageView2.setLayoutParams(layoutParams);
        int i5 = e0;
        this.H = i5 / 13;
        this.I = (int) (((double) (i5 / 13)) * 1.5d);
        if (Config.P.equals("theme_2")) {
            int i6 = e0;
            this.J = i6 / 4;
            this.M = (int) (((double) (i6 / 4)) * 1.15d);
            this.K = (int) (((double) i6) / 2.4d);
            this.L = (int) ((((double) i6) / 2.4d) * 1.15d);
            int i7 = (int) (((double) (i6 / 4)) * 0.4d);
            this.N = i7;
            int i8 = (int) (((double) (i6 / 4)) * 0.5d);
            this.O = i8;
            this.P = i7;
            this.Q = i8;
        } else if (Config.P.equals("theme_3")) {
            int i9 = e0;
            this.K = (int) (((double) i9) / 2.5d);
            this.L = (int) ((((double) i9) / 2.5d) * 1.15d);
            int i10 = i9 / 4;
            this.J = i10;
            int i11 = (int) (((double) (i9 / 4)) * 1.15d);
            this.M = i11;
            this.P = i10;
            this.Q = i11;
            this.N = (int) (((double) (i9 / 4)) * 0.4d);
            this.O = (int) (((double) (i9 / 4)) * 0.5d);
        } else {
            int i12 = e0;
            int i13 = i12 / 3;
            this.J = i13;
            int i14 = (int) (((double) (i12 / 3)) * 1.15d);
            this.M = i14;
            this.K = i13;
            this.L = i14;
            this.P = i13;
            this.Q = i14;
            this.N = (int) (((double) (i12 / 3)) * 0.4d);
            this.O = (int) (((double) (i12 / 3)) * 0.5d);
        }
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.a0.getLayoutParams();
        int i15 = this.N;
        layoutParams2.height = i15;
        layoutParams2.width = (int) (((double) i15) * 5.5d);
        this.a0.setLayoutParams(layoutParams2);
        LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) this.f12351e.getLayoutParams();
        int i16 = this.K;
        layoutParams3.height = i16;
        layoutParams3.width = i16;
        this.f12351e.setLayoutParams(layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) this.f12356j.getLayoutParams();
        int i17 = this.P;
        layoutParams4.height = i17;
        layoutParams4.width = i17;
        this.f12356j.setLayoutParams(layoutParams4);
        LinearLayout.LayoutParams layoutParams5 = (LinearLayout.LayoutParams) this.f12352f.getLayoutParams();
        int i18 = this.J;
        layoutParams5.height = i18;
        layoutParams5.width = i18;
        this.f12352f.setLayoutParams(layoutParams5);
        LinearLayout.LayoutParams layoutParams6 = (LinearLayout.LayoutParams) this.k.getLayoutParams();
        int i19 = this.J;
        layoutParams6.height = i19;
        layoutParams6.width = i19;
        this.k.setLayoutParams(layoutParams6);
        FrameLayout.LayoutParams layoutParams7 = (FrameLayout.LayoutParams) this.y.getLayoutParams();
        layoutParams7.height = (int) (((double) (e0 / 3)) * 0.6d);
        this.y.setLayoutParams(layoutParams7);
        LinearLayout.LayoutParams layoutParams8 = (LinearLayout.LayoutParams) this.f12354h.getLayoutParams();
        int i20 = this.N;
        layoutParams8.height = i20;
        layoutParams8.width = i20;
        this.f12354h.setLayoutParams(layoutParams8);
        LinearLayout.LayoutParams layoutParams9 = (LinearLayout.LayoutParams) this.f12353g.getLayoutParams();
        int i21 = this.N;
        layoutParams9.height = i21;
        layoutParams9.width = i21;
        this.f12353g.setLayoutParams(layoutParams9);
        LinearLayout.LayoutParams layoutParams10 = (LinearLayout.LayoutParams) this.f12355i.getLayoutParams();
        int i22 = this.N;
        layoutParams10.height = i22;
        layoutParams10.width = i22;
        this.f12355i.setLayoutParams(layoutParams10);
        LinearLayout.LayoutParams layoutParams11 = (LinearLayout.LayoutParams) this.l.getLayoutParams();
        int i23 = this.N;
        layoutParams11.height = i23;
        layoutParams11.width = i23;
        this.l.setLayoutParams(layoutParams11);
        LinearLayout.LayoutParams layoutParams12 = (LinearLayout.LayoutParams) this.m.getLayoutParams();
        int i24 = this.N;
        layoutParams12.height = i24;
        layoutParams12.width = i24;
        this.m.setLayoutParams(layoutParams12);
        LinearLayout.LayoutParams layoutParams13 = (LinearLayout.LayoutParams) this.n.getLayoutParams();
        int i25 = this.N;
        layoutParams13.height = i25;
        layoutParams13.width = i25;
        this.n.setLayoutParams(layoutParams13);
        LinearLayout.LayoutParams layoutParams14 = (LinearLayout.LayoutParams) this.p.getLayoutParams();
        int i26 = this.H;
        layoutParams14.height = i26;
        layoutParams14.width = i26;
        this.p.setLayoutParams(layoutParams14);
        LinearLayout.LayoutParams layoutParams15 = (LinearLayout.LayoutParams) this.o.getLayoutParams();
        int i27 = this.H;
        layoutParams15.height = i27;
        layoutParams15.width = i27;
        this.o.setLayoutParams(layoutParams15);
        LinearLayout.LayoutParams layoutParams16 = (LinearLayout.LayoutParams) this.q.getLayoutParams();
        int i28 = this.H;
        layoutParams16.height = i28;
        layoutParams16.width = i28;
        this.q.setLayoutParams(layoutParams16);
        LinearLayout.LayoutParams layoutParams17 = (LinearLayout.LayoutParams) this.s.getLayoutParams();
        int i29 = this.H;
        layoutParams17.height = i29;
        layoutParams17.width = i29;
        this.s.setLayoutParams(layoutParams17);
        LinearLayout.LayoutParams layoutParams18 = (LinearLayout.LayoutParams) this.t.getLayoutParams();
        int i30 = this.H;
        layoutParams18.height = i30;
        layoutParams18.width = i30;
        this.t.setLayoutParams(layoutParams18);
        LinearLayout.LayoutParams layoutParams19 = (LinearLayout.LayoutParams) this.r.getLayoutParams();
        layoutParams19.height = this.J;
        layoutParams19.width = (int) (((double) e0) / 1.5d);
        this.r.setLayoutParams(layoutParams19);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        this.D = simpleDateFormat;
        this.R = c.a.a.a.a.p(simpleDateFormat);
        this.f12351e.setOnClickListener(new k());
        this.f12351e.setOnFocusChangeListener(new v());
        this.f12356j.setOnClickListener(new d0());
        this.f12356j.setOnFocusChangeListener(new e0());
        this.f12352f.setOnClickListener(new f0());
        this.f12352f.setOnFocusChangeListener(new g0());
        this.k.setOnClickListener(new h0());
        this.k.setOnFocusChangeListener(new i0());
        this.f12353g.setOnClickListener(new j0());
        this.f12353g.setOnFocusChangeListener(new a());
        this.r.setOnClickListener(new b());
        this.r.setOnFocusChangeListener(new c());
        this.f12354h.setOnClickListener(new d());
        this.f12354h.setOnFocusChangeListener(new e());
        this.f12355i.setOnClickListener(new f());
        this.f12355i.setOnFocusChangeListener(new g());
        this.l.setOnClickListener(new h());
        this.l.setOnFocusChangeListener(new i());
        this.m.setOnClickListener(new j());
        this.m.setOnFocusChangeListener(new l());
        this.n.setOnClickListener(new m());
        this.n.setOnFocusChangeListener(new n());
        this.o.setOnClickListener(new o());
        this.o.setOnFocusChangeListener(new p());
        this.p.setOnClickListener(new q());
        this.p.setOnFocusChangeListener(new r());
        this.q.setOnClickListener(new s());
        this.q.setOnFocusChangeListener(new t());
        this.s.setOnClickListener(new u());
        this.s.setOnFocusChangeListener(new w());
        this.t.setOnClickListener(new x());
        this.t.setOnFocusChangeListener(new y());
        if (!this.f12348b.contains("pc_lock")) {
            SharedPreferences.Editor editorEdit2 = this.f12348b.edit();
            this.f12349c = editorEdit2;
            editorEdit2.putString("pc_lock", "no");
            this.f12349c.apply();
            this.f12349c.commit();
            Config.m = "unlokced";
        } else if (this.f12348b.getString("pc_lock", null).equals("no")) {
            Config.m = "unlokced";
        } else {
            Config.m = "locked";
        }
        if (this.f12348b.contains("parental_contorl")) {
            Config.l = this.f12348b.getString("parental_contorl", null);
        }
        if (this.f12348b.getString("apkautoupdate", null).equals("yes") && !this.f12348b.getString("apkurl", null).equals("no") && this.f12348b.contains("version_code")) {
            String string = this.f12348b.getString("version_code", null);
            Config.n = string;
            if (591 < Integer.parseInt(string)) {
                StatFs statFs = new StatFs(Environment.getExternalStorageDirectory().getPath());
                long blockCountLong = (statFs.getBlockCountLong() * statFs.getBlockSizeLong()) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
                Log.d("XCIPTV_TAG", "CategoriesActivity - Free " + blockCountLong + "MB");
                if (blockCountLong < 150) {
                    b(getString(R.string.you_donot_have_enough_disk_space_available) + blockCountLong + "MB. " + getString(R.string.you_need_minimum_free_space));
                } else {
                    String string2 = getString(R.string.new_version_app_is_available);
                    View viewInflate = LayoutInflater.from(this.f12350d).inflate(R.layout.xciptv_dialog, (ViewGroup) null);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12350d).create();
                    ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(string2);
                    Button button = (Button) viewInflate.findViewById(R.id.button_yes);
                    button.setText(this.f12350d.getString(R.string.xc_yes));
                    button.setOnClickListener(new c.f.a.z(this, alertDialogCreate));
                    Button button2 = (Button) viewInflate.findViewById(R.id.button_no);
                    button2.setText(this.f12350d.getString(R.string.xc_cancel_str));
                    button2.setOnClickListener(new c.f.a.a0(this, alertDialogCreate));
                    alertDialogCreate.show();
                }
            }
        }
        if (VpnStatus.isVPNActive()) {
            this.s.setBackgroundResource(R.drawable.cat_vpn_connected);
        }
        new l0(null).execute(new Void[0]);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Config.U = false;
        unregisterReceiver(this.T);
        if (this.c0.isOrderedBroadcast()) {
            b.p.a.a.a(this).d(this.c0);
        }
        Methods.g0(this.f12350d, OTRServices.class);
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        Config.U = false;
        Log.v("XCIPTV_TAG", "ChannelListActivity-onPause()...");
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i2, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i2, strArr, iArr);
        if (i2 == 2) {
            Log.d("XCIPTV_TAG", "CategoriesActivity - External storage2");
            if (iArr[0] == 0) {
                StringBuilder sbU = c.a.a.a.a.u("Permission: ");
                sbU.append(strArr[0]);
                sbU.append("was ");
                sbU.append(iArr[0]);
                Log.v("XCIPTV_TAG", sbU.toString());
                return;
            }
            return;
        }
        if (i2 != 3) {
            return;
        }
        Log.d("XCIPTV_TAG", "CategoriesActivity - External storage1");
        if (iArr[0] == 0) {
            StringBuilder sbU2 = c.a.a.a.a.u("CategoriesActivity Permission: ");
            sbU2.append(strArr[0]);
            sbU2.append("was ");
            sbU2.append(iArr[0]);
            Log.v("XCIPTV_TAG", sbU2.toString());
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        Config.U = true;
        Log.v("XCIPTV_TAG", "CategoriesActivity-onResume()...");
        if (Build.VERSION.SDK_INT < 23 || checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0) {
            Log.v("ContentValues", "Permission is granted2");
            c();
        } else {
            Log.v("ContentValues", "Permission is revoked2");
            b.h.e.a.k(this, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 2);
        }
        if (VpnStatus.isVPNActive()) {
            this.s.setBackgroundResource(R.drawable.cat_vpn_connected);
        } else {
            this.s.setBackgroundResource(R.drawable.cat_vpn);
        }
        Methods.g0(this.f12350d, OTRServices.class);
        Configuration configuration = getBaseContext().getResources().getConfiguration();
        Locale locale = new Locale(this.f12348b.getString("language", null));
        Locale.setDefault(locale);
        configuration.locale = locale;
        getBaseContext().getResources().updateConfiguration(configuration, getBaseContext().getResources().getDisplayMetrics());
        if (!this.c0.isOrderedBroadcast()) {
            c.a.a.a.a.G("CategoriesActivityProgramAndMessageReceiver", b.p.a.a.a(this), this.c0);
        }
        if (this.f12348b.contains("epg_mode")) {
            Config.F = this.f12348b.getString("epg_mode", null).toLowerCase();
        }
    }

    @Override // android.app.Activity
    public void onStop() {
        super.onStop();
        Config.U = false;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z2) {
        super.onWindowFocusChanged(z2);
        if (z2) {
            getWindow().getDecorView().setSystemUiVisibility(5894);
        }
    }
}
