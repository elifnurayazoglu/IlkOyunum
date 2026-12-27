package io.github.elifnurayazoglu.ilkoyunum;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.Preferences;


import javax.naming.Reference;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image, arkaplan, oyuncu, engel, paraResmi, startButonu, homeButonu;
    private float  sure= 0;
    private float x = 80;
    private float y = 70, hizY = 0;
    private float engelX = 640;
    private float arkaplanX = 0;
    private boolean bitti = false;
    private BitmapFont font;
    private float[] paraX = {810, 980, 1150};
    private float[] paraY = {90, 180, 90};
    private int para = 0;
    private boolean basladi = false ;
    private Preferences kayit ;
    private int best;
    private float hiz = 180;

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
    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();
        sure = sure + dt;
        ScreenUtils.clear(1f, 1f, 1f, 1f);
        batch.begin();

        if (sure < 3) {
            batch.draw(image, 140, 120);
        } else if(!basladi){

            batch.draw(arkaplan, 0, 0);
            batch.draw(startButonu, 220, 200);
            font.setColor(0, 0, 0, 1);
            font.draw(batch, "The best score: " + best + " TL ",  230, 320);

            if(Gdx.input.justTouched()){
                float tx = Gdx.input.getX();
                float ty = Gdx.graphics.getHeight() - Gdx.input.getY();
                if(tx >= 220 && tx <= 420 && ty >= 200 && ty <= 270) basladi = true;
            }

        }else {

            if(Gdx.input.justTouched()){
            float tx = Gdx.input.getX();
            float ty = Gdx.input.getY();
            if(tx >= 10 && tx <= 50 && ty >= 430 && ty <= 470) menuyeDon();
            }

            if (!bitti){
               float k = hiz / 200;
               hiz = hiz + 6 * dt;
               if(hiz > 400) hiz = 400;
                // zıplama
                if (Gdx.input.isKeyPressed(Input.Keys.UP) && y == 70) hizY = 500 * k;
                if(Gdx.input.isKeyPressed(Input.Keys.DOWN)) hizY = -700 * k;
                hizY = hizY - 900 * k * k * dt;
                y = y + hizY * dt;
                if (y <= 70) {
                    y = 70;
                    hizY = 0;
                }

                // engel
                engelX = engelX - hiz * dt;
                if (engelX < -engel.getWidth()) engelX = 640;
                arkaplanX = arkaplanX - hiz * dt;
                if(arkaplanX <= -arkaplan.getWidth()) arkaplanX = arkaplanX + arkaplan.getWidth();

                // çarpışma
                Rectangle karakterKutu = new Rectangle(x, y, oyuncu.getWidth(), oyuncu.getHeight());
                Rectangle engelKutu = new Rectangle(engelX, 70, engel.getWidth(), engel.getHeight());
                if (karakterKutu.overlaps(engelKutu)) bitti = true;

                for(int i = 0; i < paraX.length; i++){
                    paraX[i] = paraX[i] - hiz * dt;
                    Rectangle paraKutu = new Rectangle(paraX[i] - 10, paraY[i] - 10, 50, 50);
                    if(karakterKutu.overlaps(paraKutu)){
                        para = para + 1;
                        paraX[i] = paraX[i] + 680;
                    }
                    if(paraX[i] < -40) paraX[i] = paraX[i] + 680;
                }
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.justTouched()) {
                // yeniden başla
                menuyeDon();
            }

            if(para > best){
                best = para ;
                kayit.putInteger("Best", best);
                kayit.flush();
            }

            // çizim
            batch.draw(arkaplan, arkaplanX, 0);
            batch.draw(arkaplan, arkaplanX + arkaplan.getWidth(), 0);
            batch.draw(oyuncu, x, y);
            batch.draw(engel, engelX, 70);
            for(int i = 0; i< paraX.length; i++){
                batch.draw(paraResmi, paraX[i], paraY[i]);
            }
            font.setColor(0, 0, 0, 1);
            font.draw(batch, "Para: " + para +" TL", 520, 460);
            batch.draw(homeButonu, 10, 430);
        }
        batch.end();

    }

    private void menuyeDon(){
        basladi = false;
        bitti = false;
        engelX = 640;
        arkaplanX = 0;
        y = 70;
        hizY = 0;
        para = 0;
        hiz = 180;
        paraX = new float[] {810, 980, 1150};
    }

    @Override
    public void dispose() {
        paraResmi.dispose();
        font.dispose();
        batch.dispose();
        image.dispose();
    }
}
