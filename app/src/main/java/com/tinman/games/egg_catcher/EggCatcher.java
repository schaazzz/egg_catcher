package com.tinman.games.egg_catcher;

/* Imported packages. */
import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Message;
import android.widget.TextView;

import com.tinman.games.egg_catcher.GameView.GameThread;

/**
 * The game implementation activity.
 * 
 * @author Shahzeb Ihsan
 * @version 1.0
 * @see {@link SplashScreen}, {@link StartDialog}, {@link GameView}
 */
public class EggCatcher extends Activity implements SensorEventListener {
   /**
    *  Public class members.
    */
   public static final int NUM_CHANCES = 5;
   public static final int MIN_NUM_EGGS = 3;
   public static final int MAX_NUM_EGGS = 5;
   public static final int MAX_SHOO_SEC = 3;
   public static final int NUM_EGGS_STOLEN = 3;
   public static final int SCORE_PER_EGG = 10;
   public static final int BIRD_INTERVAL = 25;
   public static final int YELLOW_EGG_BONUS = 100;
   public static final int YELLOW_EGG_THRESHOLD = 500;
   public static final int BLUE_EGG_THRESHOLD = 1000;
   public static final int CROW_SHOO_BONUS = 25;
   public static final int EAGLE_SHOO_BONUS = 50;
   
   /**
    *  Private class members.
    */
   /* Minimum tilt (in m/s^2) before the avatar starts moving. Acts as a
    * dead-zone so the avatar stays still when the phone is held level. */
   private static final float TILT_THRESHOLD = 1.5f;

   private GameView mGameView;
   private GameThread mGameThread;
   private SensorManager mSensorManager;
   private Sensor mAccelerometer;
   
   @Override
   /**
    *  Called when the activity is first created.
    */
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.eggcatcher);
      
      /* Initialize the game view. */
      mGameView = (GameView)findViewById(R.id.game);
      mGameView.setTextViews((TextView)findViewById(R.id.score_text),
                             (TextView)findViewById(R.id.eggs_text),
                             (TextView)findViewById(R.id.chances_text),
                             (TextView)findViewById(R.id.game_over),
                             (TextView)findViewById(R.id.game_paused),
                             (TextView)findViewById(R.id.time_text));
      
      /* Setup the sensor manager and the accelerometer. The legacy
       * orientation sensor used by the original game has been removed from
       * modern Android, so tilt is derived from the accelerometer instead. */
      mSensorManager = (SensorManager)getSystemService(SENSOR_SERVICE);
      if (mSensorManager != null) {
         mAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
      }
   }
   
   @Override
   /**
    *  Called when the activity is resumed.
    */
   protected void onResume() {
      super.onResume();
      
      /* Register the sensor listener. */
      if (mSensorManager != null && mAccelerometer != null) {
         mSensorManager.registerListener(this, mAccelerometer,
                                         SensorManager.SENSOR_DELAY_GAME);
      }
   }
   
   @Override
   /**
    *  Called when the activity is paused.
    */
   protected void onPause() {
      super.onPause();
      
      /* Unregister the sensor listener to save battery while not in front. */
      if (mSensorManager != null) {
         mSensorManager.unregisterListener(this);
      }
   }
   
   @Override
   /**
    * onSensorChanged callback method as specified in SensorEventListener.
    */
   public void onSensorChanged(SensorEvent event) {
      /* If the game thread object is not initialized, initialize it. */
      if(mGameThread == null) {
         mGameThread = mGameView.getThread();
         return;
      }

      if(event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
         return;
      }

      /* In landscape, the device's Y axis (event.values[1]) runs across the
       * short edge of the phone, so tilting the device left/right changes its
       * sign. Positive tilt is treated as right movement and negative tilt as
       * left movement, so the character moves in the same direction as the tilt. */
      float tilt = event.values[1];

      synchronized(this) {
         Message msg = new Message();
         if(tilt > TILT_THRESHOLD) {
            msg.what = GameView.EVENT_MOVE_RIGHT;
            msg.obj = (int) tilt;
            mGameThread.mGameMsgHandler.sendMessage(msg);
         } else if(tilt < -TILT_THRESHOLD) {
            msg.what = GameView.EVENT_MOVE_LEFT;
            msg.obj = (int) tilt;
            mGameThread.mGameMsgHandler.sendMessage(msg);
         } else {
            msg.what = GameView.EVENT_STAND_STILL;
            mGameThread.mGameMsgHandler.sendMessage(msg);
         }
      }
   }
   
   @Override
   /**
    * onAccuracyChanged callback method as specified in SensorEventListener.
    */
   public void onAccuracyChanged(Sensor sensor, int accuracy) {
      /* Nothing to see here, move along... */
   }
}
