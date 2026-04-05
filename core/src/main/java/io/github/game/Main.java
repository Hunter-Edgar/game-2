package io.github.game;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static com.badlogic.gdx.math.MathUtils.random;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {

    Texture background;
    Texture stinky;

    Texture ellie;
    Sprite stinkySprite;
    Sound gunShot;
    SpriteBatch spriteBatch;
    FitViewport viewport;
    Array<Sprite> dropSprites;
    float dropTimer;
    Rectangle ellieRectangle;
    Rectangle stinkyRectangle;
    Texture bullet;
    Array<Sprite> bulletSprites;
    Rectangle bulletRectangle;
    BitmapFont font;
    int score = 0;

    @Override
    public void create() {
        background = new Texture("background.png");

        stinky = new Texture("stinky-token.jpg");
        stinkySprite = new Sprite(stinky);
        stinkySprite.setSize(1,1);

        ellie = new Texture("ellie-token.jpg");

        gunShot = Gdx.audio.newSound(Gdx.files.internal("gunShot.mp3"));

        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8,5);

        dropSprites = new Array<Sprite>();
        ellieRectangle = new Rectangle();
        stinkyRectangle = new Rectangle();

        bullet = new Texture("bullet.png");
        bulletSprites = new Array<Sprite>();
        bulletRectangle = new Rectangle();

        font = new BitmapFont();
        font.getData().setScale(0.02f);
        font.setUseIntegerPositions(false);
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;
        viewport.update(width, height, true);

        // Resize your application here. The parameters represent the new window size.
    }

    @Override
    public void render() {
        input();
        draw();
        logic();
    }
    private void input(){
        float speed = 3f;
        float delta = Gdx.graphics.getDeltaTime();

        if(Gdx.input.isKeyPressed(Input.Keys.D)){
            stinkySprite.translateX(speed * delta);
        }

        if(Gdx.input.isKeyPressed(Input.Keys.A)){
            stinkySprite.translateX(-speed * delta);
        }

        if(Gdx.input.isKeyPressed(Input.Keys.W)){
            stinkySprite.translateY(speed * delta);
        }

        if(Gdx.input.isKeyPressed(Input.Keys.S)){
            stinkySprite.translateY(-speed * delta);
        }

        if(Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            Sprite bulletSprite = new Sprite(bullet);
            bulletSprite.setSize(0.5f, 0.5f);
            // Center the bullet on Stinky
            bulletSprite.setPosition(
                stinkySprite.getX() + stinkySprite.getWidth() / 2 - bulletSprite.getWidth() / 2,
                stinkySprite.getY() + stinkySprite.getHeight()
            );
            bulletSprites.add(bulletSprite);
            gunShot.play(); // Play the sound you already loaded!
        }
    }

    private void draw(){
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        spriteBatch.begin();
        spriteBatch.draw(background, 0, 0, worldWidth, worldHeight);
        stinkySprite.draw(spriteBatch);

        for(Sprite drop:dropSprites){
            drop.draw(spriteBatch);
        }
        if(Gdx.input.isKeyPressed(Input.Keys.SPACE)){
            createBullet();
        }

        for(Sprite bullet : bulletSprites) {
            bullet.draw(spriteBatch);
        }
        font.draw(spriteBatch, "Score:" + score, 6, 4.5f);

        spriteBatch.end();
    }


    private void logic(){
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        float stinkyWidth = stinkySprite.getWidth();
        float stinkyHeight = stinkySprite.getHeight();

        stinkySprite.setX(MathUtils.clamp(stinkySprite.getX(), 0, worldWidth - stinkyWidth));
        stinkySprite.setY(MathUtils.clamp(stinkySprite.getY(), 0, worldHeight - stinkyHeight));

        float delta = Gdx.graphics.getDeltaTime();

        stinkyRectangle.set(stinkySprite.getX(), stinkySprite.getY(),stinkyWidth, stinkyHeight);

        for (int i = dropSprites.size - 1; i >= 0; i--) {
            Sprite dropSprite = dropSprites.get(i); // Get the sprite from the list
            float dropWidth = dropSprite.getWidth();
            float dropHeight = dropSprite.getHeight();

            dropSprite.translateY(-2f * delta);

            ellieRectangle.set(dropSprite.getX(), dropSprite.getY(),dropWidth, dropHeight);

            // if the top of the drop goes below the bottom of the view, remove it
            if (dropSprite.getY() < -dropHeight) dropSprites.removeIndex(i);
            else if(ellieRectangle.overlaps(stinkyRectangle)){
                dropSprites.removeIndex(i);
            }
        }

// Loop through bullets (backwards so we can safely remove them)
        for (int i = bulletSprites.size - 1; i >= 0; i--) {
            Sprite bullet = bulletSprites.get(i);
            bullet.translateY(5f * delta); // Move bullet upward
            bulletRectangle.set(bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight());

            // Remove bullet if it goes off screen
            if (bullet.getY() > viewport.getWorldHeight()) {
                bulletSprites.removeIndex(i);
                continue; // Move to the next bullet
            }

            // Check collision with Ellies
            for (int j = dropSprites.size - 1; j >= 0; j--) {
                Sprite ellie = dropSprites.get(j);
                ellieRectangle.set(ellie.getX(), ellie.getY(), ellie.getWidth(), ellie.getHeight());

                if (bulletRectangle.overlaps(ellieRectangle)) {
                    dropSprites.removeIndex(j); // Destroy Ellie
                    bulletSprites.removeIndex(i); // Destroy Bullet
                    score++;
                    break; // Exit the inner loop since the bullet is gone
                }
            }
        }


        dropTimer += delta;
        if(dropTimer > 2f){
            dropTimer = 0;
            createEllie();
        }
    }

    private void createBullet(){
        float bulletWidth = 1f;
        float bulletHeight = 1f;

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        float stinkyWidth = stinkySprite.getWidth();
        float stinkyHeight = stinkySprite.getHeight();

        Sprite bulletSprite = new Sprite(bullet);
        bulletSprite.setSize(bulletWidth, bulletHeight);
        bulletSprite.setX(stinkyHeight + 1.5f);

        float delta = Gdx.graphics.getDeltaTime();
        bulletSprite.translateY(2f * delta);
    }
    private void createEllie(){
        float ellieHeight = 1f;
        float ellieWidth = 1f;

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        Sprite ellieSprite = new Sprite(ellie);
        ellieSprite.setSize(ellieWidth, ellieHeight);
        ellieSprite.setX(random(0, worldWidth - ellieWidth));
        ellieSprite.setY(worldHeight);
        dropSprites.add(ellieSprite);
    }
    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void dispose() {
        // Destroy application's resources here.
    }
}
