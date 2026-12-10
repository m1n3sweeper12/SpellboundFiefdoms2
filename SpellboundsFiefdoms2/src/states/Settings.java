package states;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import audio.MusicLoader;
import core.Main;
import input.MouseHandler;
import ui.Button;
import utils.Colors;

public class Settings extends State{
	
	private static Button back, mute;
	private static boolean canClickMute;
	
	// constructor, initializes buttons
	public Settings(Main main) {
		super(main);
		canClickMute = true;
	}
	
	@Override
	public void init() {
		back = new Button(10, 10, 150, 50, "Back",
				Colors.orange, new Font("Monospaced", Font.BOLD, 24));
		back.addAction(Settings::backPressed);
		mute = new Button(100, 100, 150, 50, "Mute",
				Colors.orange, new Font("Monospaced", Font.BOLD, 24));
		mute.addAction(Settings::mutePressed);
	}

	@Override
	public void tick() {
		// update buttons
		back.tick();
		mute.tick();
		
		if(!MouseHandler.getButton(MouseEvent.BUTTON1)) {
			canClickMute = true;
		}
	}

	@Override
	public void render(Graphics2D g) {
		// draw background
		g.setColor(Colors.black.brighter().brighter());
		g.fillRect(0, 0, main.getWidth(), main.getHeight());
		// draw settings title
		g.setColor(Colors.white);
		g.setFont(new Font("Serif", Font.BOLD, 36));
		g.drawString("Settings", main.getWidth()/2 - g.getFontMetrics().stringWidth("Settings")/2, 50);
		
		// render buttons
		back.render(g);
		mute.render(g);
	}
	
	public static void backPressed() {
		// switch to menu state
		StateHandler.state = STATES.Menu;
		save();
	}
	
	public static void mutePressed() {
		if(canClickMute) {
			if(MusicLoader.muted) {
				MusicLoader.unmute();
				mute.setText("Mute");
			} else {
				MusicLoader.mute();
				mute.setText("Unmute");
			}
			canClickMute = false;
		}
	}
	
	public static void save() {
		
	}
	
}
