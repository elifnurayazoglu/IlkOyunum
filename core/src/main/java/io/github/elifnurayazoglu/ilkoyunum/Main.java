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

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image, arkaplan, oyuncu, engel, paraResmi, startButonu, homeButonu;
    private float sure = 0;
    private float x = 80;
    private float y = 70, hizY = 0;
    private float engelX = 640;
    private float arkaplanX = 0;
    private boolean bitti = false;
    private BitmapFont font;
    private float[] paraX = {810, 980, 1150};
    private float[] paraY = {90, 180, 90};
    private int para = 0;
    private boolean basladi = false;
    private Preferences kayit;
    private int best;
    private float hiz = 180;
    private Texture pauseButonu, devamButonu, menuButonu;
    private boolean durdu = false;
    private ExtendViewport ekran;
    private Vector2 dokunma = new Vector2();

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
                if((Gdx.input.isKeyPressed(Input.Keys.UP) || (dokundu && dokunma.x >= orta)) && y ==70) hizY = 500 * k;
                if((Gdx.input.isKeyPressed(Input.Keys.DOWN) || (dokundu && dokunma.x < orta)) && y > 70) hizY = -700 * k;
                hizY = hizY - 900 * k * k * dt;
                y = y + hizY * dt;
                if (y <= 70) {
                    y = 70;
                    hizY = 0;
                }

                // engel
                engelX = engelX - hiz * dt;
                if (engelX < -engel.getWidth()) engelX = engelX + 680;
                arkaplanX = arkaplanX - hiz * dt;
                if (arkaplanX <= -arkaplan.getWidth()) arkaplanX = arkaplanX + arkaplan.getWidth();

                // çarpışma
                Rectangle karakterKutu = new Rectangle(x, y, oyuncu.getWidth(), oyuncu.getHeight());
                Rectangle engelKutu = new Rectangle(engelX, 70, engel.getWidth(), engel.getHeight());
                if (karakterKutu.overlaps(engelKutu)) bitti = true;

                for (int i = 0; i < paraX.length; i++) {
                    paraX[i] = paraX[i] - hiz * dt;
                    Rectangle paraKutu = new Rectangle(paraX[i] - 10, paraY[i] - 10, 50, 50);
                    if (karakterKutu.overlaps(paraKutu)) {
                        para = para + 1;
                        paraX[i] = paraX[i] + 680;
                    }
                    if (paraX[i] < -40) paraX[i] = paraX[i] + 680;
                }
            } else if (bitti && (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.justTouched())) {
                // yeniden başla
                menuyeDon();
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
            batch.draw(engel, engelX, 70);
            batch.draw(engel, engelX + 680, 70);
            for (int i = 0; i < paraX.length; i++) {
                batch.draw(paraResmi, paraX[i], paraY[i]);
                batch.draw(paraResmi, paraX[i] + 680, paraY[i]);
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
        engelX = 640;
        arkaplanX = 0;
        y = 70;
        hizY = 0;
        para = 0;
        hiz = 180;
        paraX = new float[]{810, 980, 1150};
        durdu = false;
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
    }
}
