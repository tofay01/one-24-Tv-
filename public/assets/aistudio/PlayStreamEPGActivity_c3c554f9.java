package com.nathnetwork.xciptv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Pair;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import c.e.b.b.w0;
import c.e.b.b.x0;
import c.f.a.a3;
import c.f.a.b3;
import c.f.a.c3;
import c.f.a.d3;
import c.f.a.e3;
import c.f.a.f3;
import c.f.a.g3;
import c.f.a.h3;
import c.f.a.i3;
import c.f.a.j3;
import c.f.a.k3;
import c.f.a.l3;
import c.f.a.m3;
import c.f.a.n3;
import c.f.a.o3;
import c.f.a.p3;
import c.f.a.q3;
import c.f.a.r3;
import c.f.a.s3;
import c.f.a.t3;
import c.f.a.u3;
import c.f.a.v3;
import c.f.a.w3;
import c.f.a.x3;
import c.f.a.y3;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.source.smoothstreaming.SsMediaSource;
import com.nathnetwork.xciptv.encryption.Encrypt;
import com.nathnetwork.xciptv.exo.CustomTrackSelectionView;
import com.nathnetwork.xciptv.util.Config;
import com.nathnetwork.xciptv.util.Methods;
import com.one2bestxui.hdiptv.R;
import com.squareup.picasso.Utils;
import de.blinkt.openvpn.core.TrafficHistory;
import de.blinkt.openvpn.core.VpnStatus;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import okhttp3.HttpUrl;
import okhttp3.internal.cache.DiskLruCache;
import okhttp3.internal.ws.RealWebSocket;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.videolan.libvlc.IVLCVout;
import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.VLCEvent;

/* JADX INFO: loaded from: classes.dex */
public class PlayStreamEPGActivity extends Activity {
    public static final c.e.b.b.m1.p q2 = new c.e.b.b.m1.p();
    public static final CookieManager r2;
    public FrameLayout A;
    public ImageButton A0;
    public String A1;
    public FrameLayout B;
    public ImageButton B0;
    public ArrayList<c.f.a.j5.f> B1;
    public FrameLayout C;
    public ImageButton C0;
    public ArrayList<HashMap<String, String>> C1;
    public FrameLayout D;
    public ImageButton D0;
    public String D1;
    public float E;
    public ImageButton E0;
    public ImageButton E1;
    public ProgressBar F;
    public ImageButton F0;
    public SurfaceView F1;
    public ImageView G;
    public ImageButton G0;
    public SurfaceHolder G1;
    public TextView H;
    public ImageButton H0;
    public LibVLC H1;
    public TextView I;
    public ImageButton I0;
    public MediaPlayer I1;
    public TextView J;
    public ImageButton J0;
    public IVLCVout J1;
    public FrameLayout K;
    public ImageButton K0;
    public Media K1;
    public FrameLayout L;
    public ImageButton L0;
    public boolean L1;
    public FrameLayout M;
    public ImageButton M0;
    public String M1;
    public FrameLayout N;
    public ImageButton N0;
    public boolean N1;
    public FrameLayout O;
    public FrameLayout O0;
    public String O1;
    public Button P;
    public TextView P0;
    public int P1;
    public c.f.a.g5.b Q;
    public TextView Q0;
    public String Q1;
    public c.f.a.g5.h R;
    public TextView R0;
    public String R1;
    public c.f.a.g5.c S;
    public TextView S0;
    public String S1;
    public c.f.a.g5.g T;
    public TextView T0;
    public String T1;
    public int U;
    public TextView U0;
    public String U1;
    public GestureDetector V;
    public SeekBar V0;
    public String V1;
    public Handler W;
    public Handler W0;
    public String W1;
    public Handler X;
    public Handler X0;
    public String X1;
    public Handler Y;
    public Handler Y0;
    public Button Y1;
    public Handler Z;
    public Handler Z0;
    public Button Z1;
    public Handler a0;
    public Runnable a1;
    public FrameLayout a2;
    public Handler b0;
    public Runnable b1;
    public boolean b2;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public SharedPreferences f12609c;
    public Runnable c0;
    public Runnable c1;
    public boolean c2;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public SharedPreferences.Editor f12610d;
    public Runnable d0;
    public Runnable d1;
    public boolean d2;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public String f12611e;
    public Runnable e0;
    public Handler e1;
    public String e2;
    public Runnable f0;
    public Runnable f1;
    public m0 f2;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public String f12613g;
    public Runnable g0;
    public String g1;
    public boolean g2;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public String f12614h;
    public Runnable h0;
    public float h1;
    public String h2;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public String f12615i;
    public String i2;
    public SimpleDateFormat j0;
    public ArrayList<c.f.a.j5.f> j1;
    public c.e.b.c.a.k j2;
    public String k;
    public int k0;
    public ArrayList<HashMap<String, String>> k1;
    public ImageView k2;
    public String l;
    public int l0;
    public ArrayList<HashMap<String, String>> l1;
    public String l2;
    public String m;
    public int m0;
    public String m1;
    public String m2;
    public String n;
    public SeekBar n0;
    public int n1;
    public boolean n2;
    public String o;
    public SeekBar o0;
    public int o1;
    public View.OnTouchListener o2;
    public String p;
    public c.e.b.b.l1.g p0;
    public c.e.b.b.k1.c.C0103c p1;
    public BroadcastReceiver p2;
    public String q;
    public w0 q0;
    public c.e.b.b.i1.o0 q1;
    public String r;
    public c.e.b.b.m1.k.a r0;
    public String r1;
    public c.e.b.b.k1.c s0;
    public y3 s1;
    public JSONArray t;
    public c.e.b.b.m1.t t0;
    public TextView t1;
    public JSONArray u;
    public c.e.b.b.k1.h.b u0;
    public TextView u1;
    public ListView v;
    public c.e.b.b.z v0;
    public TextView v1;
    public ListView w;
    public c.e.b.b.i1.z w0;
    public int w1;
    public String[] x;
    public c.e.b.b.i1.c0 x0;
    public int x1;
    public String[] y;
    public boolean y0;
    public String y1;
    public FrameLayout z;
    public String z1;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Context f12608b = this;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public String f12612f = HttpUrl.FRAGMENT_ENCODE_SET;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public String f12616j = HttpUrl.FRAGMENT_ENCODE_SET;
    public boolean s = true;
    public boolean i0 = true;
    public String z0 = "stopped";
    public int i1 = 0;

    public class a implements View.OnClickListener {

        /* JADX INFO: renamed from: com.nathnetwork.xciptv.PlayStreamEPGActivity$a$a, reason: collision with other inner class name */
        public class DialogInterfaceOnClickListenerC0134a implements DialogInterface.OnClickListener {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ String[] f12618b;

            public DialogInterfaceOnClickListenerC0134a(String[] strArr) {
                this.f12618b = strArr;
            }

            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                PlayStreamEPGActivity.this.I1.pause();
                PlayStreamEPGActivity.this.I1.setAudioTrack(Integer.parseInt(this.f12618b[i2]));
                PlayStreamEPGActivity.this.I1.play();
            }
        }

        public a() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.N();
            boolean z = false;
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                if (playStreamEPGActivity.q0 == null) {
                    return;
                }
                PlayStreamEPGActivity.H(playStreamEPGActivity);
                PlayStreamEPGActivity.k(PlayStreamEPGActivity.this);
                c.e.b.b.k1.e.a aVar = PlayStreamEPGActivity.this.s0.f4762c;
                if (aVar != null) {
                    int iIntValue = ((Integer) view.getTag()).intValue();
                    int i2 = aVar.f4763b[iIntValue];
                    if (i2 == 2 || (i2 == 1 && aVar.c(2) == 0)) {
                        z = true;
                    }
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    Pair<AlertDialog, CustomTrackSelectionView> pairA = CustomTrackSelectionView.a(playStreamEPGActivity2, playStreamEPGActivity2.f12611e, playStreamEPGActivity2.s0, iIntValue);
                    ((CustomTrackSelectionView) pairA.second).setShowDisableOption(true);
                    ((CustomTrackSelectionView) pairA.second).setAllowAdaptiveSelections(z);
                    ((AlertDialog) pairA.first).show();
                    return;
                }
                return;
            }
            if (Config.n.equals("VLC") && PlayStreamEPGActivity.this.I1.isPlaying()) {
                if (PlayStreamEPGActivity.this.I1.getAudioTracksCount() == 0) {
                    PlayStreamEPGActivity.l(PlayStreamEPGActivity.this, "No Audio Tracks Available.");
                    return;
                }
                MediaPlayer.TrackDescription[] audioTracks = PlayStreamEPGActivity.this.I1.getAudioTracks();
                String[] strArr = new String[audioTracks.length];
                String[] strArr2 = new String[audioTracks.length];
                for (int i3 = 0; i3 < audioTracks.length; i3++) {
                    MediaPlayer.TrackDescription trackDescription = audioTracks[i3];
                    StringBuilder sbU = c.a.a.a.a.u("loadSpuTrack ");
                    sbU.append(trackDescription.name);
                    sbU.append(", id ");
                    sbU.append(trackDescription.id);
                    Log.i("XCIPTV_TAG", sbU.toString());
                    strArr[i3] = String.valueOf(trackDescription.id);
                    strArr2[i3] = trackDescription.name;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(PlayStreamEPGActivity.this.f12608b);
                builder.setTitle("Choose Audio Track");
                builder.setSingleChoiceItems(strArr2, 0, new DialogInterfaceOnClickListenerC0134a(strArr));
                builder.setNegativeButton("CLOSE", (DialogInterface.OnClickListener) null);
                builder.create().show();
            }
        }
    }

    public class a0 implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12620b;

        public a0(AlertDialog alertDialog) {
            this.f12620b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity.this.q0.a(1L);
                PlayStreamEPGActivity.this.Y();
            } else if (Config.n.equals("VLC")) {
                PlayStreamEPGActivity.this.I1.setTime(0L);
            }
            this.f12620b.dismiss();
        }
    }

    public class b implements View.OnClickListener {
        public b() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.N();
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity == null) {
                throw null;
            }
            if (Config.n.equals("EXO")) {
                int i2 = playStreamEPGActivity.o1;
                if (i2 >= 0 && i2 <= 5) {
                    if (i2 == 4) {
                        playStreamEPGActivity.o1 = -1;
                    }
                    int i3 = playStreamEPGActivity.o1 + 1;
                    playStreamEPGActivity.o1 = i3;
                    if (i3 == 0) {
                        playStreamEPGActivity.p0.setResizeMode(0);
                    } else if (i3 == 1) {
                        playStreamEPGActivity.p0.setResizeMode(1);
                    } else if (i3 == 2) {
                        playStreamEPGActivity.p0.setResizeMode(2);
                    } else if (i3 == 3) {
                        playStreamEPGActivity.p0.setResizeMode(3);
                    } else if (i3 == 4) {
                        playStreamEPGActivity.p0.setResizeMode(4);
                    }
                }
                SharedPreferences.Editor editorEdit = playStreamEPGActivity.f12609c.edit();
                editorEdit.putString("video_resize_exo", String.valueOf(playStreamEPGActivity.o1));
                editorEdit.apply();
                editorEdit.commit();
            }
            if (Config.n.equals("VLC")) {
                int i4 = playStreamEPGActivity.o1;
                if (i4 >= 0 && i4 <= 5) {
                    if (i4 == 4) {
                        playStreamEPGActivity.o1 = -1;
                    }
                    int i5 = playStreamEPGActivity.o1 + 1;
                    playStreamEPGActivity.o1 = i5;
                    if (i5 == 0) {
                        playStreamEPGActivity.I1.setAspectRatio(null);
                        playStreamEPGActivity.I1.setScale(0.0f);
                    } else if (i5 == 1) {
                        playStreamEPGActivity.I1.setAspectRatio("16:9");
                        playStreamEPGActivity.I1.setScale(0.0f);
                    } else if (i5 == 2) {
                        playStreamEPGActivity.I1.setAspectRatio("4:3");
                        playStreamEPGActivity.I1.setScale(0.0f);
                    } else if (i5 == 3) {
                        playStreamEPGActivity.I1.setAspectRatio(null);
                        playStreamEPGActivity.I1.setScale(1.0f);
                    } else if (i5 == 4) {
                        playStreamEPGActivity.I1.setAspectRatio(playStreamEPGActivity.m0 + ":" + playStreamEPGActivity.l0);
                    }
                }
                SharedPreferences.Editor editorEdit2 = playStreamEPGActivity.f12609c.edit();
                editorEdit2.putString("video_resize_vlc", String.valueOf(playStreamEPGActivity.o1));
                editorEdit2.apply();
                editorEdit2.commit();
            }
        }
    }

    public class b0 implements AdapterView.OnItemClickListener {
        public b0() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> adapterView, View view, int i2, long j2) {
            PlayStreamEPGActivity.this.X();
        }
    }

    public class c implements View.OnClickListener {
        public c() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.J(30000);
        }
    }

    public class c0 implements Runnable {
        public c0() {
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                new ArrayList();
                ArrayList<HashMap<String, String>> arrayListY = c.e.b.c.i.a.e0.y(PlayStreamEPGActivity.this.f12608b, false, "all", PlayStreamEPGActivity.this.D1, "0");
                if (PlayStreamEPGActivity.this.i2.equals(PlayStreamEPGActivity.this.f12608b.getString(R.string.xc_favorites))) {
                    PlayStreamEPGActivity.this.i1 = 0;
                    PlayStreamEPGActivity.this.new q0(null).execute(new Void[0]);
                    return;
                }
                if (PlayStreamEPGActivity.this.i2.toLowerCase().toLowerCase().equals("recent search")) {
                    PlayStreamEPGActivity.this.i1 = 1;
                    PlayStreamEPGActivity.this.new q0(null).execute(new Void[0]);
                    return;
                }
                JSONArray jSONArray = new JSONArray((Collection) arrayListY);
                for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                    JSONObject jSONObject = jSONArray.getJSONObject(i2);
                    if (jSONObject.getString("stream_id").equals(PlayStreamEPGActivity.this.k)) {
                        String string = jSONObject.getString("category_id");
                        for (int i3 = 0; i3 < PlayStreamEPGActivity.this.u.length(); i3++) {
                            if (string.equals(PlayStreamEPGActivity.this.u.getJSONObject(i3).getString("category_id"))) {
                                PlayStreamEPGActivity.this.i1 = i3;
                                PlayStreamEPGActivity.this.new q0(null).execute(new Void[0]);
                            }
                        }
                    }
                }
            } catch (JSONException unused) {
            }
        }
    }

    public class d implements View.OnClickListener {
        public d() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.K(30000);
        }
    }

    public class d0 implements SurfaceHolder.Callback {
        public d0() {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceChanged(SurfaceHolder surfaceHolder, int i2, int i3, int i4) {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceCreated(SurfaceHolder surfaceHolder) {
        }

        @Override // android.view.SurfaceHolder.Callback
        public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        }
    }

    public class e implements View.OnLongClickListener {

        public class a implements Runnable {
            public a() {
            }

            @Override // java.lang.Runnable
            public void run() {
                PlayStreamEPGActivity.this.m1 = "yes";
                Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - Long Press......");
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.J.setText(playStreamEPGActivity.f12608b.getString(R.string.xc_fast_forward_active));
                PlayStreamEPGActivity.this.J.setVisibility(0);
                PlayStreamEPGActivity.this.J(TrafficHistory.TIME_PERIOD_MINTUES);
                PlayStreamEPGActivity.this.Z0.postDelayed(this, 1000L);
            }
        }

        public e() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            PlayStreamEPGActivity.this.V();
            PlayStreamEPGActivity.this.Z0 = new Handler();
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            Handler handler = playStreamEPGActivity.Z0;
            a aVar = new a();
            playStreamEPGActivity.d1 = aVar;
            handler.postDelayed(aVar, 1000L);
            return false;
        }
    }

    public class e0 implements MediaPlayer.EventListener {
        public e0() {
        }

        @Override // org.videolan.libvlc.VLCEvent.Listener
        public void onEvent(VLCEvent vLCEvent) {
            switch (((MediaPlayer.Event) vLCEvent).type) {
                case MediaPlayer.Event.Opening /* 258 */:
                    PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                    if (playStreamEPGActivity.n2) {
                        playStreamEPGActivity.F.setVisibility(0);
                    }
                    break;
                case MediaPlayer.Event.Playing /* 260 */:
                    PlayStreamEPGActivity.this.F.setVisibility(8);
                    break;
                case MediaPlayer.Event.Paused /* 261 */:
                    PlayStreamEPGActivity.this.F.setVisibility(8);
                    break;
                case MediaPlayer.Event.Stopped /* 262 */:
                    PlayStreamEPGActivity.this.F.setVisibility(8);
                    break;
            }
        }
    }

    public class f implements View.OnLongClickListener {

        public class a implements Runnable {
            public a() {
            }

            @Override // java.lang.Runnable
            public void run() {
                PlayStreamEPGActivity.this.m1 = "yes";
                Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - Long Press......");
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.J.setText(playStreamEPGActivity.f12608b.getString(R.string.xc_fast_forward_active));
                PlayStreamEPGActivity.this.J.setVisibility(0);
                PlayStreamEPGActivity.this.K(TrafficHistory.TIME_PERIOD_MINTUES);
                PlayStreamEPGActivity.this.Z0.postDelayed(this, 1000L);
            }
        }

        public f() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            PlayStreamEPGActivity.this.V();
            PlayStreamEPGActivity.this.Z0 = new Handler();
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            Handler handler = playStreamEPGActivity.Z0;
            a aVar = new a();
            playStreamEPGActivity.d1 = aVar;
            handler.postDelayed(aVar, 1000L);
            return false;
        }
    }

    public class f0 implements View.OnClickListener {
        public f0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Throwable {
            PlayStreamEPGActivity.this.Z();
        }
    }

    public class g implements View.OnClickListener {
        public g() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MediaPlayer mediaPlayer;
            if (PlayStreamEPGActivity.this.m1.equals("yes")) {
                PlayStreamEPGActivity.this.V();
                return;
            }
            PlayStreamEPGActivity.this.N();
            if (Config.n.equals("EXO")) {
                if (PlayStreamEPGActivity.this.z0.equals("paused")) {
                    PlayStreamEPGActivity.this.Y();
                    PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                    playStreamEPGActivity.z0 = "playing";
                    playStreamEPGActivity.A0.setBackgroundResource(R.drawable.btn_player_pause);
                } else {
                    PlayStreamEPGActivity.this.Q();
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity2.z0 = "paused";
                    playStreamEPGActivity2.A0.setBackgroundResource(R.drawable.btn_player_play);
                }
            } else if (Config.n.equals("VLC") && (mediaPlayer = PlayStreamEPGActivity.this.I1) != null) {
                if (mediaPlayer.isPlaying()) {
                    PlayStreamEPGActivity.this.I1.pause();
                    PlayStreamEPGActivity.this.A0.setBackgroundResource(R.drawable.btn_player_play);
                } else {
                    PlayStreamEPGActivity.this.I1.play();
                    PlayStreamEPGActivity.this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                }
            }
            PlayStreamEPGActivity.this.A0.requestFocus();
        }
    }

    public class g0 extends BroadcastReceiver {

        public class a implements Runnable {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ Intent f12634b;

            public a(Intent intent) {
                this.f12634b = intent;
            }

            @Override // java.lang.Runnable
            public void run() {
                if (this.f12634b.hasExtra("what")) {
                    String stringExtra = this.f12634b.getStringExtra("what");
                    if (stringExtra.equals("msg")) {
                        if (this.f12634b.getStringExtra("success").equals(DiskLruCache.VERSION_1)) {
                            PlayStreamEPGActivity.this.r = this.f12634b.getStringExtra("msg_txt");
                            PlayStreamEPGActivity.this.j0 = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
                            String strP = c.a.a.a.a.p(PlayStreamEPGActivity.this.j0);
                            if (!PlayStreamEPGActivity.this.f12609c.contains("last_msg_display")) {
                                if (PlayStreamEPGActivity.this.isFinishing()) {
                                    return;
                                }
                                PlayStreamEPGActivity.G(PlayStreamEPGActivity.this, strP);
                                return;
                            } else {
                                try {
                                    if (Methods.j(PlayStreamEPGActivity.this.j0.parse(PlayStreamEPGActivity.this.f12609c.getString("last_msg_display", strP)), PlayStreamEPGActivity.this.j0.parse(strP)) <= 2 || PlayStreamEPGActivity.this.isFinishing()) {
                                        return;
                                    }
                                    PlayStreamEPGActivity.G(PlayStreamEPGActivity.this, strP);
                                    return;
                                } catch (ParseException unused) {
                                    return;
                                }
                            }
                        }
                        return;
                    }
                    if (!stringExtra.equals("pr") || PlayStreamEPGActivity.this.isFinishing()) {
                        return;
                    }
                    PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                    String stringExtra2 = this.f12634b.getStringExtra("title");
                    String stringExtra3 = this.f12634b.getStringExtra("desc");
                    String stringExtra4 = this.f12634b.getStringExtra("time");
                    View viewInflate = LayoutInflater.from(playStreamEPGActivity.f12608b).inflate(R.layout.xciptv_dialog_program_reminder_popup, (ViewGroup) null);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(playStreamEPGActivity.f12608b).create();
                    TextView textView = (TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.txt_title);
                    TextView textView2 = (TextView) viewInflate.findViewById(R.id.txt_desc);
                    TextView textView3 = (TextView) viewInflate.findViewById(R.id.txt_time);
                    textView.setText(stringExtra2);
                    textView2.setText(stringExtra3);
                    textView3.setText(stringExtra4);
                    Button button = (Button) viewInflate.findViewById(R.id.button_yes);
                    button.setOnClickListener(new l3(playStreamEPGActivity, alertDialogCreate));
                    ((Button) viewInflate.findViewById(R.id.button_no)).setOnClickListener(new m3(playStreamEPGActivity, alertDialogCreate));
                    button.setFocusable(true);
                    button.requestFocus();
                    alertDialogCreate.show();
                }
            }
        }

        public g0() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            PlayStreamEPGActivity.this.runOnUiThread(new a(intent));
        }
    }

    public class h implements View.OnClickListener {
        public h() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.S();
        }
    }

    public class h0 implements View.OnFocusChangeListener {
        public h0() {
        }

        @Override // android.view.View.OnFocusChangeListener
        public void onFocusChange(View view, boolean z) {
            if (z) {
                PlayStreamEPGActivity.this.r1 = "yes";
                Log.e("XCIPTV_TAG", "btn_cat_up_down focused");
            } else {
                PlayStreamEPGActivity.this.r1 = "no";
                Log.e("XCIPTV_TAG", "btn_cat_up_down not focused");
            }
        }
    }

    public class i implements View.OnClickListener {
        public i() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.P();
        }
    }

    public class i0 implements Runnable {
        public i0() {
        }

        @Override // java.lang.Runnable
        public void run() {
            PlayStreamEPGActivity.z(PlayStreamEPGActivity.this);
        }
    }

    public class j implements View.OnClickListener {

        public class a implements Runnable {
            public a() {
            }

            @Override // java.lang.Runnable
            public void run() {
                Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - Disapear Media Control View.");
                PlayStreamEPGActivity.this.N.setVisibility(8);
                PlayStreamEPGActivity.this.E1.setVisibility(8);
                PlayStreamEPGActivity.this.O0.setVisibility(8);
            }
        }

        public class b extends AnimatorListenerAdapter {
            public b(j jVar) {
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
            }
        }

        public j() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Throwable {
            if (!Config.f12963j.equals("TV") && !Config.f12963j.equals("FAV")) {
                PlayStreamEPGActivity.this.a();
                PlayStreamEPGActivity.this.U();
                PlayStreamEPGActivity.this.T();
                PlayStreamEPGActivity.this.finish();
                return;
            }
            Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - hideMediaControlview------called-----.");
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.i0 = false;
            if (playStreamEPGActivity == null) {
                throw null;
            }
            playStreamEPGActivity.a0 = new Handler();
            g3 g3Var = new g3(playStreamEPGActivity);
            playStreamEPGActivity.g0 = g3Var;
            playStreamEPGActivity.a0.postDelayed(g3Var, 10000L);
            PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
            Runnable runnable = playStreamEPGActivity2.b1;
            if (runnable != null) {
                playStreamEPGActivity2.X0.removeCallbacks(runnable);
                PlayStreamEPGActivity.this.X0.removeCallbacksAndMessages(null);
            }
            PlayStreamEPGActivity.this.X0 = new Handler();
            PlayStreamEPGActivity.this.b1 = new a();
            PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
            playStreamEPGActivity3.X0.postDelayed(playStreamEPGActivity3.b1, 100L);
            PlayStreamEPGActivity.this.R();
            PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
            playStreamEPGActivity4.f12615i = DiskLruCache.VERSION_1;
            playStreamEPGActivity4.v.setVisibility(0);
            PlayStreamEPGActivity.this.z.animate().translationX(0.0f).alpha(1.0f).setDuration(600L).setListener(new b(this));
        }
    }

    public class j0 implements View.OnClickListener {

        public class a implements DialogInterface.OnClickListener {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ String[] f12643b;

            public a(String[] strArr) {
                this.f12643b = strArr;
            }

            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                PlayStreamEPGActivity.this.I1.pause();
                PlayStreamEPGActivity.this.I1.setSpuTrack(Integer.parseInt(this.f12643b[i2]));
                PlayStreamEPGActivity.this.I1.play();
            }
        }

        public j0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.N();
            boolean z = false;
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                if (playStreamEPGActivity.q0 == null) {
                    return;
                }
                PlayStreamEPGActivity.H(playStreamEPGActivity);
                PlayStreamEPGActivity.k(PlayStreamEPGActivity.this);
                c.e.b.b.k1.e.a aVar = PlayStreamEPGActivity.this.s0.f4762c;
                if (aVar != null) {
                    int iIntValue = ((Integer) view.getTag()).intValue();
                    if (iIntValue == 0) {
                        PlayStreamEPGActivity.l(PlayStreamEPGActivity.this, "No Subtitles Available.");
                        return;
                    }
                    int i2 = aVar.f4763b[iIntValue];
                    if (i2 == 2 || (i2 == 1 && aVar.c(2) == 0)) {
                        z = true;
                    }
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    Pair<AlertDialog, CustomTrackSelectionView> pairA = CustomTrackSelectionView.a(playStreamEPGActivity2, playStreamEPGActivity2.f12611e, playStreamEPGActivity2.s0, iIntValue);
                    ((CustomTrackSelectionView) pairA.second).setShowDisableOption(true);
                    ((CustomTrackSelectionView) pairA.second).setAllowAdaptiveSelections(z);
                    ((AlertDialog) pairA.first).show();
                    return;
                }
                return;
            }
            if (Config.n.equals("VLC") && PlayStreamEPGActivity.this.I1.isPlaying()) {
                if (PlayStreamEPGActivity.this.I1.getSpuTracksCount() == 0) {
                    PlayStreamEPGActivity.l(PlayStreamEPGActivity.this, "No Subtitles Available.");
                    return;
                }
                MediaPlayer.TrackDescription[] spuTracks = PlayStreamEPGActivity.this.I1.getSpuTracks();
                String[] strArr = new String[spuTracks.length];
                String[] strArr2 = new String[spuTracks.length];
                for (int i3 = 0; i3 < spuTracks.length; i3++) {
                    MediaPlayer.TrackDescription trackDescription = spuTracks[i3];
                    StringBuilder sbU = c.a.a.a.a.u("PlayStreamEPGActivity - loadSpuTrack ");
                    sbU.append(trackDescription.name);
                    sbU.append(", id ");
                    sbU.append(trackDescription.id);
                    Log.d("XCIPTV_TAG", sbU.toString());
                    strArr[i3] = String.valueOf(trackDescription.id);
                    strArr2[i3] = trackDescription.name;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(PlayStreamEPGActivity.this.f12608b);
                builder.setTitle("Choose Subtitle Language");
                builder.setSingleChoiceItems(strArr2, 0, new a(strArr));
                builder.setNegativeButton("CLOSE", (DialogInterface.OnClickListener) null);
                builder.create().show();
            }
        }
    }

    public class k implements View.OnClickListener {
        public k() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.finish();
        }
    }

    public class k0 implements View.OnClickListener {
        public k0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            View viewInflate = LayoutInflater.from(playStreamEPGActivity.f12608b).inflate(R.layout.xciptv_dialog_select_cc_url, (ViewGroup) null);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(playStreamEPGActivity.f12608b).create();
            EditText editText = (EditText) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#99000000")), alertDialogCreate, viewInflate, R.id.ed_cc_url);
            Button button = (Button) viewInflate.findViewById(R.id.btn_cc_cancel);
            ((Button) viewInflate.findViewById(R.id.btn_cc_add)).setOnClickListener(new n3(playStreamEPGActivity, editText, alertDialogCreate));
            button.setOnClickListener(new o3(playStreamEPGActivity, alertDialogCreate));
            alertDialogCreate.show();
        }
    }

    public class l implements View.OnClickListener {

        public class a implements c.c.a.m.d {
            public a() {
            }

            @Override // c.c.a.m.d
            public void a(String str) throws Throwable {
                SharedPreferences.Editor editorEdit = PlayStreamEPGActivity.this.f12609c.edit();
                editorEdit.putString("rec_path", str);
                editorEdit.apply();
                editorEdit.commit();
                Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - SELECTED_PATH ----" + str);
                PlayStreamEPGActivity.this.G.setVisibility(0);
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.N1 = true;
                playStreamEPGActivity.I1.stop();
                PlayStreamEPGActivity.this.T();
                PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                playStreamEPGActivity2.j(playStreamEPGActivity2.f12613g);
            }
        }

        public l() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Throwable {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity.N1) {
                playStreamEPGActivity.G.setVisibility(8);
                PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                playStreamEPGActivity2.N1 = false;
                playStreamEPGActivity2.I1.stop();
                PlayStreamEPGActivity.this.T();
                PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
                playStreamEPGActivity3.j(playStreamEPGActivity3.f12613g);
                return;
            }
            if (playStreamEPGActivity.f12609c.contains("rec_path")) {
                PlayStreamEPGActivity.this.G.setVisibility(0);
                PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                playStreamEPGActivity4.N1 = true;
                playStreamEPGActivity4.I1.stop();
                PlayStreamEPGActivity.this.T();
                PlayStreamEPGActivity playStreamEPGActivity5 = PlayStreamEPGActivity.this;
                playStreamEPGActivity5.j(playStreamEPGActivity5.f12613g);
                return;
            }
            c.c.a.s.a aVar = new c.c.a.s.a();
            PlayStreamEPGActivity playStreamEPGActivity6 = PlayStreamEPGActivity.this;
            aVar.a = playStreamEPGActivity6.getFragmentManager();
            aVar.f2794e = false;
            aVar.f2791b = true;
            aVar.f2792c = false;
            aVar.f2795f = false;
            aVar.f2796g = false;
            aVar.f2797h = false;
            aVar.f2798i = false;
            aVar.f2799j = false;
            aVar.k = false;
            aVar.p = null;
            aVar.r = null;
            aVar.f2793d = 2.0f;
            aVar.l = false;
            aVar.m = false;
            aVar.o = "none";
            aVar.q = playStreamEPGActivity6.getResources().getIntArray(c.c.a.c.default_light);
            new c.c.a.m(playStreamEPGActivity6, aVar).a();
            c.c.a.m.f2698e = new a();
        }
    }

    public class l0 implements View.OnClickListener {

        public class a implements DialogInterface.OnClickListener {

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ String[] f12649b;

            public a(String[] strArr) {
                this.f12649b = strArr;
            }

            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                PlayStreamEPGActivity.this.I1.pause();
                PlayStreamEPGActivity.this.I1.setVideoTrack(Integer.parseInt(this.f12649b[i2]));
                PlayStreamEPGActivity.this.I1.play();
            }
        }

        public l0() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            PlayStreamEPGActivity.this.N();
            boolean z = false;
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                if (playStreamEPGActivity.q0 == null) {
                    return;
                }
                PlayStreamEPGActivity.H(playStreamEPGActivity);
                PlayStreamEPGActivity.k(PlayStreamEPGActivity.this);
                c.e.b.b.k1.e.a aVar = PlayStreamEPGActivity.this.s0.f4762c;
                if (aVar != null) {
                    int iIntValue = ((Integer) view.getTag()).intValue();
                    int i2 = aVar.f4763b[iIntValue];
                    if (i2 == 2 || (i2 == 1 && aVar.c(2) == 0)) {
                        z = true;
                    }
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    Pair<AlertDialog, CustomTrackSelectionView> pairA = CustomTrackSelectionView.a(playStreamEPGActivity2, playStreamEPGActivity2.f12611e, playStreamEPGActivity2.s0, iIntValue);
                    ((CustomTrackSelectionView) pairA.second).setShowDisableOption(true);
                    ((CustomTrackSelectionView) pairA.second).setAllowAdaptiveSelections(z);
                    ((AlertDialog) pairA.first).show();
                    return;
                }
                return;
            }
            if (Config.n.equals("VLC") && PlayStreamEPGActivity.this.I1.isPlaying()) {
                if (PlayStreamEPGActivity.this.I1.getVideoTracksCount() == 0) {
                    PlayStreamEPGActivity.l(PlayStreamEPGActivity.this, "No Subtitles Available.");
                    return;
                }
                MediaPlayer.TrackDescription[] videoTracks = PlayStreamEPGActivity.this.I1.getVideoTracks();
                String[] strArr = new String[videoTracks.length];
                String[] strArr2 = new String[videoTracks.length];
                for (int i3 = 0; i3 < videoTracks.length; i3++) {
                    MediaPlayer.TrackDescription trackDescription = videoTracks[i3];
                    StringBuilder sbU = c.a.a.a.a.u("loadSpuTrack ");
                    sbU.append(trackDescription.name);
                    sbU.append(", id ");
                    sbU.append(trackDescription.id);
                    Log.i("XCIPTV_TAG", sbU.toString());
                    strArr[i3] = String.valueOf(trackDescription.id);
                    strArr2[i3] = trackDescription.name;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(PlayStreamEPGActivity.this.f12608b);
                builder.setTitle("Choose Video Track");
                builder.setSingleChoiceItems(strArr2, 0, new a(strArr));
                builder.setNegativeButton("CLOSE", (DialogInterface.OnClickListener) null);
                builder.create().show();
            }
        }
    }

    public class m implements SeekBar.OnSeekBarChangeListener {
        public m() {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.q0.a(playStreamEPGActivity.V0.getProgress() * VpnStatus.MAXLOGENTRIES);
            } else if (Config.n.equals("VLC")) {
                PlayStreamEPGActivity.this.I1.setTime(PlayStreamEPGActivity.this.V0.getProgress() * VpnStatus.MAXLOGENTRIES);
            }
            PlayStreamEPGActivity.this.N();
        }
    }

    public class m0 extends BroadcastReceiver {
        public m0() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("PlayStreamEPGActivity_finish_alert")) {
                String stringExtra = intent.getStringExtra("comm");
                if (stringExtra.equals("play")) {
                    Log.d("XCIPTV_TAG", "Play Command Receive from remote!");
                    if (PlayStreamEPGActivity.this.m1.equals("yes")) {
                        PlayStreamEPGActivity.this.V();
                        return;
                    }
                    if (!Config.n.equals("EXO")) {
                        if (!Config.n.equals("VLC") || PlayStreamEPGActivity.this.I1.isPlaying()) {
                            return;
                        }
                        PlayStreamEPGActivity.this.I1.play();
                        PlayStreamEPGActivity.this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                        return;
                    }
                    if (PlayStreamEPGActivity.this.z0.equals("paused")) {
                        PlayStreamEPGActivity.this.Y();
                        PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                        playStreamEPGActivity.z0 = "playing";
                        playStreamEPGActivity.A0.setBackgroundResource(R.drawable.btn_player_pause);
                        return;
                    }
                    return;
                }
                if (stringExtra.equals("pause") || stringExtra.equals("stop")) {
                    Log.d("XCIPTV_TAG", "Pause or Stop Command Receive from remote!");
                    if (PlayStreamEPGActivity.this.m1.equals("yes")) {
                        PlayStreamEPGActivity.this.V();
                        return;
                    }
                    if (!Config.n.equals("EXO")) {
                        if (Config.n.equals("VLC") && PlayStreamEPGActivity.this.I1.isPlaying()) {
                            PlayStreamEPGActivity.this.I1.pause();
                            PlayStreamEPGActivity.this.A0.setBackgroundResource(R.drawable.btn_player_play);
                            return;
                        }
                        return;
                    }
                    if (PlayStreamEPGActivity.this.z0.equals("paused")) {
                        return;
                    }
                    PlayStreamEPGActivity.this.Q();
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity2.z0 = "paused";
                    playStreamEPGActivity2.A0.setBackgroundResource(R.drawable.btn_player_play);
                    return;
                }
                if (stringExtra.equals("forward")) {
                    PlayStreamEPGActivity.this.J(30000);
                    return;
                }
                if (stringExtra.equals("rewind")) {
                    PlayStreamEPGActivity.this.K(30000);
                    return;
                }
                if (stringExtra.equals("fastforward")) {
                    PlayStreamEPGActivity.this.V();
                    PlayStreamEPGActivity.this.Z0 = new Handler();
                    PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
                    Handler handler = playStreamEPGActivity3.Z0;
                    q3 q3Var = new q3(this);
                    playStreamEPGActivity3.d1 = q3Var;
                    handler.postDelayed(q3Var, 1000L);
                    return;
                }
                if (stringExtra.equals("fastrewind")) {
                    PlayStreamEPGActivity.this.V();
                    PlayStreamEPGActivity.this.Z0 = new Handler();
                    PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                    Handler handler2 = playStreamEPGActivity4.Z0;
                    r3 r3Var = new r3(this);
                    playStreamEPGActivity4.d1 = r3Var;
                    handler2.postDelayed(r3Var, 1000L);
                    return;
                }
                if (stringExtra.equals("volumeup")) {
                    if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                        PlayStreamEPGActivity.this.d0();
                        return;
                    } else {
                        if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                            PlayStreamEPGActivity.this.e0();
                            return;
                        }
                        return;
                    }
                }
                if (stringExtra.equals("volumedown")) {
                    if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                        PlayStreamEPGActivity.this.c0();
                    } else if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                        PlayStreamEPGActivity.this.b0();
                    }
                }
            }
        }
    }

    public class n implements SeekBar.OnSeekBarChangeListener {
        public n() {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z) {
            Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - onStopTrackingTouch-onProgressChanged");
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - onStopTrackingTouch");
        }
    }

    public class n0 extends AsyncTask<Void, Void, Void> {
        public n0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            c.f.a.g5.h hVar = new c.f.a.g5.h(PlayStreamEPGActivity.this.f12608b);
            PlayStreamEPGActivity.this.C1 = new ArrayList<>();
            PlayStreamEPGActivity.this.B1.clear();
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.B1 = hVar.g0(playStreamEPGActivity.D1, Config.z);
            for (int i2 = 0; i2 < PlayStreamEPGActivity.this.B1.size(); i2++) {
                HashMap<String, String> map = new HashMap<>();
                map.put("num", PlayStreamEPGActivity.this.B1.get(i2).a);
                map.put("name", PlayStreamEPGActivity.this.B1.get(i2).f11708b);
                map.put("stream_type", PlayStreamEPGActivity.this.B1.get(i2).f11709c);
                map.put("stream_id", PlayStreamEPGActivity.this.B1.get(i2).f11710d);
                map.put("stream_icon", PlayStreamEPGActivity.this.B1.get(i2).f11711e);
                map.put("epg_channel_id", PlayStreamEPGActivity.this.B1.get(i2).f11712f);
                map.put("added", PlayStreamEPGActivity.this.B1.get(i2).f11713g);
                map.put("category_id", PlayStreamEPGActivity.this.B1.get(i2).f11714h);
                map.put("custom_sid", PlayStreamEPGActivity.this.B1.get(i2).f11715i);
                map.put("tv_archive", PlayStreamEPGActivity.this.B1.get(i2).f11716j);
                map.put("direct_source", PlayStreamEPGActivity.this.B1.get(i2).k);
                map.put("tv_archive_duration", PlayStreamEPGActivity.this.B1.get(i2).l);
                PlayStreamEPGActivity.this.C1.add(map);
            }
            Config.N = new JSONArray((Collection) PlayStreamEPGActivity.this.C1);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onCancelled() {
            super.onCancelled();
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r1) {
            super.onPostExecute(r1);
            PlayStreamEPGActivity.this.v.invalidateViews();
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class o implements SeekBar.OnSeekBarChangeListener {
        public o() {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i2, boolean z) {
            Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - onStopTrackingTouch-onProgressChanged");
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - onStopTrackingTouch");
        }
    }

    public class o0 extends GestureDetector.SimpleOnGestureListener {
        public o0() {
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onDoubleTap(MotionEvent motionEvent) {
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onDown(MotionEvent motionEvent) {
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f2, float f3) {
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public void onLongPress(MotionEvent motionEvent) {
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent2, float f2, float f3) {
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
            if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                if (PlayStreamEPGActivity.this.f12615i.equals(DiskLruCache.VERSION_1)) {
                    PlayStreamEPGActivity.this.X();
                    return true;
                }
                PlayStreamEPGActivity.this.g();
                return true;
            }
            if (!Config.F.equals("yes")) {
                PlayStreamEPGActivity.this.X();
                return true;
            }
            if (PlayStreamEPGActivity.this.f12615i.equals(DiskLruCache.VERSION_1)) {
                PlayStreamEPGActivity.this.X();
                return true;
            }
            PlayStreamEPGActivity.this.g();
            return true;
        }
    }

    public class p implements Runnable {
        public p() {
        }

        @Override // java.lang.Runnable
        public void run() {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.W.postDelayed(playStreamEPGActivity.c0, 900000L);
            PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity2.f12616j.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                return;
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
            try {
                if (Methods.k(simpleDateFormat.parse(playStreamEPGActivity2.f12616j), simpleDateFormat.parse(Methods.L())) > 180) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(playStreamEPGActivity2);
                    builder.setTitle("Sleep").setMessage(Config.f12960g + "going to sleep. Press CANCEL to continue.").setCancelable(false).setCancelable(false).setPositiveButton("CANCEL", new e3(playStreamEPGActivity2));
                    AlertDialog alertDialogCreate = builder.create();
                    alertDialogCreate.show();
                    new Handler().postDelayed(new f3(playStreamEPGActivity2, alertDialogCreate), 15000L);
                }
            } catch (ParseException unused) {
            }
        }
    }

    public class p0 extends AsyncTask<Void, Void, Void> {
        public p0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            ArrayList<HashMap<String, String>> arrayListY = c.e.b.c.i.a.e0.y(playStreamEPGActivity.f12608b, false, "all", playStreamEPGActivity.D1, Config.S[4]);
            Config.s = null;
            Config.s = new JSONArray((Collection) arrayListY);
            for (int i2 = 0; i2 < Config.s.length(); i2++) {
                try {
                    JSONObject jSONObject = Config.s.getJSONObject(i2);
                    jSONObject.getString("name");
                    if (jSONObject.getString("name").equals(Config.S[3])) {
                        Config.T = i2;
                    }
                } catch (JSONException unused) {
                }
            }
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) throws Throwable {
            super.onPostExecute(r2);
            PlayStreamEPGActivity.A(PlayStreamEPGActivity.this, Config.S);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class q implements c.e.b.b.q0.a {
        public q() {
        }

        @Override // c.e.b.b.q0.a
        public void B(c.e.b.b.i1.o0 o0Var, c.e.b.b.k1.i iVar) {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            if (o0Var != playStreamEPGActivity.q1) {
                c.e.b.b.k1.e.a aVar = playStreamEPGActivity.s0.f4762c;
                if (aVar != null) {
                    aVar.c(2);
                    aVar.c(1);
                }
                PlayStreamEPGActivity.this.q1 = o0Var;
            }
        }

        @Override // c.e.b.b.q0.a
        public void E(boolean z) {
        }

        @Override // c.e.b.b.q0.a
        public void G(c.e.b.b.n0 n0Var) {
        }

        @Override // c.e.b.b.q0.a
        public /* synthetic */ void L(boolean z) {
            c.e.b.b.p0.a(this, z);
        }

        @Override // c.e.b.b.q0.a
        public void d() {
        }

        @Override // c.e.b.b.q0.a
        public /* synthetic */ void e(int i2) {
            c.e.b.b.p0.d(this, i2);
        }

        @Override // c.e.b.b.q0.a
        public void f(boolean z, int i2) {
            if (i2 != 2) {
                PlayStreamEPGActivity.this.F.setVisibility(4);
                PlayStreamEPGActivity.this.z0 = "playing";
            } else {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                if (playStreamEPGActivity.n2) {
                    playStreamEPGActivity.F.setVisibility(0);
                }
                PlayStreamEPGActivity.this.z0 = "buffering";
            }
        }

        @Override // c.e.b.b.q0.a
        public void g(boolean z) {
        }

        @Override // c.e.b.b.q0.a
        public void h(int i2) {
        }

        @Override // c.e.b.b.q0.a
        public void n(x0 x0Var, Object obj, int i2) {
        }

        @Override // c.e.b.b.q0.a
        public void o(c.e.b.b.a0 a0Var) {
            int i2 = a0Var.f3061b;
            if (i2 == 0) {
                if (PlayStreamEPGActivity.this.O1.equals("hls")) {
                    PlayStreamEPGActivity.this.O1 = "other";
                } else if (PlayStreamEPGActivity.this.O1.equals("other")) {
                    PlayStreamEPGActivity.this.O1 = "hls";
                }
                PlayStreamEPGActivity.this.q0.Q(false);
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.q0.G(playStreamEPGActivity.M());
                PlayStreamEPGActivity.this.q0.c(true);
                if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity2.q0.a(playStreamEPGActivity2.n1);
                    return;
                }
                return;
            }
            if (i2 != 1) {
                if (i2 != 2) {
                    return;
                }
                if (PlayStreamEPGActivity.this.O1.equals("hls")) {
                    PlayStreamEPGActivity.this.O1 = "other";
                } else if (PlayStreamEPGActivity.this.O1.equals("other")) {
                    PlayStreamEPGActivity.this.O1 = "hls";
                }
                PlayStreamEPGActivity.this.q0.Q(false);
                PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
                playStreamEPGActivity3.q0.G(playStreamEPGActivity3.M());
                PlayStreamEPGActivity.this.q0.c(true);
                if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                    PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity4.q0.a(playStreamEPGActivity4.n1);
                    return;
                }
                return;
            }
            PlayStreamEPGActivity playStreamEPGActivity5 = PlayStreamEPGActivity.this;
            playStreamEPGActivity5.y1 = "yes";
            if (playStreamEPGActivity5.O1.equals("hls")) {
                PlayStreamEPGActivity.this.O1 = "other";
            } else if (PlayStreamEPGActivity.this.O1.equals("other")) {
                PlayStreamEPGActivity.this.O1 = "hls";
            }
            PlayStreamEPGActivity.this.q0.Q(false);
            PlayStreamEPGActivity playStreamEPGActivity6 = PlayStreamEPGActivity.this;
            playStreamEPGActivity6.q0.G(playStreamEPGActivity6.M());
            PlayStreamEPGActivity.this.q0.c(true);
            if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                PlayStreamEPGActivity playStreamEPGActivity7 = PlayStreamEPGActivity.this;
                playStreamEPGActivity7.q0.a(playStreamEPGActivity7.n1);
            }
        }

        @Override // c.e.b.b.q0.a
        public void onRepeatModeChanged(int i2) {
        }

        @Override // c.e.b.b.q0.a
        public /* synthetic */ void s(x0 x0Var, int i2) {
            c.e.b.b.p0.j(this, x0Var, i2);
        }
    }

    public class q0 extends AsyncTask<Void, Void, Void> {
        public q0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.t = null;
            playStreamEPGActivity.t = new JSONArray();
            PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity2.x[playStreamEPGActivity2.i1].equals("99999")) {
                PlayStreamEPGActivity.this.j1.clear();
                PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
                playStreamEPGActivity3.j1 = playStreamEPGActivity3.R.g0(playStreamEPGActivity3.D1, Config.z);
                PlayStreamEPGActivity.this.k1 = new ArrayList<>();
                for (int i2 = 0; i2 < PlayStreamEPGActivity.this.j1.size(); i2++) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("num", PlayStreamEPGActivity.this.j1.get(i2).a);
                    map.put("name", PlayStreamEPGActivity.this.j1.get(i2).f11708b);
                    map.put("stream_type", PlayStreamEPGActivity.this.j1.get(i2).f11709c);
                    map.put("stream_id", PlayStreamEPGActivity.this.j1.get(i2).f11710d);
                    map.put("stream_icon", PlayStreamEPGActivity.this.j1.get(i2).f11711e);
                    map.put("epg_channel_id", PlayStreamEPGActivity.this.j1.get(i2).f11712f);
                    map.put("added", PlayStreamEPGActivity.this.j1.get(i2).f11713g);
                    map.put("category_id", PlayStreamEPGActivity.this.j1.get(i2).f11714h);
                    map.put("custom_sid", PlayStreamEPGActivity.this.j1.get(i2).f11715i);
                    map.put("tv_archive", PlayStreamEPGActivity.this.j1.get(i2).f11716j);
                    map.put("direct_source", PlayStreamEPGActivity.this.j1.get(i2).k);
                    map.put("tv_archive_duration", PlayStreamEPGActivity.this.j1.get(i2).l);
                    PlayStreamEPGActivity.this.k1.add(map);
                }
                PlayStreamEPGActivity.this.t = new JSONArray((Collection) PlayStreamEPGActivity.this.k1);
                return null;
            }
            PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity4.x[playStreamEPGActivity4.i1].equals("99998")) {
                PlayStreamEPGActivity playStreamEPGActivity5 = PlayStreamEPGActivity.this;
                playStreamEPGActivity5.t = Config.s;
                playStreamEPGActivity5.k1 = ChannelListActivity.i0;
                return null;
            }
            PlayStreamEPGActivity.this.j1.clear();
            PlayStreamEPGActivity playStreamEPGActivity6 = PlayStreamEPGActivity.this;
            playStreamEPGActivity6.j1 = playStreamEPGActivity6.R.a0("all", playStreamEPGActivity6.x[playStreamEPGActivity6.i1], playStreamEPGActivity6.D1);
            PlayStreamEPGActivity.this.k1 = new ArrayList<>();
            for (int i3 = 0; i3 < PlayStreamEPGActivity.this.j1.size(); i3++) {
                HashMap<String, String> map2 = new HashMap<>();
                map2.put("num", PlayStreamEPGActivity.this.j1.get(i3).a);
                map2.put("name", PlayStreamEPGActivity.this.j1.get(i3).f11708b);
                map2.put("stream_type", PlayStreamEPGActivity.this.j1.get(i3).f11709c);
                map2.put("stream_id", PlayStreamEPGActivity.this.j1.get(i3).f11710d);
                map2.put("stream_icon", PlayStreamEPGActivity.this.j1.get(i3).f11711e);
                map2.put("epg_channel_id", PlayStreamEPGActivity.this.j1.get(i3).f11712f);
                map2.put("added", PlayStreamEPGActivity.this.j1.get(i3).f11713g);
                map2.put("category_id", PlayStreamEPGActivity.this.j1.get(i3).f11714h);
                map2.put("custom_sid", PlayStreamEPGActivity.this.j1.get(i3).f11715i);
                map2.put("tv_archive", PlayStreamEPGActivity.this.j1.get(i3).f11716j);
                map2.put("direct_source", PlayStreamEPGActivity.this.j1.get(i3).k);
                map2.put("tv_archive_duration", PlayStreamEPGActivity.this.j1.get(i3).l);
                PlayStreamEPGActivity.this.k1.add(map2);
            }
            PlayStreamEPGActivity.this.t = new JSONArray((Collection) PlayStreamEPGActivity.this.k1);
            return null;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r4) {
            super.onPostExecute(r4);
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.I.setText(playStreamEPGActivity.y[playStreamEPGActivity.i1]);
            if (Config.f12963j != "VOD") {
                PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                PlayStreamEPGActivity.this.v.setAdapter((ListAdapter) new x3(playStreamEPGActivity2, playStreamEPGActivity2.k1));
                PlayStreamEPGActivity.this.v.setOnItemLongClickListener(new s3(this));
                PlayStreamEPGActivity.this.v.setOnItemClickListener(new t3(this));
                PlayStreamEPGActivity.this.v.setOnItemSelectedListener(new u3(this));
            }
            try {
                PlayStreamEPGActivity.this.l2 = PlayStreamEPGActivity.this.t.getJSONObject(PlayStreamEPGActivity.this.U).getString("stream_icon");
            } catch (JSONException unused) {
            }
            PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
            if (playStreamEPGActivity3.s) {
                playStreamEPGActivity3.s = false;
                playStreamEPGActivity3.f12612f = playStreamEPGActivity3.f12611e;
            }
            if (Config.O.equals("xtreamcodes")) {
                if (Config.h0 == null) {
                    Config.h0 = new ArrayList();
                }
                PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                playStreamEPGActivity4.L(playStreamEPGActivity4.R.s0(playStreamEPGActivity4.k), "no");
                return;
            }
            if (Config.O.equals("ezserver")) {
                PlayStreamEPGActivity.this.O();
                PlayStreamEPGActivity.this.new r0(null).execute(new Void[0]);
            }
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class r extends AnimatorListenerAdapter {
        public r() {
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            super.onAnimationEnd(animator);
            PlayStreamEPGActivity.this.v.setVisibility(8);
            PlayStreamEPGActivity.this.z.setVisibility(8);
        }
    }

    public class r0 extends AsyncTask<Void, Void, Void> {
        public r0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) throws Throwable {
            String str;
            String[] strArr;
            String str2 = "XCIPTV_TAG";
            Log.d("XCIPTV_TAG", "-------------------------Calling getEPGEZS");
            c.f.a.j5.l lVarU = PlayStreamEPGActivity.this.Q.U(Config.y);
            String str3 = PlayStreamEPGActivity.this.f12612f;
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(lVarU.f11752e, sb, "/server/get_epg_info?token=");
            sb.append(Encrypt.a(PlayStreamEPGActivity.this.f12609c.getString("token", null)));
            sb.append("&ch_name=");
            sb.append(str3);
            sb.append("&from_year=");
            sb.append(Methods.V());
            sb.append("&from_month=");
            char c2 = 1;
            sb.append(String.valueOf(Calendar.getInstance().get(2) + 1));
            sb.append("&to_month=");
            sb.append(String.valueOf(Calendar.getInstance().get(2) + 1));
            String strReplaceAll = sb.toString().replaceAll(" ", "%20").replaceAll("[\\r\\n]+", HttpUrl.FRAGMENT_ENCODE_SET);
            c.a.a.a.a.J("PlayStreamEPGActivity - ", strReplaceAll, "XCIPTV_TAG");
            try {
                String strA = new c.f.a.n5.e().a(strReplaceAll);
                Log.d("XCIPTV_TAG", "data - " + strA);
                int i2 = 1;
                for (String[] strArrSplit = strA.replaceAll("starttime=", "epg--starttime=").split("epg--"); i2 < strArrSplit.length; strArrSplit = strArr) {
                    String[] strArrSplit2 = strArrSplit[i2].split("\\n");
                    PlayStreamEPGActivity.this.W1 = Methods.v(strArrSplit2[0].replaceAll("starttime=", HttpUrl.FRAGMENT_ENCODE_SET));
                    PlayStreamEPGActivity.this.X1 = Methods.v(strArrSplit2[c2].replaceAll("stoptime=", HttpUrl.FRAGMENT_ENCODE_SET));
                    if (Methods.c(PlayStreamEPGActivity.this.X1, PlayStreamEPGActivity.this.Q1).equals("larger")) {
                        if (PlayStreamEPGActivity.this.P1 > 15) {
                            return null;
                        }
                        if (PlayStreamEPGActivity.this.P1 == 0) {
                            strArr = strArrSplit;
                            PlayStreamEPGActivity.this.S1 = strArrSplit2[2].replaceAll("title=", HttpUrl.FRAGMENT_ENCODE_SET);
                            PlayStreamEPGActivity.this.V1 = strArrSplit2[2].replaceAll("title=", HttpUrl.FRAGMENT_ENCODE_SET);
                            str = str2;
                            try {
                                PlayStreamEPGActivity.this.T0.setText(strArrSplit2[3].replaceAll("description=", HttpUrl.FRAGMENT_ENCODE_SET));
                                if (Config.M.equals("24")) {
                                    PlayStreamEPGActivity.this.R1 = Methods.s(PlayStreamEPGActivity.this.f12608b, PlayStreamEPGActivity.this.W1, "yyyyMMddHHmmss", "H:mm") + " - " + Methods.s(PlayStreamEPGActivity.this.f12608b, PlayStreamEPGActivity.this.X1, "yyyyMMddHHmmss", "H:mm");
                                } else {
                                    PlayStreamEPGActivity.this.R1 = Methods.r(PlayStreamEPGActivity.this.W1) + " - " + Methods.r(PlayStreamEPGActivity.this.X1);
                                }
                            } catch (Exception e2) {
                                e = e2;
                            }
                        } else {
                            str = str2;
                            strArr = strArrSplit;
                        }
                        if (PlayStreamEPGActivity.this.P1 == 1) {
                            if (Config.M.equals("24")) {
                                PlayStreamEPGActivity.this.T1 = Methods.s(PlayStreamEPGActivity.this.f12608b, strArrSplit2[0].replaceAll("starttime=", HttpUrl.FRAGMENT_ENCODE_SET), "yyyy/MM/dd HH:mm:ss", "H:mm") + " - " + Methods.s(PlayStreamEPGActivity.this.f12608b, strArrSplit2[1].replaceAll("stoptime=", HttpUrl.FRAGMENT_ENCODE_SET), "yyyy/MM/dd HH:mm:ss", "H:mm");
                            } else {
                                PlayStreamEPGActivity.this.T1 = Methods.r(Methods.v(strArrSplit2[0].replaceAll("starttime=", HttpUrl.FRAGMENT_ENCODE_SET))) + " - " + Methods.r(Methods.v(strArrSplit2[1].replaceAll("stoptime=", HttpUrl.FRAGMENT_ENCODE_SET)));
                            }
                            PlayStreamEPGActivity.this.U1 = strArrSplit2[2].replaceAll("title=", HttpUrl.FRAGMENT_ENCODE_SET);
                        }
                        HashMap<String, String> map = new HashMap<>();
                        map.put("title", strArrSplit2[2].replaceAll("title=", HttpUrl.FRAGMENT_ENCODE_SET));
                        map.put("description", strArrSplit2[3].replaceAll("description=", HttpUrl.FRAGMENT_ENCODE_SET));
                        map.put("start", Methods.r(Methods.v(strArrSplit2[0].replaceAll("starttime=", HttpUrl.FRAGMENT_ENCODE_SET))));
                        map.put("end", Methods.r(Methods.v(strArrSplit2[1].replaceAll("stoptime=", HttpUrl.FRAGMENT_ENCODE_SET))));
                        PlayStreamEPGActivity.this.l1.add(map);
                        PlayStreamEPGActivity.this.P1++;
                        e.printStackTrace();
                        Log.d(str, String.valueOf(e));
                        return null;
                    }
                    str = str2;
                    strArr = strArrSplit;
                    i2 = i2;
                    i2++;
                    c2 = 1;
                    str2 = str;
                }
                return null;
            } catch (Exception e3) {
                e = e3;
                str = str2;
            }
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(Void r5) {
            super.onPostExecute(r5);
            PlayStreamEPGActivity.this.S0.setText(Html.fromHtml(PlayStreamEPGActivity.this.R1 + "<font color=\"#08BF61\"> " + PlayStreamEPGActivity.this.V1 + "</font><br>" + PlayStreamEPGActivity.this.T1 + "<font color=\"#F6A607\"> " + PlayStreamEPGActivity.this.U1 + "</font><br>"));
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.t1.setText(playStreamEPGActivity.f12611e);
            PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
            playStreamEPGActivity2.u1.setText(playStreamEPGActivity2.V1);
            PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
            playStreamEPGActivity3.v1.setText(playStreamEPGActivity3.R1);
            c.b.a.b.d(PlayStreamEPGActivity.this.f12608b).k(PlayStreamEPGActivity.this.l2).g().f(R.drawable.xciptv_tv).y(PlayStreamEPGActivity.this.k2);
            if (PlayStreamEPGActivity.this.l1.size() == 0) {
                PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                playStreamEPGActivity4.t1.setText(playStreamEPGActivity4.f12611e);
                PlayStreamEPGActivity playStreamEPGActivity5 = PlayStreamEPGActivity.this;
                playStreamEPGActivity5.u1.setText(playStreamEPGActivity5.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                PlayStreamEPGActivity.this.v1.setText(HttpUrl.FRAGMENT_ENCODE_SET);
                PlayStreamEPGActivity playStreamEPGActivity6 = PlayStreamEPGActivity.this;
                playStreamEPGActivity6.S0.setText(playStreamEPGActivity6.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                PlayStreamEPGActivity.this.T0.setVisibility(8);
                HashMap<String, String> map = new HashMap<>();
                map.put("title", PlayStreamEPGActivity.this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                map.put("description", PlayStreamEPGActivity.this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                map.put("start", PlayStreamEPGActivity.this.f12608b.getString(R.string.xc_unavailable));
                map.put("end", HttpUrl.FRAGMENT_ENCODE_SET);
                PlayStreamEPGActivity.this.l1.add(map);
            }
            PlayStreamEPGActivity playStreamEPGActivity7 = PlayStreamEPGActivity.this;
            PlayStreamEPGActivity playStreamEPGActivity8 = PlayStreamEPGActivity.this;
            playStreamEPGActivity7.s1 = new y3(playStreamEPGActivity8, playStreamEPGActivity8.l1);
            PlayStreamEPGActivity playStreamEPGActivity9 = PlayStreamEPGActivity.this;
            playStreamEPGActivity9.w.setAdapter((ListAdapter) playStreamEPGActivity9.s1);
            PlayStreamEPGActivity.this.w.setFocusable(false);
            PlayStreamEPGActivity.this.w.setOnItemClickListener(new v3(this));
            PlayStreamEPGActivity playStreamEPGActivity10 = PlayStreamEPGActivity.this;
            Runnable runnable = playStreamEPGActivity10.f1;
            if (runnable != null) {
                playStreamEPGActivity10.e1.removeCallbacks(runnable);
                PlayStreamEPGActivity.this.e1.removeCallbacksAndMessages(null);
            }
            PlayStreamEPGActivity playStreamEPGActivity11 = PlayStreamEPGActivity.this;
            if (!playStreamEPGActivity11.L1) {
                playStreamEPGActivity11.O();
                return;
            }
            playStreamEPGActivity11.L1 = false;
            playStreamEPGActivity11.f12612f = playStreamEPGActivity11.f12611e;
            Runnable runnable2 = playStreamEPGActivity11.f1;
            if (runnable2 != null) {
                playStreamEPGActivity11.e1.removeCallbacks(runnable2);
                PlayStreamEPGActivity.this.e1.removeCallbacksAndMessages(null);
            }
            PlayStreamEPGActivity.this.e1 = new Handler();
            PlayStreamEPGActivity.this.f1 = new w3(this);
            PlayStreamEPGActivity playStreamEPGActivity12 = PlayStreamEPGActivity.this;
            playStreamEPGActivity12.e1.postDelayed(playStreamEPGActivity12.f1, 10000L);
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.P1 = 0;
            playStreamEPGActivity.Q1 = Methods.L();
            PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
            playStreamEPGActivity2.l1 = null;
            playStreamEPGActivity2.l1 = new ArrayList<>();
        }
    }

    public class s extends AnimatorListenerAdapter {
        public s() {
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            super.onAnimationEnd(animator);
            PlayStreamEPGActivity.this.v.setVisibility(0);
            PlayStreamEPGActivity.this.z.setVisibility(0);
        }
    }

    public class s0 extends AsyncTask<Void, Void, Void> {
        public s0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public Void doInBackground(Void[] voidArr) {
            if (Config.h0 != null || !Methods.X()) {
                return null;
            }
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

    public class t implements Runnable {
        public t() {
        }

        @Override // java.lang.Runnable
        public void run() {
            PlayStreamEPGActivity.this.E1.setVisibility(8);
            PlayStreamEPGActivity.this.O0.setVisibility(8);
            PlayStreamEPGActivity.this.N.setVisibility(8);
            PlayStreamEPGActivity.this.d2 = false;
        }
    }

    public class t0 extends AsyncTask<Void, Void, String> {
        public t0(k kVar) {
        }

        @Override // android.os.AsyncTask
        public String doInBackground(Void[] voidArr) throws Throwable {
            String str = "failed";
            try {
                String strA = new c.f.a.n5.e().a(Config.f12956c + "ApiIPTV.php?tag=whatsup&l=" + Methods.g(Config.a) + "&b=" + PlayStreamEPGActivity.this.f12608b.getPackageName() + "&a=" + Config.f12962i);
                if (strA != null) {
                    PlayStreamEPGActivity.this.z1 = new JSONObject(strA).getString("whatsup");
                    str = null;
                } else {
                    PlayStreamEPGActivity.this.z1 = "failed";
                }
            } catch (JSONException unused) {
                PlayStreamEPGActivity.this.z1 = str;
            } catch (Exception unused2) {
                PlayStreamEPGActivity.this.z1 = str;
            }
            return str;
        }

        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            if (PlayStreamEPGActivity.this.z1.equals("failed") || !PlayStreamEPGActivity.this.z1.equals("yes")) {
                return;
            }
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            View viewInflate = LayoutInflater.from(playStreamEPGActivity.f12608b).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(playStreamEPGActivity.f12608b).create();
            ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText("Your License is invalid");
            Button button = (Button) viewInflate.findViewById(R.id.button_yes);
            button.setText("OK");
            button.setOnClickListener(new j3(playStreamEPGActivity, alertDialogCreate));
            alertDialogCreate.show();
        }

        @Override // android.os.AsyncTask
        public void onPreExecute() {
            super.onPreExecute();
        }
    }

    public class u implements View.OnClickListener {
        public u() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Throwable {
            PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
            playStreamEPGActivity.b2 = false;
            playStreamEPGActivity.c2 = false;
            playStreamEPGActivity.a2.setVisibility(8);
            int i2 = SeriesActivity.c0 + 1;
            SeriesActivity.c0 = i2;
            if (i2 < SeriesActivity.a0.length()) {
                PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                if (playStreamEPGActivity2 == null) {
                    throw null;
                }
                try {
                    JSONObject jSONObject = SeriesActivity.a0.getJSONObject(SeriesActivity.c0);
                    c.f.a.j5.l lVarU = playStreamEPGActivity2.Q.U(Config.y);
                    playStreamEPGActivity2.f12613g = Encrypt.a(lVarU.f11752e) + "/series/" + Encrypt.a(lVarU.f11750c) + "/" + Encrypt.a(lVarU.f11751d) + "/";
                    if (jSONObject.getString("direct_source").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                        playStreamEPGActivity2.f12613g += jSONObject.getString("id") + "." + jSONObject.getString("container_extension");
                    } else {
                        playStreamEPGActivity2.f12613g = jSONObject.getString("direct_source");
                    }
                    if (!playStreamEPGActivity2.f12613g.contains("http")) {
                        playStreamEPGActivity2.f12613g = playStreamEPGActivity2.f12614h;
                    }
                    playStreamEPGActivity2.g1 = playStreamEPGActivity2.f12608b.getString(R.string.xc_season) + ": " + jSONObject.getString("season") + " " + playStreamEPGActivity2.f12608b.getString(R.string.xc_episode_no) + ": " + jSONObject.getString("episode_num");
                    playStreamEPGActivity2.f12611e = jSONObject.getString("title");
                    playStreamEPGActivity2.k = jSONObject.getString("id");
                } catch (JSONException unused) {
                }
                playStreamEPGActivity2.T();
                Runnable runnable = playStreamEPGActivity2.a1;
                if (runnable != null) {
                    playStreamEPGActivity2.W0.removeCallbacks(runnable);
                }
                if (Config.n.equals("EXO")) {
                    playStreamEPGActivity2.b(playStreamEPGActivity2.f12613g);
                } else if (Config.n.equals("VLC")) {
                    playStreamEPGActivity2.j(playStreamEPGActivity2.f12613g);
                }
            }
        }
    }

    public class v implements View.OnTouchListener {
        public v() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            return PlayStreamEPGActivity.this.V.onTouchEvent(motionEvent);
        }
    }

    public class w implements Runnable {
        public w() {
        }

        @Override // java.lang.Runnable
        public void run() {
            MediaPlayer mediaPlayer;
            if (Config.n.equals("EXO")) {
                if (PlayStreamEPGActivity.this.q0.getCurrentPosition() < PlayStreamEPGActivity.this.q0.getDuration()) {
                    int duration = (int) (PlayStreamEPGActivity.this.q0.getDuration() / 1000);
                    int currentPosition = (int) (PlayStreamEPGActivity.this.q0.getCurrentPosition() / 1000);
                    PlayStreamEPGActivity.this.V0.setMax(duration);
                    PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                    if (playStreamEPGActivity.i0) {
                        playStreamEPGActivity.V0.setProgress(currentPosition);
                    }
                    PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity2.P0.setText(Methods.b((int) (playStreamEPGActivity2.q0.getCurrentPosition() / 1000)));
                    PlayStreamEPGActivity playStreamEPGActivity3 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity3.Q0.setText(Methods.b((int) (playStreamEPGActivity3.q0.getDuration() / 1000)));
                    if (PlayStreamEPGActivity.this.q0.getCurrentPosition() > PlayStreamEPGActivity.this.q0.getDuration() - 25000 && Config.f12963j.equals("SERIES")) {
                        PlayStreamEPGActivity playStreamEPGActivity4 = PlayStreamEPGActivity.this;
                        if (!playStreamEPGActivity4.b2) {
                            PlayStreamEPGActivity.x(playStreamEPGActivity4);
                            PlayStreamEPGActivity.this.b2 = true;
                        }
                    }
                    if (PlayStreamEPGActivity.this.q0.getCurrentPosition() > PlayStreamEPGActivity.this.q0.getDuration() - 10000 && Config.f12963j.equals("SERIES")) {
                        PlayStreamEPGActivity.this.O0.setVisibility(8);
                        PlayStreamEPGActivity.this.a2.setVisibility(0);
                        PlayStreamEPGActivity.this.Z1.setFocusable(true);
                        PlayStreamEPGActivity.this.Z1.requestFocus();
                        PlayStreamEPGActivity.this.S.l(Config.z + "-" + PlayStreamEPGActivity.this.k);
                        PlayStreamEPGActivity.this.c2 = true;
                    }
                    if (Config.f12963j.equals("SERIES") && PlayStreamEPGActivity.this.q0.getCurrentPosition() > PlayStreamEPGActivity.this.q0.getDuration() - 2000) {
                        PlayStreamEPGActivity.this.Q();
                        PlayStreamEPGActivity playStreamEPGActivity5 = PlayStreamEPGActivity.this;
                        playStreamEPGActivity5.z0 = "paused";
                        playStreamEPGActivity5.A0.setBackgroundResource(R.drawable.btn_player_play);
                    }
                }
            } else if (Config.n.equals("VLC")) {
                int length = (int) (PlayStreamEPGActivity.this.I1.getLength() / 1000);
                if (((int) PlayStreamEPGActivity.this.I1.getTime()) < ((int) PlayStreamEPGActivity.this.I1.getLength())) {
                    PlayStreamEPGActivity.this.V0.setMax(length);
                    int time = (int) (PlayStreamEPGActivity.this.I1.getTime() / 1000);
                    PlayStreamEPGActivity playStreamEPGActivity6 = PlayStreamEPGActivity.this;
                    if (playStreamEPGActivity6.i0) {
                        playStreamEPGActivity6.V0.setProgress(time);
                    }
                    PlayStreamEPGActivity.this.P0.setText(Methods.b(time));
                    PlayStreamEPGActivity playStreamEPGActivity7 = PlayStreamEPGActivity.this;
                    playStreamEPGActivity7.Q0.setText(Methods.b((int) (playStreamEPGActivity7.I1.getLength() / 1000)));
                    if (PlayStreamEPGActivity.this.I1.getTime() > PlayStreamEPGActivity.this.I1.getLength() - 25000 && Config.f12963j.equals("SERIES")) {
                        PlayStreamEPGActivity playStreamEPGActivity8 = PlayStreamEPGActivity.this;
                        if (!playStreamEPGActivity8.b2) {
                            PlayStreamEPGActivity.x(playStreamEPGActivity8);
                            PlayStreamEPGActivity.this.b2 = true;
                        }
                    }
                    if (PlayStreamEPGActivity.this.I1.getTime() > PlayStreamEPGActivity.this.I1.getLength() - 10000 && Config.f12963j.equals("SERIES")) {
                        PlayStreamEPGActivity.this.O0.setVisibility(8);
                        PlayStreamEPGActivity.this.a2.setVisibility(0);
                        PlayStreamEPGActivity.this.Z1.setFocusable(true);
                        PlayStreamEPGActivity.this.Z1.requestFocus();
                        PlayStreamEPGActivity.this.S.l(Config.z + "-" + PlayStreamEPGActivity.this.k);
                        PlayStreamEPGActivity.this.c2 = true;
                    }
                    if (Config.f12963j.equals("SERIES") && PlayStreamEPGActivity.this.I1.getTime() > PlayStreamEPGActivity.this.I1.getLength() - 2000 && (mediaPlayer = PlayStreamEPGActivity.this.I1) != null && mediaPlayer.isPlaying()) {
                        PlayStreamEPGActivity.this.I1.pause();
                        PlayStreamEPGActivity.this.A0.setBackgroundResource(R.drawable.btn_player_play);
                    }
                }
            }
            PlayStreamEPGActivity playStreamEPGActivity9 = PlayStreamEPGActivity.this;
            playStreamEPGActivity9.W0.postDelayed(playStreamEPGActivity9.a1, 1000L);
        }
    }

    public class x implements Runnable {
        public x() {
        }

        @Override // java.lang.Runnable
        public void run() {
            PlayStreamEPGActivity.this.L.setVisibility(8);
            PlayStreamEPGActivity.this.M.setVisibility(8);
        }
    }

    public class y implements View.OnClickListener {
        public y() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Throwable {
            PlayStreamEPGActivity.this.a0();
        }
    }

    public class z implements View.OnClickListener {

        /* JADX INFO: renamed from: b, reason: collision with root package name */
        public final /* synthetic */ AlertDialog f12660b;

        public z(AlertDialog alertDialog) {
            this.f12660b = alertDialog;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Config.n.equals("EXO")) {
                PlayStreamEPGActivity playStreamEPGActivity = PlayStreamEPGActivity.this;
                playStreamEPGActivity.q0.a(playStreamEPGActivity.n1);
                PlayStreamEPGActivity.this.Y();
            } else if (Config.n.equals("VLC")) {
                PlayStreamEPGActivity playStreamEPGActivity2 = PlayStreamEPGActivity.this;
                playStreamEPGActivity2.I1.setTime(playStreamEPGActivity2.n1);
                PlayStreamEPGActivity.this.I1.play();
            }
            this.f12660b.dismiss();
        }
    }

    static {
        CookieManager cookieManager = new CookieManager();
        r2 = cookieManager;
        cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
    }

    public PlayStreamEPGActivity() {
        new ArrayList();
        this.j1 = new ArrayList<>();
        this.m1 = "no";
        this.n1 = 0;
        this.o1 = 0;
        this.w1 = 0;
        this.x1 = 0;
        this.y1 = "no";
        this.A1 = "epg";
        this.B1 = new ArrayList<>();
        this.D1 = "default";
        this.H1 = null;
        this.I1 = null;
        this.L1 = false;
        this.M1 = "no";
        this.N1 = false;
        this.O1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.P1 = 0;
        this.R1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.T1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.U1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.V1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.W1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.X1 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.b2 = false;
        this.c2 = false;
        this.d2 = false;
        this.e2 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.g2 = false;
        this.h2 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.i2 = HttpUrl.FRAGMENT_ENCODE_SET;
        this.n2 = true;
        this.o2 = new v();
        this.p2 = new g0();
    }

    public static void A(PlayStreamEPGActivity playStreamEPGActivity, String[] strArr) throws Throwable {
        playStreamEPGActivity.T();
        playStreamEPGActivity.U();
        playStreamEPGActivity.finish();
        if (Config.f12963j.equals("SERIES")) {
            playStreamEPGActivity.sendBroadcast(new Intent("SeriesActivity_finish_alert"));
        }
        Config.f12963j = "TV";
        c.f.a.j5.l lVarU = new c.f.a.g5.b(playStreamEPGActivity.f12608b).U(Config.y);
        Config.k = strArr[5];
        Intent intent = new Intent(playStreamEPGActivity.f12608b, (Class<?>) PlayStreamEPGActivity.class);
        if (strArr[1].equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.K(lVarU.f11752e, sb, "/live/");
            c.a.a.a.a.K(lVarU.f11750c, sb, "/");
            StringBuilder sbU = c.a.a.a.a.u(c.a.a.a.a.n(lVarU.f11751d, sb, "/"));
            sbU.append(strArr[2]);
            sbU.append(".");
            intent.putExtra("streamurl", c.a.a.a.a.e(playStreamEPGActivity.f12609c, "streamFormat", null, sbU));
        } else {
            intent.putExtra("streamurl", strArr[1]);
        }
        intent.putExtra("name", strArr[3]);
        intent.putExtra("stream_id", strArr[2]);
        intent.putExtra("position", String.valueOf(Config.T));
        playStreamEPGActivity.f12608b.startActivity(intent);
    }

    public static void G(PlayStreamEPGActivity playStreamEPGActivity, String str) {
        View viewInflate = LayoutInflater.from(playStreamEPGActivity.f12608b).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(playStreamEPGActivity.f12608b).create();
        TextView textView = (TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd);
        StringBuilder sbU = c.a.a.a.a.u("Message!\n");
        sbU.append(playStreamEPGActivity.r);
        textView.setText(sbU.toString());
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText("OK");
        button.setOnClickListener(new p3(playStreamEPGActivity, alertDialogCreate, str));
        alertDialogCreate.show();
    }

    public static void H(PlayStreamEPGActivity playStreamEPGActivity) {
        c.e.b.b.k1.c cVar = playStreamEPGActivity.s0;
        if (cVar != null) {
            playStreamEPGActivity.p1 = cVar.d();
        }
    }

    public static void k(PlayStreamEPGActivity playStreamEPGActivity) {
        c.e.b.b.k1.e.a aVar;
        if (playStreamEPGActivity.q0 == null || (aVar = playStreamEPGActivity.s0.f4762c) == null) {
            return;
        }
        for (int i2 = 0; i2 < aVar.a; i2++) {
            if (aVar.f4764c[i2].f4113b != 0) {
                new Button(playStreamEPGActivity);
                w0 w0Var = playStreamEPGActivity.q0;
                w0Var.S();
                int iU = w0Var.f5218c.f3083c[i2].u();
                if (iU == 1) {
                    playStreamEPGActivity.I0.setTag(Integer.valueOf(i2));
                } else if (iU == 2) {
                    playStreamEPGActivity.J0.setTag(Integer.valueOf(i2));
                    playStreamEPGActivity.G0.setTag(0);
                } else if (iU == 3) {
                    playStreamEPGActivity.G0.setTag(Integer.valueOf(i2));
                }
            }
        }
    }

    public static void l(PlayStreamEPGActivity playStreamEPGActivity, String str) {
        View viewInflate = LayoutInflater.from(playStreamEPGActivity.f12608b).inflate(R.layout.xcip_dialog_single_btn, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(playStreamEPGActivity.f12608b).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText(str);
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText("OK");
        button.setOnClickListener(new i3(playStreamEPGActivity, alertDialogCreate));
        alertDialogCreate.show();
    }

    public static void x(PlayStreamEPGActivity playStreamEPGActivity) {
        String str;
        String string;
        if (playStreamEPGActivity == null) {
            throw null;
        }
        try {
            JSONObject jSONObject = SeriesActivity.a0.getJSONObject(SeriesActivity.c0 + 1);
            c.f.a.j5.l lVarU = playStreamEPGActivity.Q.U(Config.y);
            str = Encrypt.a(lVarU.f11752e) + "/series/" + Encrypt.a(lVarU.f11750c) + "/" + Encrypt.a(lVarU.f11751d) + "/";
            try {
                if (jSONObject.getString("direct_source").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                    string = str + jSONObject.getString("id") + "." + jSONObject.getString("container_extension");
                } else {
                    string = jSONObject.getString("direct_source");
                }
            } catch (JSONException e2) {
                e = e2;
                Log.d("XCIPTV_TAG", String.valueOf(e));
                string = str;
            }
        } catch (JSONException e3) {
            e = e3;
            str = HttpUrl.FRAGMENT_ENCODE_SET;
        }
        if ((string != null || string.length() == 0) && !string.contains("http")) {
            String strReplaceAll = string.replaceAll(" ", HttpUrl.FRAGMENT_ENCODE_SET);
            new k3(playStreamEPGActivity, playStreamEPGActivity.f12608b).extract("http://youtube.com/watch?v=" + strReplaceAll, false, false);
        }
    }

    public static void y(PlayStreamEPGActivity playStreamEPGActivity) {
        Runnable runnable = playStreamEPGActivity.f1;
        if (runnable != null) {
            playStreamEPGActivity.e1.removeCallbacks(runnable);
            playStreamEPGActivity.e1.removeCallbacksAndMessages(null);
        }
        Runnable runnable2 = playStreamEPGActivity.h0;
        if (runnable2 != null) {
            playStreamEPGActivity.b0.removeCallbacks(runnable2);
            playStreamEPGActivity.b0.removeCallbacksAndMessages(null);
        }
        playStreamEPGActivity.b0 = new Handler();
        h3 h3Var = new h3(playStreamEPGActivity);
        playStreamEPGActivity.h0 = h3Var;
        playStreamEPGActivity.b0.postDelayed(h3Var, 1500L);
    }

    public static void z(PlayStreamEPGActivity playStreamEPGActivity) {
        if (playStreamEPGActivity.f12609c.contains("announcement")) {
            playStreamEPGActivity.m = playStreamEPGActivity.f12609c.getString("announcement", null);
            playStreamEPGActivity.n = playStreamEPGActivity.f12609c.getString("ann_status", null);
            playStreamEPGActivity.o = playStreamEPGActivity.f12609c.getString("ann_expire", null);
            playStreamEPGActivity.p = playStreamEPGActivity.f12609c.getString("ann_interval", DiskLruCache.VERSION_1);
            playStreamEPGActivity.q = playStreamEPGActivity.f12609c.getString("ann_disappear", DiskLruCache.VERSION_1);
            if (playStreamEPGActivity.n.equals("ACTIVE")) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String strO = Methods.O(simpleDateFormat);
                if (playStreamEPGActivity.o.length() < 15) {
                    playStreamEPGActivity.o = c.a.a.a.a.o(new StringBuilder(), playStreamEPGActivity.o, " 23:59:59");
                }
                if (Methods.d(playStreamEPGActivity.o, strO, simpleDateFormat).equals("larger")) {
                    playStreamEPGActivity.H.setSelected(true);
                    playStreamEPGActivity.H.setText(HttpUrl.FRAGMENT_ENCODE_SET);
                    playStreamEPGActivity.H.setText(playStreamEPGActivity.m);
                    playStreamEPGActivity.K.setAlpha(1.0f);
                }
            }
            playStreamEPGActivity.Z = new Handler();
            c3 c3Var = new c3(playStreamEPGActivity);
            playStreamEPGActivity.f0 = c3Var;
            playStreamEPGActivity.Z.postDelayed(c3Var, Integer.parseInt(playStreamEPGActivity.p) * Utils.DEFAULT_CONNECT_TIMEOUT);
            playStreamEPGActivity.Y = new Handler();
            d3 d3Var = new d3(playStreamEPGActivity);
            playStreamEPGActivity.e0 = d3Var;
            playStreamEPGActivity.Y.postDelayed(d3Var, Integer.parseInt(playStreamEPGActivity.q) * Utils.DEFAULT_CONNECT_TIMEOUT);
        }
    }

    public final c.e.b.b.m1.k.a I(boolean z2) {
        c.e.b.b.m1.p pVar = z2 ? q2 : null;
        Context context = this.f12608b;
        return new c.e.b.b.m1.r(context, pVar, new c.e.b.b.m1.t(c.e.b.b.n1.c0.N(context, Config.f12962i), pVar));
    }

    public final void J(int i2) {
        N();
        if (!Config.n.equals("EXO")) {
            if (Config.n.equals("VLC") && this.I1.isPlaying()) {
                long j2 = i2;
                if (this.I1.getTime() + j2 > this.I1.getLength()) {
                    MediaPlayer mediaPlayer = this.I1;
                    mediaPlayer.setTime(mediaPlayer.getTime() - j2);
                    return;
                } else {
                    MediaPlayer mediaPlayer2 = this.I1;
                    mediaPlayer2.setTime(mediaPlayer2.getTime() + j2);
                    return;
                }
            }
            return;
        }
        long j3 = i2;
        if (this.q0.getCurrentPosition() + j3 <= this.q0.getDuration()) {
            this.q0.a((int) (this.q0.getCurrentPosition() + j3));
            this.V0.setProgress((int) (this.q0.getCurrentPosition() / 1000));
        } else {
            w0 w0Var = this.q0;
            w0Var.a(w0Var.getDuration() - 2000);
            V();
            SeekBar seekBar = this.V0;
            seekBar.setProgress(seekBar.getProgress());
        }
    }

    public final void K(int i2) {
        N();
        if (Config.n.equals("EXO")) {
            long j2 = i2;
            if (this.q0.getCurrentPosition() - j2 < 0) {
                this.q0.a(1L);
                V();
                return;
            } else {
                this.q0.a((int) (this.q0.getCurrentPosition() - j2));
                this.V0.setProgress((int) (this.q0.getCurrentPosition() / 1000));
                return;
            }
        }
        if (Config.n.equals("VLC") && this.I1.isPlaying()) {
            long j3 = i2;
            if (this.I1.getTime() < j3) {
                this.I1.setTime(0L);
            } else {
                MediaPlayer mediaPlayer = this.I1;
                mediaPlayer.setTime(mediaPlayer.getTime() - j3);
            }
        }
    }

    public final void L(String str, String str2) {
        boolean z2;
        String str3;
        String str4;
        String str5;
        String str6;
        String str7;
        String str8;
        String str9;
        Log.d("XCIPTV_TAG", "-------------------------Calling getEPGXC");
        this.l1 = new ArrayList<>();
        String strL = Methods.L();
        c.b.a.b.d(this.f12608b).k(this.l2).g().f(R.drawable.xciptv_tv).y(this.k2);
        String str10 = HttpUrl.FRAGMENT_ENCODE_SET;
        String str11 = HttpUrl.FRAGMENT_ENCODE_SET;
        String str12 = str11;
        String str13 = str12;
        String str14 = str13;
        int i2 = 0;
        int i3 = 0;
        while (true) {
            String str15 = "end";
            String str16 = "start";
            if (i2 >= Config.h0.size()) {
                break;
            }
            String str17 = str11;
            if (Config.h0.get(i2).f11678c.equals(str)) {
                str4 = str12;
                String strU = Methods.U(Config.h0.get(i2).a, this.w1, this.x1);
                str5 = str13;
                String strU2 = Methods.U(Config.h0.get(i2).f11677b, this.w1, this.x1);
                if (Methods.c(strU2, strL).equals("larger")) {
                    if (i3 > 15) {
                        break;
                    }
                    strL = strL;
                    String str18 = str14;
                    if (i3 == 0) {
                        String str19 = Config.h0.get(i2).f11679d;
                        String str20 = Config.h0.get(i2).f11679d;
                        String str21 = Config.h0.get(i2).f11679d;
                        if (Config.M.equals("24")) {
                            str9 = Methods.s(this.f12608b, strU, "yyyyMMddHHmmss", "H:mm") + " - " + Methods.s(this.f12608b, strU2, "yyyyMMddHHmmss", "H:mm");
                        } else {
                            str9 = Methods.r(strU) + " - " + Methods.r(strU2);
                        }
                        this.T0.setText(Config.h0.get(i2).f11680e);
                        str7 = str20;
                        str6 = str9;
                    } else {
                        str15 = "end";
                        str6 = str17;
                        str7 = str18;
                    }
                    if (i3 == 1) {
                        if (Config.M.equals("24")) {
                            str8 = Methods.s(this.f12608b, Methods.U(Config.h0.get(i2).a, this.w1, this.x1), "yyyyMMddHHmmss", "H:mm") + " - " + Methods.s(this.f12608b, Methods.U(Config.h0.get(i2).f11677b, this.w1, this.x1), "yyyyMMddHHmmss", "H:mm");
                        } else {
                            str8 = Methods.r(Methods.U(Config.h0.get(i2).a, this.w1, this.x1)) + " - " + Methods.r(Methods.U(Config.h0.get(i2).f11677b, this.w1, this.x1));
                        }
                        str12 = str8;
                        str13 = Config.h0.get(i2).f11679d;
                    } else {
                        strU = strU;
                        i3 = i3;
                        str16 = "start";
                        str12 = str4;
                        str13 = str5;
                    }
                    this.S0.setText(Html.fromHtml("<font color=\"#08BF61\"> <b>" + str7 + " </b>" + str6 + "</font>  <font color=\"#F6A607\"> NEXT: <b>" + str13 + "</b> " + str12 + "</font>"));
                    if (str2.equals("no")) {
                        this.t1.setText(this.f12611e.toUpperCase());
                        this.u1.setText(str7);
                        this.v1.setText(str6);
                    }
                    HashMap<String, String> map = new HashMap<>();
                    map.put("title", Config.h0.get(i2).f11679d);
                    map.put("description", Config.h0.get(i2).f11680e);
                    map.put(str16, Methods.r(strU));
                    map.put(str15, Methods.r(strU2));
                    this.l1.add(map);
                    i3++;
                    str11 = str6;
                    str14 = str7;
                }
                i2++;
                strL = strL;
                str10 = str10;
            } else {
                str4 = str12;
                str5 = str13;
            }
            str11 = str17;
            str12 = str4;
            str13 = str5;
            str14 = str14;
            i3 = i3;
            i2++;
            strL = strL;
            str10 = str10;
        }
        String str22 = str10;
        if (this.l1.size() == 0) {
            if (str2.equals("no")) {
                this.t1.setText(this.f12611e.toUpperCase());
                this.u1.setText(this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                str3 = str22;
                this.v1.setText(str3);
                this.S0.setText(this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
                this.T0.setVisibility(8);
            } else {
                str3 = str22;
            }
            HashMap<String, String> map2 = new HashMap<>();
            map2.put("title", this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
            map2.put("description", this.f12608b.getString(R.string.xc_epg_not_available_for_this_channel));
            map2.put("start", this.f12608b.getString(R.string.xc_unavailable));
            map2.put("end", str3);
            this.l1.add(map2);
            z2 = false;
        } else {
            z2 = false;
            this.T0.setVisibility(0);
        }
        y3 y3Var = new y3(this, this.l1);
        this.s1 = y3Var;
        this.w.setAdapter((ListAdapter) y3Var);
        this.w.setFocusable(z2);
        this.w.setOnItemClickListener(new b0());
        if (!this.L1) {
            O();
            return;
        }
        this.L1 = z2;
        Runnable runnable = this.f1;
        if (runnable != null) {
            this.e1.removeCallbacks(runnable);
            this.e1.removeCallbacksAndMessages(null);
        }
        this.e1 = new Handler();
        c0 c0Var = new c0();
        this.f1 = c0Var;
        this.e1.postDelayed(c0Var, 15000L);
    }

    public final c.e.b.b.i1.x M() {
        if (!Config.f12963j.equals("VOD")) {
            return new c.e.b.b.i1.x(this.w0);
        }
        if (!this.g2) {
            return new c.e.b.b.i1.x(this.w0);
        }
        if (this.h2.equals(HttpUrl.FRAGMENT_ENCODE_SET) && this.h2 == null) {
            return new c.e.b.b.i1.x(this.w0);
        }
        Uri uri = Uri.parse(this.h2);
        c.e.b.b.e0 e0VarS = c.e.b.b.e0.s(null, org.videolan.libvlc.media.MediaPlayer.MEDIA_MIMETYPE_TEXT_SUBRIP, null, -1, -1, HttpUrl.FRAGMENT_ENCODE_SET, null, Long.MAX_VALUE);
        c.e.b.b.m1.k.a aVar = this.r0;
        if (aVar == null) {
            throw null;
        }
        c.e.b.b.i1.c0 c0Var = new c.e.b.b.i1.c0(this.w0, new c.e.b.b.i1.m0(uri, aVar, e0VarS, -9223372036854775807L, new c.e.b.b.m1.u(), false, null, null));
        this.x0 = c0Var;
        return new c.e.b.b.i1.x(c0Var);
    }

    public final void N() {
        this.i0 = false;
        this.a0 = new Handler();
        g3 g3Var = new g3(this);
        this.g0 = g3Var;
        this.a0.postDelayed(g3Var, 10000L);
        Runnable runnable = this.b1;
        if (runnable != null) {
            this.X0.removeCallbacks(runnable);
            this.X0.removeCallbacksAndMessages(null);
        }
        this.X0 = new Handler();
        t tVar = new t();
        this.b1 = tVar;
        this.X0.postDelayed(tVar, 10000L);
    }

    public final void O() {
        this.v.clearFocus();
        this.v.requestFocus();
        this.v.setSelection(this.U);
        y3 y3Var = this.s1;
        if (y3Var != null) {
            y3Var.notifyDataSetChanged();
        }
    }

    public final void P() {
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            this.L1 = true;
            if (!this.f12615i.equals(DiskLruCache.VERSION_1) || this.i1 >= this.u.length() - 1) {
                return;
            }
            this.i1++;
            new q0(null).execute(new Void[0]);
        }
    }

    public final void Q() {
        w0 w0Var = this.q0;
        if (w0Var != null) {
            w0Var.c(false);
            this.q0.getPlaybackState();
        }
    }

    public final void R() {
        Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - Calling playerEPGView");
        this.A1 = "epg";
        this.v.setVisibility(0);
        this.O0.setVisibility(8);
        this.N.setVisibility(8);
        this.d2 = false;
        if (Config.F.equals("yes")) {
            this.v.setVisibility(0);
            this.z.setVisibility(0);
            this.C.setVisibility(0);
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.O.getLayoutParams();
            int i2 = this.m0;
            layoutParams.width = (int) (((double) i2) * 0.45d);
            layoutParams.height = (int) (((double) i2) * 0.45d * 0.56d);
            float f2 = this.E;
            layoutParams.setMargins(((int) (((double) i2) * 0.3d)) + ((int) (f2 * 2.0f)), (int) (f2 * 2.0f), 0, 0);
            this.O.setLayoutParams(layoutParams);
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) this.B.getLayoutParams();
            int i3 = this.m0;
            layoutParams2.width = (int) (((double) i3) * 0.25d);
            layoutParams2.height = (int) (((double) i3) * 0.45d * 0.56d);
            float f3 = this.E;
            layoutParams2.setMargins(((int) (((double) i3) * 0.3d)) + ((int) (((double) i3) * 0.45d)) + ((int) (6.0f * f3)), (int) (f3 * 2.0f), (int) (f3 * 2.0f), 0);
            this.B.setLayoutParams(layoutParams2);
            LinearLayout.LayoutParams layoutParams3 = (LinearLayout.LayoutParams) this.w.getLayoutParams();
            int i4 = (int) (((double) this.m0) * 0.3d);
            float f4 = this.E;
            layoutParams3.setMargins(i4 + ((int) (f4 * 2.0f)), (int) (f4 * 2.0f), (int) (f4 * 2.0f), 0);
            this.w.setLayoutParams(layoutParams3);
            LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) this.U0.getLayoutParams();
            layoutParams4.setMargins((int) (((double) this.m0) * 0.3d), 0, 0, 0);
            this.U0.setLayoutParams(layoutParams4);
            if (Config.n.equals("VLC")) {
                h();
            }
        }
        O();
    }

    public final void S() {
        int i2;
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            this.L1 = true;
            if (!this.f12615i.equals(DiskLruCache.VERSION_1) || (i2 = this.i1) <= 0) {
                return;
            }
            this.i1 = i2 - 1;
            new q0(null).execute(new Void[0]);
        }
    }

    public final void T() throws Throwable {
        MediaPlayer mediaPlayer;
        if (!Config.n.equals("EXO")) {
            if (!Config.n.equals("VLC") || (mediaPlayer = this.I1) == null) {
                return;
            }
            mediaPlayer.release();
            return;
        }
        if (this.q0 != null) {
            if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                a();
            }
            this.q0.c(false);
            this.q0.H();
            this.q0 = null;
            this.s0 = null;
            this.r0 = null;
            this.u0 = null;
            this.v0 = null;
        }
    }

    public final void U() {
        Runnable runnable = this.c0;
        if (runnable != null) {
            this.W.removeCallbacks(runnable);
        }
        Runnable runnable2 = this.d0;
        if (runnable2 != null) {
            this.X.removeCallbacks(runnable2);
        }
        Runnable runnable3 = this.e0;
        if (runnable3 != null) {
            this.Y.removeCallbacks(runnable3);
        }
        Runnable runnable4 = this.f0;
        if (runnable4 != null) {
            this.Z.removeCallbacks(runnable4);
        }
        Runnable runnable5 = this.a1;
        if (runnable5 != null) {
            this.W0.removeCallbacks(runnable5);
        }
        Runnable runnable6 = this.c1;
        if (runnable6 != null) {
            this.Y0.removeCallbacks(runnable6);
        }
        Runnable runnable7 = this.b1;
        if (runnable7 != null) {
            this.X0.removeCallbacks(runnable7);
        }
        Runnable runnable8 = this.g0;
        if (runnable8 != null) {
            this.a0.removeCallbacks(runnable8);
        }
        Runnable runnable9 = this.d1;
        if (runnable9 != null) {
            this.Z0.removeCallbacks(runnable9);
        }
        Runnable runnable10 = this.f1;
        if (runnable10 != null) {
            this.e1.removeCallbacks(runnable10);
        }
        Runnable runnable11 = this.h0;
        if (runnable11 != null) {
            this.b0.removeCallbacks(runnable11);
        }
    }

    public final void V() {
        this.m1 = "no";
        this.J.setVisibility(8);
        Runnable runnable = this.d1;
        if (runnable != null) {
            this.Z0.removeCallbacks(runnable);
        }
    }

    public final void W() {
        View viewInflate = LayoutInflater.from(this.f12608b).inflate(R.layout.xciptv_dialog, (ViewGroup) null);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.f12608b).create();
        ((TextView) c.a.a.a.a.x(alertDialogCreate.getWindow(), new ColorDrawable(Color.parseColor("#4f000000")), alertDialogCreate, viewInflate, R.id.txt_title_xd)).setText("Do you want to Resume Playback?");
        Button button = (Button) viewInflate.findViewById(R.id.button_yes);
        button.setText("Resume");
        button.setOnClickListener(new z(alertDialogCreate));
        Button button2 = (Button) viewInflate.findViewById(R.id.button_no);
        button2.setText("From Start");
        button2.setOnClickListener(new a0(alertDialogCreate));
        alertDialogCreate.show();
    }

    public final void X() {
        this.A1 = "full";
        this.O.setLayoutParams(new FrameLayout.LayoutParams(this.m0, this.l0));
        if (Config.n.equals("VLC")) {
            i();
        }
        g();
        Rect rect = new Rect();
        O();
        this.z.getLocalVisibleRect(rect);
        Log.d("XCIPTV_TAG", "PlayStreamEPGActivity - " + rect.left);
        if (rect.left == 0) {
            this.f12615i = "0";
            this.z.animate().translationX(-((int) (((double) this.k0) * 0.4d))).alpha(0.0f).setDuration(600L).setListener(new r());
            this.C.setVisibility(8);
        } else {
            this.f12615i = DiskLruCache.VERSION_1;
            this.z.animate().translationX(0.0f).alpha(1.0f).setDuration(100L).setListener(new s());
            R();
        }
    }

    public final void Y() {
        this.q0.c(true);
        this.q0.getPlaybackState();
    }

    public final void Z() throws Throwable {
        if (this.U >= this.t.length() || !this.f12615i.equals("0")) {
            return;
        }
        int i2 = this.U + 1;
        this.U = i2;
        try {
            this.f12611e = this.t.getJSONObject(i2).getString("name");
            this.l2 = this.t.getJSONObject(this.U).getString("stream_icon");
            this.k = this.t.getJSONObject(this.U).getString("stream_id");
            this.t.getJSONObject(this.U).getString("epg_channel_id");
            if (this.t.getJSONObject(this.U).getString("direct_source").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                this.f12613g = Encrypt.a(Config.A) + "/live/" + Encrypt.a(Config.B) + "/" + Encrypt.a(Config.C) + "/" + this.k + "." + this.f12609c.getString("streamFormat", null);
            } else {
                this.f12613g = this.t.getJSONObject(this.U).getString("direct_source");
            }
            if (Config.n.equals("EXO")) {
                b(this.f12613g);
            } else if (Config.n.equals("VLC")) {
                j(this.f12613g);
            }
            g();
            this.t1.setText(this.f12611e);
            this.R0.setText(this.f12611e);
            this.i2 = this.y[this.i1];
        } catch (JSONException unused) {
        }
        if (Config.O.equals("xtreamcodes")) {
            if (Config.h0 == null) {
                Config.h0 = new ArrayList();
            }
            L(this.R.s0(this.k), "no");
        } else if (Config.O.equals("ezserver")) {
            new r0(null).execute(new Void[0]);
        }
    }

    public final void a() throws Throwable {
        String str = Config.z + "-" + this.k;
        if (Config.n.equals("EXO")) {
            String strValueOf = String.valueOf(this.q0.getCurrentPosition());
            if (Integer.parseInt(strValueOf) <= 15000 || this.q0.getCurrentPosition() >= this.q0.getDuration() - 119000) {
                if (this.q0.getCurrentPosition() <= this.q0.getDuration() - 120000) {
                    this.R.p0(str);
                    return;
                }
                this.R.p0(str);
                if (Config.f12963j.equals("SERIES")) {
                    this.S.l(str);
                    return;
                }
                return;
            }
            if (!Config.f12963j.equals("SERIES")) {
                this.R.n0(this.f12611e, str, strValueOf);
                return;
            }
            this.R.n0(Config.z + "-" + SeriesActivity.e0, str, strValueOf);
            return;
        }
        if (Config.n.equals("VLC")) {
            String strValueOf2 = String.valueOf(this.I1.getTime());
            if (this.I1.getTime() <= 15000 || this.I1.getTime() >= this.I1.getLength() - 119000) {
                if (this.I1.getTime() <= this.I1.getLength() - 120000) {
                    this.R.p0(str);
                    return;
                }
                this.R.p0(str);
                if (Config.f12963j.equals("SERIES")) {
                    this.S.l(str);
                    return;
                }
                return;
            }
            if (!Config.f12963j.equals("SERIES")) {
                this.R.n0(this.f12611e, str, strValueOf2);
                return;
            }
            this.R.n0(Config.z + "-" + SeriesActivity.e0, str, strValueOf2);
        }
    }

    public final void a0() throws Throwable {
        if (this.U <= 0 || !this.f12615i.equals("0")) {
            return;
        }
        int i2 = this.U - 1;
        this.U = i2;
        try {
            this.f12611e = this.t.getJSONObject(i2).getString("name");
            this.l2 = this.t.getJSONObject(this.U).getString("stream_icon");
            this.k = this.t.getJSONObject(this.U).getString("stream_id");
            this.t.getJSONObject(this.U).getString("epg_channel_id");
            if (this.t.getJSONObject(this.U).getString("direct_source").equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                this.f12613g = Encrypt.a(Config.A) + "/live/" + Encrypt.a(Config.B) + "/" + Encrypt.a(Config.C) + "/" + this.k + "." + this.f12609c.getString("streamFormat", null);
            } else {
                this.f12613g = this.t.getJSONObject(this.U).getString("direct_source");
            }
            if (Config.n.equals("EXO")) {
                b(this.f12613g);
            } else if (Config.n.equals("VLC")) {
                j(this.f12613g);
            }
            g();
            this.t1.setText(this.f12611e);
            this.R0.setText(this.f12611e);
            this.i2 = this.y[this.i1];
        } catch (JSONException unused) {
        }
        if (Config.O.equals("xtreamcodes")) {
            if (Config.h0 == null) {
                Config.h0 = new ArrayList();
            }
            L(this.R.s0(this.k), "no");
        } else if (Config.O.equals("ezserver")) {
            new r0(null).execute(new Void[0]);
        }
    }

    /* JADX WARN: Code duplicated, block: B:64:0x0275  */
    public void b(String str) throws Throwable {
        c.e.b.b.k1.h.b dVar;
        c.e.b.b.i1.z zVarA;
        Log.d("XCIPTV_TAG", str);
        T();
        this.t0 = null;
        this.t0 = new c.e.b.b.m1.t(Config.f12962i, null, 8000, 8000, true);
        if (!this.k.equals(this.e2)) {
            this.e2 = this.k;
            this.f12616j = Methods.L();
            if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                this.S0.setText(this.g1);
            }
        }
        this.y0 = true;
        this.r0 = new c.e.b.b.m1.r(this, this.t0);
        Intent intent = getIntent();
        String stringExtra = intent.getStringExtra("abr_algorithm");
        if (stringExtra == null || "default".equals(stringExtra)) {
            dVar = new c.e.b.b.k1.a.d();
        } else {
            if (!"random".equals(stringExtra)) {
                Toast.makeText(getApplicationContext(), "Unrecognized ABR algorithm", 1).show();
                finish();
                return;
            }
            dVar = new c.e.b.b.k1.f.a();
        }
        if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
            c.e.b.b.k1.c.d dVar2 = new c.e.b.b.k1.c.d(this.f12608b);
            boolean booleanExtra = intent.getBooleanExtra("tunneling", false);
            if (c.e.b.b.n1.c0.a >= 21 && booleanExtra) {
                dVar2.y = c.e.b.b.u.a(this.f12608b);
            }
            this.p1 = dVar2.b();
            c.e.b.b.k1.c cVar = new c.e.b.b.k1.c(this.f12608b, dVar);
            this.s0 = cVar;
            cVar.j(this.p1);
            this.q1 = null;
        } else {
            c.e.b.b.k1.a.d dVar3 = new c.e.b.b.k1.a.d();
            this.u0 = dVar3;
            this.s0 = new c.e.b.b.k1.c(this.f12608b, dVar3);
        }
        b.u.u.v(true);
        c.e.b.b.x.a(1500, 0, "bufferForPlaybackMs", "0");
        c.e.b.b.x.a(2000, 0, "bufferForPlaybackAfterRebufferMs", "0");
        c.e.b.b.x.a(25000, 1500, "minBufferMs", "bufferForPlaybackMs");
        c.e.b.b.x.a(25000, 2000, "minBufferMs", "bufferForPlaybackAfterRebufferMs");
        c.e.b.b.x.a(50000, 25000, "maxBufferMs", "minBufferMs");
        b.u.u.v(true);
        c.e.b.b.x xVar = new c.e.b.b.x(new c.e.b.b.m1.o(true, 65536), 25000, 25000, 50000, 1500, 2000, -1, true, 0, false);
        c.e.b.b.z zVar = new c.e.b.b.z(this);
        zVar.f5257c = 2;
        this.v0 = zVar;
        Context context = this.f12608b;
        new c.e.b.b.k1.c(context, new c.e.b.b.k1.a.d());
        new c.e.b.b.x();
        c.e.b.b.m1.p pVarK = c.e.b.b.m1.p.k(context);
        Looper looperC = c.e.b.b.n1.c0.C();
        c.e.b.b.a1.a aVar = new c.e.b.b.a1.a(c.e.b.b.n1.e.a);
        c.e.b.b.n1.e eVar = c.e.b.b.n1.e.a;
        c.e.b.b.k1.c cVar2 = this.s0;
        b.u.u.v(true);
        b.u.u.v(true);
        b.u.u.v(true);
        w0 w0Var = new w0(context, zVar, cVar2, xVar, c.e.b.b.d1.n.a, pVarK, aVar, eVar, looperC);
        this.q0 = w0Var;
        q qVar = new q();
        w0Var.S();
        w0Var.f5218c.f3088h.addIfAbsent(new c.e.b.b.s.a(qVar));
        float f2 = 0.5f;
        int i2 = 50;
        if (this.f12609c.contains("last_volume")) {
            String string = this.f12609c.getString("last_volume", null);
            if (this.f12609c.getString("last_volume", null) != null) {
                i2 = Integer.parseInt(string);
                f2 = i2 / 100.0f;
            }
        }
        this.p0.setPlayer(this.q0);
        this.p0.setResizeMode(this.o1);
        Uri uri = Uri.parse(str);
        c.e.b.b.f1.f fVar = new c.e.b.b.f1.f();
        fVar.b(1);
        fVar.c(8);
        fVar.c(1);
        int iP = c.e.b.b.n1.c0.P(uri.getLastPathSegment());
        if (iP != 0) {
            if (iP != 1) {
                if (iP != 2) {
                    if (iP == 3) {
                    }
                    throw new IllegalStateException(c.a.a.a.a.g("Unsupported type: ", iP));
                }
                if (this.O1.equals(HttpUrl.FRAGMENT_ENCODE_SET) && !this.O1.equals("other")) {
                    if (this.O1.equals("hls")) {
                        this.O1 = "hls";
                        HlsMediaSource.Factory factory = new HlsMediaSource.Factory(this.r0);
                        factory.b(new c.e.b.b.i1.t0.f(1, false));
                        zVarA = factory.a(uri);
                    }
                    throw new IllegalStateException(c.a.a.a.a.g("Unsupported type: ", iP));
                }
                this.O1 = "other";
                zVarA = new c.e.b.b.i1.e0(uri, this.r0, fVar, c.e.b.b.d1.n.a, new c.e.b.b.m1.u(), null, 1048576, null);
            } else {
                new SsMediaSource.Factory(new c.e.b.b.i1.u0.b.a(this.r0), I(false)).a(uri);
            }
            if (this.O1.equals(HttpUrl.FRAGMENT_ENCODE_SET) || this.O1.equals("hls")) {
                this.O1 = "hls";
                HlsMediaSource.Factory factory2 = new HlsMediaSource.Factory(this.r0);
                factory2.b(new c.e.b.b.i1.t0.f(1, false));
                zVarA = factory2.a(uri);
            } else if (this.O1.equals("other")) {
                this.O1 = "other";
                zVarA = new c.e.b.b.i1.e0(uri, this.r0, fVar, c.e.b.b.d1.n.a, new c.e.b.b.m1.u(), null, 1048576, null);
            } else if (this.O1.equals(HttpUrl.FRAGMENT_ENCODE_SET)) {
                this.O1 = "other";
                zVarA = new c.e.b.b.i1.e0(uri, this.r0, fVar, c.e.b.b.d1.n.a, new c.e.b.b.m1.u(), null, 1048576, null);
            } else {
                this.O1 = "other";
                zVarA = new c.e.b.b.i1.e0(uri, this.r0, fVar, c.e.b.b.d1.n.a, new c.e.b.b.m1.u(), null, 1048576, null);
            }
        } else {
            zVarA = new DashMediaSource.Factory(new c.e.b.b.i1.s0.h.a(this.r0), I(false)).a(uri);
        }
        this.w0 = zVarA;
        this.q0.G(M());
        this.q0.c(true);
        this.q0.P(f2);
        this.q0.c(this.y0);
        this.n0.setProgress(i2);
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            return;
        }
        if (Config.f12963j.equals("VOD")) {
            this.S0.setText(this.g1);
            if (this.M1.equals("no")) {
                int iO0 = this.R.o0(Config.z + "-" + this.k);
                this.n1 = iO0;
                if (iO0 > 0) {
                    if (this.y1.equals("no")) {
                        Q();
                        this.R.p0(Config.z + "-" + this.k);
                        W();
                    } else {
                        this.y1 = "no";
                    }
                }
                f();
                return;
            }
            return;
        }
        if (Config.f12963j.equals("SERIES")) {
            this.S0.setText(this.g1);
            int iO1 = this.R.o0(Config.z + "-" + this.k);
            this.n1 = iO1;
            if (iO1 > 0) {
                if (this.y1.equals("no")) {
                    Q();
                    this.R.p0(Config.z + "-" + this.k);
                    W();
                } else {
                    this.y1 = "no";
                }
            }
            f();
        }
    }

    public final void b0() {
        if (Config.n.equals("EXO")) {
            if (this.d2 || this.c2) {
                return;
            }
            float f2 = this.q0.C;
            this.h1 = f2;
            this.o0.setProgress((int) (f2 * 100.0f));
            this.M.setVisibility(0);
            if (this.h1 > 0.0f) {
                c();
                float f3 = this.h1 - 0.1f;
                this.h1 = f3;
                this.q0.P(f3);
                this.o0.setProgress((int) (this.h1 * 100.0f));
                this.f12610d.putString("last_volume", String.valueOf((int) (this.h1 * 100.0f)));
                this.f12610d.commit();
                return;
            }
            return;
        }
        if (!Config.n.equals("VLC") || Methods.Z() || this.d2 || this.c2) {
            return;
        }
        float volume = this.I1.getVolume();
        this.h1 = volume;
        this.o0.setProgress((int) volume);
        this.M.setVisibility(0);
        if (this.h1 > 0.0f) {
            c();
            float f4 = this.h1 - 10.0f;
            this.h1 = f4;
            this.I1.setVolume((int) f4);
            this.o0.setProgress((int) this.h1);
            this.f12610d.putString("last_volume_vlc", String.valueOf((int) this.h1));
            this.f12610d.commit();
        }
    }

    public final void c() {
        Runnable runnable = this.c1;
        if (runnable != null) {
            this.Y0.removeCallbacks(runnable);
            this.Y0.removeCallbacks(null);
        }
        this.Y0 = new Handler();
        x xVar = new x();
        this.c1 = xVar;
        this.Y0.postDelayed(xVar, 4000L);
    }

    public final void c0() {
        if (Config.n.equals("EXO")) {
            if (this.d2 || this.c2) {
                return;
            }
            if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                float f2 = this.q0.C;
                this.h1 = f2;
                this.n0.setProgress((int) (f2 * 100.0f));
                this.L.setVisibility(0);
                if (this.h1 > 0.0f) {
                    c();
                    float f3 = this.h1 - 0.1f;
                    this.h1 = f3;
                    this.q0.P(f3);
                    this.n0.setProgress((int) (this.h1 * 100.0f));
                    this.f12610d.putString("last_volume", String.valueOf((int) (this.h1 * 100.0f)));
                    this.f12610d.commit();
                    return;
                }
                return;
            }
            return;
        }
        if (!Config.n.equals("VLC") || Methods.Z() || this.d2 || this.c2) {
            return;
        }
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            float volume = this.I1.getVolume();
            this.h1 = volume;
            this.n0.setProgress((int) volume);
            this.L.setVisibility(0);
            if (this.h1 > 0.0f) {
                c();
                float f4 = this.h1 - 10.0f;
                this.h1 = f4;
                this.I1.setVolume((int) f4);
                this.n0.setProgress((int) this.h1);
                this.f12610d.putString("last_volume_vlc", String.valueOf((int) this.h1));
                this.f12610d.commit();
            }
        }
    }

    public final void d() {
        this.V0.setVisibility(8);
        this.Q0.setVisibility(8);
        this.P0.setVisibility(8);
        this.A0.setVisibility(4);
        this.B0.setVisibility(4);
        this.C0.setVisibility(4);
    }

    public final void d0() {
        if (Config.n.equals("EXO")) {
            if (this.d2 || this.c2) {
                return;
            }
            if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                float f2 = this.q0.C;
                this.h1 = f2;
                this.n0.setProgress((int) (f2 * 100.0f));
                this.L.setVisibility(0);
                if (this.h1 < 1.0f) {
                    c();
                    float f3 = this.h1 + 0.1f;
                    this.h1 = f3;
                    this.q0.P(f3);
                    this.n0.setProgress((int) (this.h1 * 100.0f));
                    this.f12610d.putString("last_volume", String.valueOf((int) (this.h1 * 100.0f)));
                    this.f12610d.commit();
                }
                StringBuilder sbU = c.a.a.a.a.u("PlayStreamEPGActivity - ");
                sbU.append(this.h1);
                Log.d("XCIPTV_TAG", sbU.toString());
                return;
            }
            return;
        }
        if (!Config.n.equals("VLC") || Methods.Z() || this.d2 || this.c2) {
            return;
        }
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            float volume = this.I1.getVolume();
            this.h1 = volume;
            this.n0.setProgress((int) volume);
            this.L.setVisibility(0);
            if (this.h1 < 100.0f) {
                c();
                float f4 = this.h1 + 10.0f;
                this.h1 = f4;
                this.I1.setVolume((int) f4);
                this.n0.setProgress((int) this.h1);
                this.f12610d.putString("last_volume_vlc", String.valueOf((int) this.h1));
                this.f12610d.commit();
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        int action = keyEvent.getAction();
        if (keyEvent.getKeyCode() == 23 && action == 0 && keyEvent.isLongPress()) {
            return false;
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    public final void e() {
        this.V0.setVisibility(0);
        this.Q0.setVisibility(0);
        this.P0.setVisibility(0);
        this.A0.setVisibility(0);
        this.B0.setVisibility(0);
        this.C0.setVisibility(0);
    }

    public final void e0() {
        if (Config.n.equals("EXO")) {
            if (this.d2 || this.c2) {
                return;
            }
            float f2 = this.q0.C;
            this.h1 = f2;
            this.o0.setProgress((int) (f2 * 100.0f));
            this.M.setVisibility(0);
            if (this.h1 < 1.0f) {
                c();
                float f3 = this.h1 + 0.1f;
                this.h1 = f3;
                this.q0.P(f3);
                this.o0.setProgress((int) (this.h1 * 100.0f));
                this.f12610d.putString("last_volume", String.valueOf((int) (this.h1 * 100.0f)));
                this.f12610d.commit();
                return;
            }
            return;
        }
        if (!Config.n.equals("VLC") || Methods.Z() || this.d2 || this.c2) {
            return;
        }
        float volume = this.I1.getVolume();
        this.h1 = volume;
        this.o0.setProgress((int) volume);
        this.M.setVisibility(0);
        if (this.h1 < 100.0f) {
            c();
            float f4 = this.h1 + 10.0f;
            this.h1 = f4;
            this.I1.setVolume((int) f4);
            this.o0.setProgress((int) this.h1);
            this.f12610d.putString("last_volume_vlc", String.valueOf((int) this.h1));
            this.f12610d.commit();
        }
    }

    public final void f() {
        this.W0 = new Handler();
        w wVar = new w();
        this.a1 = wVar;
        this.W0.postDelayed(wVar, 0L);
    }

    public final void g() {
        this.d2 = true;
        this.L.setVisibility(8);
        this.M.setVisibility(8);
        this.E1.setVisibility(0);
        this.O0.setVisibility(0);
        this.A0.getViewTreeObserver().addOnGlobalLayoutListener(new b3(this));
        N();
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            this.F0.requestFocus();
            this.N.setVisibility(0);
            this.D.setVisibility(8);
        } else if (Config.f12963j.equals("VOD")) {
            this.D.setVisibility(0);
            this.A0.requestFocus();
        } else if (Config.f12963j.equals("SERIES")) {
            this.D.setVisibility(8);
            this.A0.requestFocus();
        }
    }

    public final void h() {
        IVLCVout vLCVout = this.I1.getVLCVout();
        int i2 = this.m0;
        vLCVout.setWindowSize(((int) (((double) i2) * 0.45d)) + ((int) (this.E * 1.0f)), (int) (((double) i2) * 0.45d * 0.56d));
        this.I1.setAspectRatio(this.f12609c.getString("video_resize_vlc", null));
        this.I1.setScale(0.0f);
    }

    public final void i() {
        this.I1.getVLCVout().setWindowSize(this.m0, this.l0);
        this.I1.setAspectRatio(this.f12609c.getString("video_resize_vlc", null));
        this.I1.setScale(0.0f);
    }

    public final void j(String str) throws Throwable {
        this.f12616j = c.a.a.a.a.p(this.j0);
        this.f12613g = str.replaceAll(" ", HttpUrl.FRAGMENT_ENCODE_SET);
        T();
        ArrayList arrayList = new ArrayList();
        arrayList.add("--live-caching==1500");
        arrayList.add("--file-caching=1500");
        arrayList.add("--input-fast-seek");
        arrayList.add("--http-reconnect");
        arrayList.add("--repeat");
        arrayList.add("--avcodec-hw=any");
        this.H1 = new LibVLC(this.f12608b, arrayList);
        SurfaceHolder holder = this.F1.getHolder();
        this.G1 = holder;
        holder.setKeepScreenOn(true);
        this.G1.addCallback(new d0());
        this.I1 = new MediaPlayer(this.H1);
        LibVLC libVLC = this.H1;
        String str2 = Config.f12962i;
        libVLC.setUserAgent(str2, str2);
        Media media = new Media(this.H1, Uri.parse(this.f12613g));
        this.K1 = media;
        media.addOption(":network-caching=1500");
        this.K1.addOption(":no-sout-all");
        this.K1.addOption(":sout-keep");
        if (this.N1) {
            String strReplaceAll = this.f12611e.replaceAll("[^a-zA-Z0-9]", HttpUrl.FRAGMENT_ENCODE_SET).replaceAll(" ", HttpUrl.FRAGMENT_ENCODE_SET);
            StringBuilder sb = new StringBuilder();
            c.a.a.a.a.D(this.f12609c, "rec_path", null, sb, "/");
            sb.append(strReplaceAll);
            sb.append(Methods.L());
            sb.append(".mp4");
            String string = sb.toString();
            c.a.a.a.a.J("PlayStreamEPGActivity - Rec_path -----", string, "XCIPTV_TAG");
            this.T.l(string, this.f12611e, this.f12613g, "Recorded", "0", Methods.P());
            this.K1.addOption(":sout=#duplicate{dst=display,dst=standard{access=file,mux=mp4,dst=" + string + "}}");
        }
        this.I1.setMedia(this.K1);
        int i2 = this.o1;
        if (i2 == 0) {
            this.I1.setAspectRatio(null);
            this.I1.setScale(0.0f);
        } else if (i2 == 1) {
            this.I1.setAspectRatio("16:9");
            this.I1.setScale(0.0f);
        } else if (i2 == 2) {
            this.I1.setAspectRatio("4:3");
            this.I1.setScale(0.0f);
        } else if (i2 == 3) {
            this.I1.setAspectRatio(null);
            this.I1.setScale(1.0f);
        } else if (i2 == 4) {
            this.I1.setAspectRatio(this.m0 + ":" + this.l0);
        }
        IVLCVout vLCVout = this.I1.getVLCVout();
        this.J1 = vLCVout;
        vLCVout.setVideoView(this.F1);
        this.J1.attachViews();
        if (this.A1.equals("epg")) {
            h();
        } else {
            i();
        }
        this.I1.setEventListener((MediaPlayer.EventListener) new e0());
        this.I1.setVolume((int) (this.f12609c.contains("last_volume_vlc") ? Float.parseFloat(this.f12609c.getString("last_volume_vlc", null)) : 90.5f));
        this.n0.setProgress(90);
        this.I1.play();
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            return;
        }
        if (Config.f12963j.equals("VOD")) {
            this.S0.setText(this.g1);
            if (this.M1.equals("no")) {
                int iO0 = this.R.o0(Config.z + "-" + this.k);
                this.n1 = iO0;
                if (iO0 > 0) {
                    this.R.p0(Config.z + "-" + this.k);
                    W();
                }
                f();
                return;
            }
            return;
        }
        if (Config.f12963j.equals("SERIES")) {
            this.S0.setText(this.g1);
            int iO1 = this.R.o0(Config.z + "-" + this.k);
            this.n1 = iO1;
            if (iO1 > 0) {
                this.R.p0(Config.z + "-" + this.k);
                W();
            }
            f();
        }
    }

    @Override // android.app.Activity
    @SuppressLint({"SourceLockedOrientationActivity", "WrongViewCast"})
    public void onCreate(Bundle bundle) throws Throwable {
        super.onCreate(bundle);
        Configuration configuration = getResources().getConfiguration();
        configuration.fontScale = 1.0f;
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        displayMetrics.scaledDensity = configuration.fontScale * displayMetrics.density;
        getBaseContext().getResources().updateConfiguration(configuration, displayMetrics);
        getWindow().addFlags(128);
        setContentView(R.layout.activity_play_stream_epg);
        setRequestedOrientation(0);
        setRequestedOrientation(14);
        SharedPreferences sharedPreferences = this.f12608b.getSharedPreferences(Config.f12959f, 0);
        this.f12609c = sharedPreferences;
        if (sharedPreferences.contains("cutout")) {
            if (this.f12609c.getString("cutout", null).equals("on") && Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attributes = getWindow().getAttributes();
                attributes.layoutInDisplayCutoutMode = 1;
                getWindow().addFlags(67108864);
                getWindow().setAttributes(attributes);
            }
        } else if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attributes2 = getWindow().getAttributes();
            attributes2.layoutInDisplayCutoutMode = 1;
            getWindow().addFlags(67108864);
            getWindow().setAttributes(attributes2);
        }
        IntentFilter intentFilter = new IntentFilter("PlayStreamEPGActivity_finish_alert");
        m0 m0Var = new m0();
        this.f2 = m0Var;
        registerReceiver(m0Var, intentFilter);
        SharedPreferences sharedPreferences2 = this.f12608b.getSharedPreferences(Config.f12959f, 0);
        this.f12609c = sharedPreferences2;
        this.f12610d = sharedPreferences2.edit();
        this.Q = new c.f.a.g5.b(this);
        this.R = new c.f.a.g5.h(this);
        this.S = new c.f.a.g5.c(this);
        this.T = new c.f.a.g5.g(this.f12608b);
        if (this.f12609c.contains("timeShiftHR")) {
            this.w1 = Integer.parseInt(this.f12609c.getString("timeShiftHR", null));
            this.x1 = Integer.parseInt(this.f12609c.getString("timeShiftMin", null));
        }
        DisplayMetrics displayMetrics2 = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics2);
        this.k0 = displayMetrics2.widthPixels;
        this.E = getResources().getDisplayMetrics().density;
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics2);
        this.l0 = displayMetrics2.heightPixels;
        this.m0 = displayMetrics2.widthPixels;
        this.U = 0;
        this.p = DiskLruCache.VERSION_1;
        this.V = new GestureDetector(this, new o0());
        this.j0 = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss");
        this.t1 = (TextView) findViewById(R.id.txt_epg_channel_name);
        this.u1 = (TextView) findViewById(R.id.txt_epg_programe_title);
        this.v1 = (TextView) findViewById(R.id.txt_epg_programe_time);
        TextView textView = (TextView) findViewById(R.id.txt_which_ch_epg);
        this.U0 = textView;
        textView.setVisibility(8);
        TextView textView2 = (TextView) findViewById(R.id.txt_cat_name_player);
        this.I = textView2;
        textView2.setText(Config.k.toUpperCase());
        TextView textView3 = (TextView) findViewById(R.id.txt_fastforward);
        this.J = textView3;
        textView3.setVisibility(8);
        ImageView imageView = (ImageView) findViewById(R.id.img_recording_logo);
        this.G = imageView;
        imageView.setVisibility(8);
        ProgressBar progressBar = (ProgressBar) findViewById(R.id.progress_bar);
        this.F = progressBar;
        progressBar.setVisibility(4);
        SeekBar seekBar = (SeekBar) findViewById(R.id.seekBar_audio_volume);
        this.n0 = seekBar;
        seekBar.setMax(100);
        SeekBar seekBar2 = (SeekBar) findViewById(R.id.seekBar_video_volume);
        this.o0 = seekBar2;
        seekBar2.setMax(100);
        this.O = (FrameLayout) findViewById(R.id.layout_player_top_layer);
        this.B = (FrameLayout) findViewById(R.id.layout_tv_channel_info);
        FrameLayout frameLayout = (FrameLayout) findViewById(R.id.layout_epg_holder);
        this.C = frameLayout;
        frameLayout.setVisibility(8);
        this.z = (FrameLayout) findViewById(R.id.layout_side_list_player);
        FrameLayout frameLayout2 = (FrameLayout) findViewById(R.id.layout_playerview_holder);
        this.A = frameLayout2;
        frameLayout2.setOnTouchListener(this.o2);
        this.K = (FrameLayout) findViewById(R.id.layout_ann_player);
        FrameLayout frameLayout3 = (FrameLayout) findViewById(R.id.layout_seekbar_holder);
        this.L = frameLayout3;
        frameLayout3.setVisibility(8);
        FrameLayout frameLayout4 = (FrameLayout) findViewById(R.id.layout_seekbar_holder_video);
        this.M = frameLayout4;
        frameLayout4.setVisibility(8);
        FrameLayout frameLayout5 = (FrameLayout) findViewById(R.id.layout_ch_up_down);
        this.N = frameLayout5;
        frameLayout5.setVisibility(8);
        TextView textView4 = (TextView) findViewById(R.id.txt_announce_player);
        this.H = textView4;
        textView4.setSelected(true);
        this.v = (ListView) findViewById(R.id.listview_ch);
        this.w = (ListView) findViewById(R.id.listview_epg);
        this.P = (Button) findViewById(R.id.btn_cat_up_down);
        this.A0 = (ImageButton) findViewById(R.id.btn_p_play);
        this.B0 = (ImageButton) findViewById(R.id.btn_p_forward);
        this.C0 = (ImageButton) findViewById(R.id.btn_p_rewind);
        this.F0 = (ImageButton) findViewById(R.id.btn_p_zoom);
        this.G0 = (ImageButton) findViewById(R.id.btn_p_sub);
        this.H0 = (ImageButton) findViewById(R.id.btn_p_cust_sub);
        FrameLayout frameLayout6 = (FrameLayout) findViewById(R.id.btn_p_cust_sub_holder);
        this.D = frameLayout6;
        frameLayout6.setVisibility(8);
        this.I0 = (ImageButton) findViewById(R.id.btn_p_audio);
        this.J0 = (ImageButton) findViewById(R.id.btn_p_video);
        ImageButton imageButton = (ImageButton) findViewById(R.id.btn_p_rec);
        this.K0 = imageButton;
        imageButton.setVisibility(8);
        ImageButton imageButton2 = (ImageButton) findViewById(R.id.btn_p_cast);
        this.N0 = imageButton2;
        imageButton2.setVisibility(8);
        this.L0 = (ImageButton) findViewById(R.id.btn_ch_up);
        this.M0 = (ImageButton) findViewById(R.id.btn_ch_down);
        this.D0 = (ImageButton) findViewById(R.id.btn_left_cat);
        this.E0 = (ImageButton) findViewById(R.id.btn_right_cat);
        this.P.setFocusable(false);
        this.D0.setFocusable(false);
        this.E0.setFocusable(false);
        this.Y1 = (Button) findViewById(R.id.btn_play_episode_back);
        this.Z1 = (Button) findViewById(R.id.btn_play_next_episode);
        FrameLayout frameLayout7 = (FrameLayout) findViewById(R.id.layout_play_next_episode);
        this.a2 = frameLayout7;
        frameLayout7.setVisibility(8);
        this.k2 = (ImageView) findViewById(R.id.img_mf_channel_icon);
        this.D1 = ChannelListActivity.o0;
        if (Config.q0 && this.f12609c.contains("admob_banner_id") && !this.f12609c.getString("admob_interstitial_id", null).equals("no")) {
            c.e.b.c.a.k kVar = new c.e.b.c.a.k(this.f12608b);
            this.j2 = kVar;
            kVar.c(this.f12608b.getString(R.string.xc_interstitial_id));
            this.j2.a(new c.e.b.c.a.e.a().a());
            this.j2.b(new a3(this));
        }
        this.Y1.setOnClickListener(new k());
        this.Z1.setOnClickListener(new u());
        this.F1 = (SurfaceView) findViewById(R.id.surfaceView);
        this.L0.setOnClickListener(new y());
        this.M0.setOnClickListener(new f0());
        this.P.setOnFocusChangeListener(new h0());
        this.O0 = (FrameLayout) findViewById(R.id.layout_mediacontrol);
        this.P0 = (TextView) findViewById(R.id.txt_start_time);
        this.Q0 = (TextView) findViewById(R.id.txt_end_time);
        this.R0 = (TextView) findViewById(R.id.txt_program_name);
        this.S0 = (TextView) findViewById(R.id.txt_program_desc);
        this.T0 = (TextView) findViewById(R.id.txt_program_desc2);
        this.V0 = (SeekBar) findViewById(R.id.seekbar_video);
        this.A0.setBackgroundResource(R.drawable.btn_player_pause);
        this.O0.setVisibility(8);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.z.getLayoutParams();
        layoutParams.width = (int) (((double) this.m0) * 0.3d);
        layoutParams.height = this.l0;
        this.z.setLayoutParams(layoutParams);
        Bundle extras = getIntent().getExtras();
        this.f12611e = extras.getString("name");
        this.f12613g = extras.getString("streamurl");
        this.k = extras.getString("stream_id");
        if (Config.f12963j.equals("VOD")) {
            this.M1 = extras.getString("isTrailer");
        }
        if (Config.f12963j.equals("SERIES")) {
            SeriesActivity.c0 = Integer.parseInt(extras.getString("position"));
        }
        if (this.f12609c.contains("whichPanel")) {
            Config.O = this.f12609c.getString("whichPanel", null);
        }
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            this.U = Integer.parseInt(extras.getString("position"));
        }
        extras.getString("direct_source");
        if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
            this.g1 = extras.getString("program_desc");
            this.z.setVisibility(8);
            this.T0.setVisibility(8);
            e();
            this.m2 = extras.getString("movie_poster_from_list");
            c.b.a.b.d(this.f12608b).k(this.m2).g().f(R.drawable.xciptv_vod).y(this.k2);
        } else if (!this.f12609c.contains("livetv_mediacontrol") || this.f12609c.getString("livetv_mediacontrol", null).equals("off")) {
            d();
        } else {
            e();
        }
        this.R0.setText(this.f12611e);
        this.U = Integer.parseInt(extras.getString("position"));
        this.p0 = (c.e.b.b.l1.g) findViewById(R.id.player_view4);
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            if (this.f12609c.contains("whichplayer_tv")) {
                if (this.f12609c.getString("whichplayer_tv", null).equals("EXO")) {
                    Config.n = "EXO";
                } else {
                    Config.n = "VLC";
                }
            }
        } else if (Config.f12963j.equals("SERIES")) {
            if (this.f12609c.contains("whichplayer_series")) {
                if (this.f12609c.getString("whichplayer_series", null).equals("EXO")) {
                    Config.n = "EXO";
                } else {
                    Config.n = "VLC";
                }
            }
        } else if (Config.f12963j.equals("VOD") && this.f12609c.contains("whichplayer_vod")) {
            if (this.f12609c.getString("whichplayer_vod", null).equals("EXO")) {
                Config.n = "EXO";
            } else {
                Config.n = "VLC";
            }
        }
        if (Config.n.equals("EXO")) {
            this.p0.setUseController(false);
            if (this.f12609c.contains("video_resize_exo")) {
                this.o1 = Integer.parseInt(this.f12609c.getString("video_resize_exo", null));
            } else {
                this.o1 = 3;
            }
        } else if (Config.n.equals("VLC")) {
            if (this.f12609c.contains("video_resize_vlc")) {
                this.o1 = Integer.parseInt(this.f12609c.getString("video_resize_vlc", null));
            } else {
                this.o1 = 4;
            }
            this.K0.setVisibility(0);
            this.p0.setVisibility(8);
            j(this.f12613g);
        }
        getIntent();
        R();
        this.K.setAlpha(0.0f);
        this.X = new Handler();
        i0 i0Var = new i0();
        this.d0 = i0Var;
        this.X.postDelayed(i0Var, Integer.parseInt(this.p) * Utils.DEFAULT_CONNECT_TIMEOUT);
        this.G0.setOnClickListener(new j0());
        this.H0.setOnClickListener(new k0());
        this.J0.setOnClickListener(new l0());
        this.I0.setOnClickListener(new a());
        this.F0.setOnClickListener(new b());
        this.B0.setOnClickListener(new c());
        this.C0.setOnClickListener(new d());
        this.B0.setOnLongClickListener(new e());
        this.C0.setOnLongClickListener(new f());
        this.A0.setOnClickListener(new g());
        this.D0.setOnClickListener(new h());
        this.E0.setOnClickListener(new i());
        ImageButton imageButton3 = (ImageButton) findViewById(R.id.btn_back);
        this.E1 = imageButton3;
        imageButton3.setOnClickListener(new j());
        this.K0.setOnClickListener(new l());
        this.V0.setOnSeekBarChangeListener(new m());
        this.n0.setFocusable(true);
        this.n0.setOnSeekBarChangeListener(new n());
        this.o0.setOnSeekBarChangeListener(new o());
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            this.t = Config.u;
            if (this.f12609c.contains("sleep_mode")) {
                Config.I = this.f12609c.getString("sleep_mode", null);
            }
            if (Config.I.equals("on")) {
                this.W = new Handler();
                p pVar = new p();
                this.c0 = pVar;
                this.W.postDelayed(pVar, RealWebSocket.CANCEL_AFTER_CLOSE_MILLIS);
            }
            JSONArray jSONArray = Config.v;
            this.u = jSONArray;
            this.x = new String[jSONArray.length()];
            this.y = new String[this.u.length()];
            for (int i2 = 0; i2 < this.u.length(); i2++) {
                try {
                    JSONObject jSONObject = this.u.getJSONObject(i2);
                    this.y[i2] = jSONObject.getString("category_name");
                    this.x[i2] = jSONObject.getString("category_id");
                } catch (JSONException unused) {
                }
            }
            int iIndexOf = Arrays.asList(this.y).indexOf(Config.k);
            this.i1 = iIndexOf;
            this.i2 = this.y[iIndexOf];
        } else if (Config.f12963j.equals("RADIO") || Config.f12963j.equals("CATCHUP") || Config.f12963j.equals("SERIES")) {
            this.t = Config.s;
        } else if (Config.f12963j.equals("VOD")) {
            this.K0.setVisibility(8);
        }
        if (Config.n.equals("EXO")) {
            this.G0.setVisibility(0);
            this.D.setVisibility(0);
            this.J0.setVisibility(0);
            this.I0.setVisibility(0);
        } else if (Config.n.equals("VLC")) {
            this.G0.setVisibility(0);
            this.J0.setVisibility(0);
            this.I0.setVisibility(0);
        }
        if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
            new q0(null).execute(new Void[0]);
            new s0(null).execute(new Void[0]);
            if (Config.F.equals("yes")) {
                this.f12615i = DiskLruCache.VERSION_1;
                if (Config.i0) {
                    Config.i0 = false;
                    this.f12615i = "0";
                    X();
                }
            } else {
                this.f12615i = "0";
                X();
            }
        } else {
            this.R0.setText(this.f12611e);
            this.f12615i = "0";
            X();
        }
        StringBuilder sbU = c.a.a.a.a.u("PlayStreamEPGActivity - whatsupcheck_enabled----------- ");
        sbU.append(this.f12609c.getString("whatsupcheck_enabled", null));
        Log.d("XCIPTV_TAG", sbU.toString());
        if (this.f12609c.getString("whatsupcheck_enabled", null).equals("yes")) {
            new t0(null).execute(new Void[0]);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() throws Throwable {
        super.onDestroy();
        Config.W = false;
        Config.s0 = true;
        Config.t0 = "no";
        Log.v("XCIPTV_TAG", "onDestroy()...");
        T();
        U();
        MediaPlayer mediaPlayer = this.I1;
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        setRequestedOrientation(4);
        unregisterReceiver(this.f2);
        if (Config.f12963j.equals("TV")) {
            CategoriesActivity.i0 = true;
            SharedPreferences.Editor editorEdit = this.f12609c.edit();
            editorEdit.putString("last_profile", Config.y);
            editorEdit.putString("last_channel_name", this.f12611e);
            editorEdit.apply();
            editorEdit.commit();
        }
        if (this.p2.isOrderedBroadcast()) {
            b.p.a.a.a(this).d(this.p2);
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyLongPress(int i2, KeyEvent keyEvent) {
        return true;
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int i2, KeyEvent keyEvent) throws Throwable {
        Log.i("XCIPTV_TAG", "Keycode: " + i2);
        if (i2 == 4) {
            this.N.setVisibility(8);
            if (Config.F.equals("yes")) {
                if (this.O0.isShown()) {
                    this.O0.setVisibility(8);
                } else if (!Config.f12963j.equals("TV") && !Config.f12963j.equals("FAV")) {
                    a();
                    U();
                    T();
                    finish();
                } else if (this.f12615i.equals("0")) {
                    this.O0.setVisibility(8);
                    X();
                } else {
                    U();
                    T();
                    finish();
                }
            } else if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                if (this.f12615i.equals("0")) {
                    U();
                    T();
                    finish();
                } else {
                    X();
                }
            } else if (this.O0.isShown()) {
                this.O0.setVisibility(8);
            } else {
                a();
                U();
                T();
                finish();
            }
            return true;
        }
        if (i2 == 85) {
            Log.d("XCIPTV_TAG", "Play Command Receive from remote!");
            if (this.m1.equals("yes")) {
                V();
            } else if (Config.n.equals("EXO")) {
                if (this.z0.equals("paused")) {
                    Y();
                    this.z0 = "playing";
                    this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                    N();
                } else {
                    g();
                    Q();
                    this.z0 = "paused";
                    this.A0.setBackgroundResource(R.drawable.btn_player_play);
                }
            } else if (Config.n.equals("VLC")) {
                if (this.I1.isPlaying()) {
                    g();
                    this.I1.pause();
                    this.A0.setBackgroundResource(R.drawable.btn_player_play);
                    this.A0.requestFocus();
                } else {
                    N();
                    this.I1.play();
                    this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                }
            }
            return true;
        }
        if (i2 == 86) {
            Log.d("XCIPTV_TAG", "Play Command Receive from remote!");
            if (this.m1.equals("yes")) {
                V();
            } else if (Config.n.equals("EXO")) {
                if (this.z0.equals("paused")) {
                    Y();
                    this.z0 = "playing";
                    this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                    N();
                } else {
                    g();
                    Q();
                    this.z0 = "paused";
                    this.A0.setBackgroundResource(R.drawable.btn_player_play);
                    this.A0.requestFocus();
                }
            } else if (Config.n.equals("VLC")) {
                if (this.I1.isPlaying()) {
                    this.I1.pause();
                    this.A0.setBackgroundResource(R.drawable.btn_player_play);
                    this.A0.requestFocus();
                } else {
                    this.I1.play();
                    this.A0.setBackgroundResource(R.drawable.btn_player_pause);
                    N();
                }
            }
            return true;
        }
        if (i2 == 89) {
            K(30000);
            return true;
        }
        if (i2 == 90) {
            J(30000);
            return true;
        }
        switch (i2) {
            case 19:
                if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                    a0();
                } else if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                    e0();
                }
                return true;
            case 20:
                if (Config.f12963j.equals("TV") || Config.f12963j.equals("FAV")) {
                    Z();
                } else if (Config.f12963j.equals("VOD") || Config.f12963j.equals("SERIES")) {
                    b0();
                }
                return true;
            case 21:
                if (this.f12615i.equals(DiskLruCache.VERSION_1)) {
                    S();
                } else if (!this.O0.isShown()) {
                    c0();
                }
                return true;
            case 22:
                if (this.f12615i.equals(DiskLruCache.VERSION_1)) {
                    P();
                } else if (!this.O0.isShown()) {
                    d0();
                }
                return true;
            case 23:
                if (!Config.F.equals("yes")) {
                    X();
                } else if (!this.f12615i.equals(DiskLruCache.VERSION_1)) {
                    g();
                }
                return true;
            default:
                return super.onKeyUp(i2, keyEvent);
        }
    }

    @Override // android.app.Activity
    public void onNewIntent(Intent intent) throws Throwable {
        T();
        setIntent(intent);
    }

    @Override // android.app.Activity
    public void onPause() {
        Config.W = false;
        Log.v("XCIPTV_TAG", "onPause()...");
        super.onPause();
    }

    @Override // android.app.Activity
    public void onPictureInPictureModeChanged(boolean z2, Configuration configuration) {
        super.onPictureInPictureModeChanged(z2, configuration);
        if (!z2) {
            ViewGroup.LayoutParams layoutParams = this.O.getLayoutParams();
            layoutParams.width = this.m0;
            layoutParams.height = this.l0;
            this.O.setLayoutParams(layoutParams);
            if (Config.n.equals("VLC")) {
                this.I1.getVLCVout().setWindowSize(this.m0, this.l0);
                if (this.I1.isPlaying()) {
                    this.I1.stop();
                    return;
                } else {
                    this.I1.play();
                    return;
                }
            }
            return;
        }
        ViewGroup.LayoutParams layoutParams2 = this.O.getLayoutParams();
        float f2 = configuration.screenWidthDp;
        float f3 = this.E;
        layoutParams2.width = (int) (f2 * f3);
        layoutParams2.height = (int) (configuration.screenHeightDp * f3);
        this.O.setLayoutParams(layoutParams2);
        if (Config.n.equals("VLC")) {
            IVLCVout vLCVout = this.I1.getVLCVout();
            float f4 = configuration.screenWidthDp;
            float f5 = this.E;
            vLCVout.setWindowSize((int) (f4 * f5), (int) (configuration.screenHeightDp * f5));
        }
    }

    @Override // android.app.Activity
    public void onResume() throws Throwable {
        super.onResume();
        Config.W = true;
        if (Config.n.equals("EXO")) {
            b(this.f12613g);
        } else {
            Config.n.equals("VLC");
        }
        this.A0.setBackgroundResource(R.drawable.btn_player_pause);
        if (!this.p2.isOrderedBroadcast()) {
            c.a.a.a.a.G("PlayStreamEPGActivityProgramAndMessageReceiver", b.p.a.a.a(this), this.p2);
        }
        Config.s0 = true;
        Config.t0 = "yes";
    }

    @Override // android.app.Activity
    public void onStart() {
        super.onStart();
        Config.W = true;
        Log.v("XCIPTV_TAG", "onStart()...");
    }

    @Override // android.app.Activity
    public void onStop() throws Throwable {
        super.onStop();
        Config.W = false;
        Log.v("XCIPTV_TAG", "onStop()...");
        this.A0.setBackgroundResource(R.drawable.btn_player_play);
        Log.v("XCIPTV_TAG", "onDestroy()...");
        T();
        U();
        finish();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z2) {
        super.onWindowFocusChanged(z2);
        if (z2) {
            getWindow().getDecorView().setSystemUiVisibility(5894);
        }
    }
}
