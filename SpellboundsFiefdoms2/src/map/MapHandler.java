package map;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import input.KeyHandler;

public class MapHandler {
	
	private Map test;
	private Map currMap;
	
	public MapHandler() {
		// TEMP, initialize test map
		test = new Map();
		test.loadMap("test-map-3");
		currMap = test;
	}
	
	public void tick() {
		currMap.tick();
		
		if(KeyHandler.getKey(KeyEvent.VK_M)) {
			currMap = test;
		}
	}
	
	public void render(Graphics2D g) {
		currMap.render(g);
	}
	
	public Map getCurrMap() {
		return currMap;
	}
	
	public void setCurrMap(Map currMap) {
		this.currMap = currMap;
	}
	
}
