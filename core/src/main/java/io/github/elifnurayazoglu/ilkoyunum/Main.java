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

            batch.draw(arkaplan, 0, 0);
            batch.draw(arkaplan, arkaplan.getWidth(), 0); // Menü arka planı sağa doğru dolduruldu
            batch.draw(arkaplan, 2 * arkaplan.getWidth(), 0);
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
                if(arkaplanX <= -arkaplan.getWidth()) arkaplanX = arkaplanX + arkaplan.getWidth();
                Rectangle karekterKutu = new Rectangle(x + 10, y + 10, oyuncu.getWidth() - 20, oyuncu.getHeight() - 20);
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
                    if (karekterKutu.overlaps(new Rectangle(engelX[i], 70, engelG[i], engelH[i]))){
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
            batch.draw(arkaplan, arkaplanX, 0);
            batch.draw(arkaplan, arkaplanX + arkaplan.getWidth(), 0);
            batch.draw(arkaplan, arkaplanX + 2 * arkaplan.getWidth(), 0);
            batch.draw(oyuncu, x, y);
            for (int i = 0; i < engelX.length; i++) {
                batch.draw(engel, engelX[i], 70, engelG[i], engelH[i]);
            }
            for (int i = 0; i < paraX.length; i++) {
                if (paraVar[i]) batch.draw(paraResmi, paraX[i], paraY[i]);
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
        int tip = MathUtils.random(2); // 0, 1 veya 2
        if (tip == 0) { engelG[i] = 50;  engelH[i] = 50; } // normal
        if (tip == 1) { engelG[i] = 40;  engelH[i] = 90; } // uzun
        if (tip == 2) { engelG[i] = 100; engelH[i] = 35; } // geniş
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
    }
}
