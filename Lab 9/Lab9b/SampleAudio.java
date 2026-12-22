import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

import javax.sound.sampled.*;
import javax.swing.*;


public class SampleAudio extends JFrame {

    private final String pathToClip = "audio/gemilang.wav";
    private JButton playBtn;
    private boolean soundLoaded;
    private Clip clip;

    // Track the current state of playback so the button can shift
    // between Play, Pause and Resume.
    private enum State { STOPPED, PLAYING, PAUSED }
    private State state = State.STOPPED;

    // Remember where the clip was paused so we can resume from there.
    private int pausePosition = 0;

    public void initialize() {
      setSize(300,200);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLayout(null);

      // try to load the sound from the file...
      try {
         // Open an audio input stream.
         File file = new File(pathToClip);
         AudioInputStream audioIn = AudioSystem.getAudioInputStream(file);

         // Get a sound clip resource, open audio clip, and
         // load samples from the audio input stream.
         clip = AudioSystem.getClip();
         clip.open(audioIn);
         soundLoaded = true;
      }
      catch (UnsupportedAudioFileException e) {
         soundLoaded = false;
         e.printStackTrace();
      }
      catch (IOException e) {
         soundLoaded = false;
         e.printStackTrace();
      }
      catch (LineUnavailableException e) {
         soundLoaded = false;
         e.printStackTrace();
      }

      // When the clip reaches the end on its own, reset back to Play.
      if (soundLoaded) {
         clip.addLineListener(new LineListener() {
            public void update(LineEvent event) {
               if (event.getType() == LineEvent.Type.STOP
                     && state == State.PLAYING) {
                  state = State.STOPPED;
                  pausePosition = 0;
                  playBtn.setText(">> Play >>");
               }
            }
         });
      }

      // make a button to play sound clip...
      playBtn = new JButton(">> Play >>");
      playBtn.setBounds(20, 20,  200,  50);

      playBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!soundLoaded)
                    return;

                switch (state) {
                    case STOPPED:
                        // Play from the beginning
                        clip.setFramePosition(0);
                        clip.start();
                        state = State.PLAYING;
                        playBtn.setText("|| Pause ||");
                        break;

                    case PLAYING:
                        // Pause: stop and remember the position
                        pausePosition = clip.getFramePosition();
                        clip.stop();
                        state = State.PAUSED;
                        playBtn.setText(">> Resume >>");
                        break;

                    case PAUSED:
                        // Resume from where it was paused
                        clip.setFramePosition(pausePosition);
                        clip.start();
                        state = State.PLAYING;
                        playBtn.setText("|| Pause ||");
                        break;
                }
            }});

      add(playBtn);
      setVisible(true);
   }

    public static void main(String[] args) {
		SampleAudio sa = new SampleAudio();
		sa.initialize();
	}
}
