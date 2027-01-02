package io.github.elifnurayazoglu.ilkoyunum;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image, arkaplan, oyuncu, engel, paraResmi, startButonu, homeButonu;
    private float sure = 0;
    private float x = 80;
    private float y = 70, hizY = 0;
    private float arkaplanX = 0;
    private boolean bitti = false;
    private BitmapFont font;
    private final float MIN_BOSLUK = 350;
    private final float MAX_BOSLUK = 600;
    private final float PARA_OLASILIGI = 0.7f;
    private float[] engelX = new float[4];
    private float[] engelG = new float[4];
    private float[] engelH = new float[4];
    private float[] paraX = new float[12];
    private float[] paraY = new float[12];
    private boolean[] paraVar = new boolean[12];
    private int ziplamaSayisi = 0;
    private int para = 0;
    private boolean basladi = false;
    private Preferences kayit;
    private int best;
    private float hiz = 180;
    private Texture pauseButonu, devamButonu, menuButonu;
    private boolean durdu = false;
    private ExtendViewport ekran;
    private Vector2 dokunma = new Vector2();
    private float bittiSuresi = 0;
    private Sound ziplaSesi, paraSesi, yanmaSesi;
    private Music muzik;
    private Texture[] mevsim;
    private float mevsimSuresi = 0;
    private final float SURE = 25, GECIS = 2;   // süreyi buradan değiştir
    private Texture tane;
    private float[] karX = new float[350], karY = new float[350], karHiz = new float[350];
    private float[] karYer = new float[350], karBekle = new float[350];
    private TextureRegion damla;
    private float[] yagX = new float[250], yagY = new float[250], yagYer = new float[250], sicrama = new float[250];
    private Texture kos, zipla;
    private float kosuSuresi = 0;
    private final float OYUNCU_G = 100, OYUNCU_Y = 160;
    private Texture[] engeller;
    private int[] engelTip = new int[4];

    @Override
    public void create() {
        batch = new SpriteBatch();
        image = new Texture("logo.png");
        arkaplan = new Texture("arkaplan.png");
        oyuncu = new Texture("oyuncu.png");
        engel = new Texture("engel.png");
        paraResmi = new Texture("para.png");
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        startButonu = new Texture("start.png");
        kayit = Gdx.app.getPreferences("IlkOyunum");
        best = kayit.getInteger("Best", 0);
        homeButonu = new Texture("home.png");
        pauseButonu = new Texture("pause.png");
        devamButonu = new Texture("continue.png");
        menuButonu = new Texture("mainmenu.png");
        ekran = new ExtendViewport(640, 480);
        ekran.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true); // Telefonda ilk açılışta ekranı oturtur
        engelleriHazirla();
        ziplaSesi = Gdx.audio.newSound(Gdx.files.internal("zipla_ha.wav"));
        paraSesi = Gdx.audio.newSound(Gdx.files.internal("pickupCoin.wav"));
        yanmaSesi = Gdx.audio.newSound(Gdx.files.internal("yanma.wav"));
        muzik = Gdx.audio.newMusic(Gdx.files.internal("muzik.wav"));
        muzik.setLooping(true);
        muzik.setVolume(0.4f);
        mevsim = new Texture[]{ new Texture("yaz.png"), new Texture("sonbahar.png"),
            new Texture("kis.png"), new Texture("ilkbahar.png") };
        Pixmap p = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        p.setBlending(Pixmap.Blending.None);
        for (int px = 0; px < 32; px++) {
            for (int py = 0; py < 32; py++) {
                float uzak = Vector2.dst(px, py, 15.5f, 15.5f) / 16f;
                p.setColor(1, 1, 1, Math.max(0, 1 - uzak * uzak)); // kenara doğru siliniyor
                p.drawPixel(px, py);
            }
        }
        tane = new Texture(p);
        tane.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();

        Pixmap q = new Pixmap(2, 32, Pixmap.Format.RGBA8888);
        q.setBlending(Pixmap.Blending.None);
        for (int py = 0; py < 32; py++) {
            q.setColor(0.82f, 0.87f, 0.95f, py / 31f); // üstü silik, altı belirgin
            q.drawLine(0, py, 1, py);
        }
        damla = new TextureRegion(new Texture(q));
        q.dispose();
        for (int i = 0; i < yagX.length; i++) {
            yagX[i] = MathUtils.random(0f, 1400f);
            yagY[i] = MathUtils.random(0f, 700f);
            yagYer[i] = MathUtils.random(5f, 130f);
        }
        kos = new Texture("kos.png");
        zipla = new Texture("zipla.png");
        kos.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        zipla.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        engeller = new Texture[]{ new Texture("kaya.png"), new Texture("kutuk.png"), new Texture("sandik.png") };
        for (Texture e : engeller) e.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();
        sure = sure + dt;
        ScreenUtils.clear(1f, 1f, 1f, 1f);
        ekran.apply();
        batch.setProjectionMatrix(ekran.getCamera().combined);
        dokunma.set(Gdx.input.getX(), Gdx.input.getY());
        ekran.unproject(dokunma);
        float genislik = ekran.getWorldWidth();
        float orta  = genislik / 2;
        if (sure > 3 && !durdu && !bitti) {
            if (!muzik.isPlaying()) muzik.play();
        } else {
            muzik.pause();
        }
        batch.begin();

        if (sure < 3) {
            batch.draw(image, orta - image.getWidth() / 2f, 120); // Logo ortalandı
        } else if (!basladi) {

            batch.draw(mevsim[0], 0, 0, 640, 480);
            batch.draw(mevsim[0], 640, 0, 640, 480, 0, 0, 640, 480, true, false); // ayna kopya
            batch.draw(startButonu, orta - 100, 200);
            font.setColor(0, 0, 0, 1);
            font.draw(batch, "The best score: " + best + " TL ", orta - 90, 320);

            if (Gdx.input.justTouched()) {
                float tx = dokunma.x;
                float ty =dokunma.y;
                if (tx >= orta - 100&& tx <= orta + 100 && ty >= 200 && ty <= 270) basladi = true;
            }

        } else {

            if (!bitti && !durdu) {
                float k = hiz / 200;
                hiz = hiz + 6 * dt;
                if (hiz > 400) hiz = 400;


                // zıplama
                boolean dokundu = Gdx.input.justTouched() && dokunma.y < 400;
                boolean ziplaBasildi = Gdx.input.isKeyJustPressed(Input.Keys.UP) || (dokundu && dokunma.x >= orta);
                if (ziplaBasildi && ziplamaSayisi < 2) {
                    hizY = 500 * k;
                    ziplamaSayisi = ziplamaSayisi + 1;
                    ziplaSesi.play(0.8f);
                }
                if((Gdx.input.isKeyPressed(Input.Keys.DOWN) || (dokundu && dokunma.x < orta)) && y > 70) hizY = -700 * k;
                hizY = hizY - 900 * k * k * dt;
                y = y + hizY * dt;
                if (y <= 70) {
                    y = 70;
                    hizY = 0;
                    ziplamaSayisi = 0;
                }

                // engel
                arkaplanX = arkaplanX - hiz * dt;
                if (arkaplanX <= -1280) arkaplanX = arkaplanX + 1280;
                mevsimSuresi = mevsimSuresi + dt;
                kosuSuresi = kosuSuresi + dt * hiz / 180;
                Rectangle karekterKutu = new Rectangle(x + 35, y + 25, OYUNCU_G - 70, OYUNCU_Y - 60);
                for(int i =0; i<paraX.length; i++){
                    paraX[i] = paraX[i] - hiz * dt;
                }
                for (int i = 0; i < engelX.length; i++) {
                    engelX[i] = engelX[i] - hiz * dt;
                }

                for (int i = 0; i < engelX.length; i++) {
                    // ekrandan çıkan engeli en sona taşı
                    if (engelX[i] + engelG[i] < 0) {
                        float enSag = Math.max(Math.max(engelX[0], engelX[1]), Math.max(engelX[2], engelX[3]));
                        float bosluk = MathUtils.random(MIN_BOSLUK, MAX_BOSLUK);
                        engelKur(i, enSag + bosluk);
                        paraKur(i, bosluk);
                    }
                    if (karekterKutu.overlaps(new Rectangle(engelX[i] + 12, 70, engelG[i] - 24, engelH[i] - 12))){
                        bitti = true;
                        yanmaSesi.play();
                    }
                }
                Rectangle toplamaKutu = new Rectangle(x, y, oyuncu.getWidth(), oyuncu.getHeight());
                for (int i = 0; i < paraX.length; i++) {
                    if (paraVar[i] && toplamaKutu.overlaps(new Rectangle(paraX[i] - 20, paraY[i] - 20, 70, 70))) {
                        para = para + 1;
                        paraSesi.play(0.5f);
                        paraVar[i] = false;
                    }
                }

            } else if (bitti) {
                // yeniden başla
                bittiSuresi = bittiSuresi + dt ;
                if(bittiSuresi > 0.5f) {
                    if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
                        yenidenBasla();
                    } else if (Gdx.input.justTouched() && dokunma.x >= orta - 100 && dokunma.x <= orta + 100) {
                        if (dokunma.y >= 220 && dokunma.y <= 290) yenidenBasla();
                        if (dokunma.y >= 130 && dokunma.y <= 200) menuyeDon();
                    }
                }
            }

            if (para > best) {
                best = para;
                kayit.putInteger("Best", best);
                kayit.flush();
            }

            // butonlar
            if (Gdx.input.justTouched() && basladi) {
                float tx = dokunma.x;
                float ty = dokunma.y;
                if (durdu) {
                    if (tx >= orta - 100 && tx <= orta + 100) {
                        if (ty >= 250 && ty <= 320) durdu = false;
                        if (ty >= 150 && ty <= 220) menuyeDon();
                    }
                } else if (ty >= 430 && ty <= 470) {
                    if (tx >= 10 && tx <= 50) menuyeDon();
                    if (tx >= 60 && tx <= 100 && !bitti) durdu = true;
                }
            }

            // çizim
            mevsimCiz();
            float kucul = Math.max(0.4f, 1 - (y - 70) / 300); // zıplayınca gölge küçülür
            batch.setColor(0, 0, 0, 0.5f * kucul);
            batch.draw(tane, x + OYUNCU_G / 2 - 40 * kucul, 30 - 8 * kucul, 80 * kucul, 16 * kucul);
            batch.setColor(1, 1, 1, 1);
            if (y > 70) { // havada
                float ilerleme = (1 - hizY / (500 * hiz / 200)) / 2; // 0 = sıçrama, 1 = iniş
                int poz = MathUtils.clamp((int) (ilerleme * 6), 0, 5);
                batch.draw(zipla, x, y - 35, OYUNCU_G, OYUNCU_Y, poz * 250, 0, 250, 400, false, false);
            } else {      // koşuyor
                int kare = (int) (kosuSuresi * 14) % 12;
                batch.draw(kos, x, y - 35, OYUNCU_G, OYUNCU_Y, kare * 250, 0, 250, 400, false, false);
            }
            for (int i = 0; i < engelX.length; i++) {
                batch.draw(engeller[engelTip[i]], engelX[i], 35, engelG[i], engelH[i]);
            }
            for (int i = 0; i < paraX.length; i++) {
                if (paraVar[i]) batch.draw(paraResmi, paraX[i], paraY[i] - 35);
            }
            font.setColor(0, 0, 0, 1);
            font.draw(batch, "Para: " + para + " TL", genislik - 140, 460);
            batch.draw(homeButonu, 10, 430);
            batch.draw(pauseButonu, 60, 430);
            if (durdu) {
                font.draw(batch, "PAUSED", orta - 45, 370);
                batch.draw(devamButonu, orta - 100, 250);
                batch.draw(menuButonu, orta -100, 150);
            }

            if(bitti){
                font.draw(batch, "GAME OVER", orta - 70, 390);
                font.draw(batch, "Para: " + para + " TL", orta - 55, 350);
                font.draw(batch, "Best: " + best + " Tl", orta - 55, 320);
                batch.draw(startButonu, orta - 100, 220);
                batch.draw(menuButonu, orta -100, 130);
            }
        }

        batch.end();
    }

    @Override
    public void resize(int width, int height){
        ekran.update(width, height, true);
    }
    private void menuyeDon() {
        basladi = false;
        bitti = false;
        arkaplanX = 0;
        y = 70;
        hizY = 0;
        para = 0;
        hiz = 180;
        durdu = false;
        bittiSuresi=0;
        engelleriHazirla();
        ziplamaSayisi = 0;
        mevsimSuresi = 0;
    }

    private void engelleriHazirla() {
        float konum = 700;
        for (int i = 0; i < engelX.length; i++) {
            float bosluk = MathUtils.random(MIN_BOSLUK, MAX_BOSLUK);
            konum = konum + bosluk;
            engelKur(i, konum);
            paraKur(i, bosluk);
        }
    }

    private void engelKur(int i, float yeniX) {
        engelX[i] = yeniX;
        int tip = MathUtils.random(2);
        engelTip[i] = tip;
        if (tip == 0) { engelG[i] = 100; engelH[i] = 44; } // kaya
        if (tip == 1) { engelG[i] = 135; engelH[i] = 32; } // kütük
        if (tip == 2) { engelG[i] = 85;  engelH[i] = 49; } // sandık
    }

    private void paraKur(int i, float bosluk) {
        for (int j = 0; j < 3; j++) {
            int n = i * 3 + j;
            paraVar[n] = MathUtils.randomBoolean(PARA_OLASILIGI); // her para için ayrı zar

            if (j == 2) { // biri engelin üstünde
                paraX[n] = engelX[i] + engelG[i] / 2 - 20;
                paraY[n] = 70 + engelH[i] + MathUtils.random(50, 70);
            } else { // ikisi engelden önceki boşlukta
                float oran = (j == 0) ? 0.65f : 0.30f;
                paraX[n] = engelX[i] - bosluk * oran + MathUtils.random(-20, 20);
                paraY[n] = MathUtils.random(80, 180);
            }
        }
    }

    private void yenidenBasla(){
        menuyeDon();
        basladi = true;
    }

    private void mevsimCiz() {
        int simdi = (int) (mevsimSuresi / SURE) % 4;
        int sonraki = (simdi + 1) % 4;
        float alfa = Math.max(0, (mevsimSuresi % SURE - (SURE - GECIS)) / GECIS);

        for (int i = 0; i < 4; i++) batch.draw(mevsim[simdi], arkaplanX + i * 640, 0, 640, 480, 0, 0, 640, 480, i % 2 == 1, false);
        batch.setColor(1, 1, 1, alfa);
        for (int i = 0; i < 4; i++) batch.draw(mevsim[sonraki], arkaplanX + i * 640, 0, 640, 480, 0, 0, 640, 480, i % 2 == 1, false);
        batch.setColor(1, 1, 1, 1);
        karCiz((simdi == 2 ? 1 - alfa : 0) + (sonraki == 2 ? alfa : 0));

        yagmurCiz((simdi == 1 ? 1 - alfa : 0) + (sonraki == 1 ? alfa : 0));
    }

    private float derinlik(int i) {
        float d = (i % 100) / 100f;
        return d * d; // çoğu uzak, azı yakın
    }

    private void karKur(int i) {
        float d = derinlik(i);
        karX[i] = MathUtils.random(0f, 1400f);
        karY[i] = MathUtils.random(480f, 600f);
        karHiz[i] = 25 + d * 75 + MathUtils.random(10f);
        karYer[i] = 140 - d * 130 + MathUtils.random(-10f, 10f);
        karBekle[i] = 1;
    }

    private void karCiz(float miktar) {
        float dt = (bitti || durdu) ? 0 : Gdx.graphics.getDeltaTime();
        for (int i = 0; i < karX.length; i++) {
            float d = derinlik(i);
            if (karY[i] > karYer[i]) {
                karY[i] -= karHiz[i] * dt;
                karX[i] += (MathUtils.sin(karY[i] / 40 + i) * 15 - 15) * dt;
            } else { // konunca yavaşça eriyor
                karX[i] -= hiz * dt;
                karBekle[i] -= dt;
                if (karBekle[i] <= 0) karKur(i);
            }
            if (karX[i] < -10) karX[i] += 1400;
            float boy = 2.5f + d * 7;
            batch.setColor(1, 1, 1, miktar * (0.45f + d * 0.45f) * Math.max(0, karBekle[i]));
            batch.draw(tane, karX[i], karY[i], boy, boy);
        }
        batch.setColor(1, 1, 1, 1);
    }

    private void yagmurCiz(float miktar) {
        float dt = (bitti || durdu) ? 0 : Gdx.graphics.getDeltaTime();
        for (int i = 0; i < yagX.length; i++) {
            float d = (i % 100) / 100f; // derinlik
            d = d * d;

            if (sicrama[i] > 0) { // yere çarptı
                sicrama[i] -= dt;
                batch.setColor(0.85f, 0.9f, 1, miktar * 0.35f);
                batch.draw(tane, yagX[i] - 3, yagYer[i], 4 + d * 5, 2);
                if (sicrama[i] <= 0) {
                    yagX[i] = MathUtils.random(0f, 1400f);
                    yagY[i] = MathUtils.random(480f, 600f);
                }
            } else {
                float hizY2 = 450 + d * 300;
                yagY[i] -= hizY2 * dt;
                yagX[i] -= hizY2 * 0.2f * dt; // rüzgar
                if (yagX[i] < -10) yagX[i] += 1400;
                if (yagY[i] <= yagYer[i]) sicrama[i] = 0.08f;

                batch.setColor(1, 1, 1, miktar * (0.25f + d * 0.35f));
                batch.draw(damla, yagX[i], yagY[i], 0, 0, 1 + d, 10 + d * 18, 1, 1, -11);
            }
        }
        batch.setColor(1, 1, 1, 1);
    }
    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        image.dispose();
        arkaplan.dispose();
        oyuncu.dispose();
        engel.dispose();
        paraResmi.dispose();
        startButonu.dispose();
        homeButonu.dispose();
        pauseButonu.dispose();
        devamButonu.dispose();
        menuButonu.dispose();
        ziplaSesi.dispose();
        paraSesi.dispose();
        yanmaSesi.dispose();
        muzik.dispose();
        for (Texture m : mevsim) m.dispose();
        tane.dispose();
        damla.getTexture();
        kos.dispose();
        zipla.dispose();
        for (Texture e : engeller) e.dispose();
    }
}
