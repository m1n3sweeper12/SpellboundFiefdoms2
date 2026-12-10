package audio;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class MusicLoader {
	
	public static boolean muted;
	
	public static ArrayList<Clip> clips = new ArrayList<Clip>();
	
	public static void play(String file, boolean loop) {
		File music = new File(file);
		try {
			AudioInputStream audio = AudioSystem.getAudioInputStream(music);
			try {
				Clip clip = AudioSystem.getClip();
				clip.open(audio);
				FloatControl volControl = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
				volControl.setValue(6);
				if(!muted) {
					clip.start();
					clips.add(clip);
				}
				if(loop) {
					clip.loop(Clip.LOOP_CONTINUOUSLY);
				}
			} catch (LineUnavailableException e) {
				e.printStackTrace();
			}
		} catch (UnsupportedAudioFileException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
	
	public static void setVolume(Clip c, int volume) {
		FloatControl volControl = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
		volControl.setValue(volume);
	}
	
	public static void mute() {
		muted = true;
		for(Clip c : clips) {
			setVolume(c, -80);
		}
	}
	
	public static void unmute() {
		muted = false;
		for(Clip c : clips) {
			setVolume(c, 6);
		}
	}
	
}