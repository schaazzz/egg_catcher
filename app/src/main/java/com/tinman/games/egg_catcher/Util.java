package com.tinman.games.egg_catcher;

/* Imported packages. */
import android.content.Context;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

/**
 * Utility class.
 * 
 * @author Zihua Qiu
 * @version 1.0
 */
public class Util {
   
   /**
    * Utility sub-class for playing audio clips.
    *
    * @author Zihua Qiu
    * version 1.0
    */
   public class AudioClip {
      /**
       * Private class members.
       */
      private String name;
      private MediaPlayer mPlayer;
      private boolean mLoop = false;
      private boolean mPlaying = false;
     
      /**
       * Audio clip class constructor.
       * 
       * @param ctx Context of the calling activity.
       * @param resID Resource ID.
       */
      public AudioClip(Context ctx, int resID) {
         /* Initialize the media player object. */
         name = ctx.getResources().getResourceName(resID);
         mPlayer = MediaPlayer.create(ctx, resID);
         mPlayer.setVolume(1.0f, 1.0f);
         
         /* Callback for for playback is complete . */
         mPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
               mPlaying = false;
               
               /* If mLoop is true, start the clip again. */
               if ( mLoop) {
                  Log.d("EggCatcher", "AudioClip loop " + name);
                  mPlaying = true;
                  mp.start();
               }
            }
         });
      }

      /**
       * Play the audio clip.
       */
      public synchronized void play() {
         /* If a sound clip is already playing, return. */
         if(mPlaying) { 
            return;
         }
           
         /* Play the audio clip. */
         if (mPlayer != null ) {
            mPlaying = true;
            mPlayer.start();
         }
      }
      
      /**
       * Stop the audio clip.
       */
      public synchronized void stop() {
         try {
            mLoop = false;
            if (mPlaying) { 
               mPlaying = false;
               mPlayer.pause();
               mPlayer.release();
            }
         } catch (Exception e) {
            Log.e("EggCatcher", "Failed to stop audio clip", e);
         }
      }
      
      /**
       * Play the audio file and loop the audio playback.
       */
      public synchronized void loop() {
         mLoop = true;
         mPlaying = true;
         mPlayer.start();               
      }
   }
   
   /**
    * Checks if two rectangles are colliding. It is basically
    * just a wrapper for the intersect function in Rect.
    * 
    * @param r1 The first rectangle.
    * @param r2 The second rectangle.
    * @return true if colliding, false otherwise.
    */
   public static boolean isColliding(Rect r1, Rect r2) {
      return Rect.intersects(r1, r2);
   }
   
   /**
    * Vibrate for the specified number of milliseconds.
    * 
    * @param context Activity context.
    * @param ms Vibration time in milliseconds.
    */
   public static void vibrate(Context context, long ms) {
      Vibrator vibrator = getVibrator(context);
      if (vibrator == null || !vibrator.hasVibrator()) {
         return;
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
         vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
      } else {
         vibrator.vibrate(ms);
      }
   }

   /**
    * Resolve the system {@link Vibrator}, using {@link VibratorManager} on
    * Android 12 (API 31) and above and falling back to the legacy service on
    * older releases.
    * 
    * @param context Activity context.
    * @return The system vibrator, or {@code null} if unavailable.
    */
   private static Vibrator getVibrator(Context context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
         VibratorManager manager =
               (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
         return (manager != null) ? manager.getDefaultVibrator() : null;
      }
      return (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
   }
}
