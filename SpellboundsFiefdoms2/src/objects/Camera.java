package objects;

import map.Map;

public class Camera {
	
	private float x, y;
	
	public Camera(float x, float y) {
		this.x = x;
		this.y = y;
	}
	
	public void tick(GameObject player, Map m, int screenWidth, int screenHeight) {
		x = player.getCenterX() - screenWidth/2;
		y = player.getCenterY() - screenHeight/2;
		
		
		if(x < 0) {
			x = 0;
		}
		
		if(x > (m.getMapWidth()*m.getSectionWidth()*Map.TILE_SIZE - screenWidth)) {
			x = m.getMapWidth()*m.getSectionWidth()*Map.TILE_SIZE - screenWidth;
		}
		
		if(y < 0) {
			y = 0;
		}

		if(y > (m.getMapHeight()*m.getSectionHeight()*Map.TILE_SIZE - screenHeight)) {
			y = m.getMapHeight()*m.getSectionHeight()*Map.TILE_SIZE - screenHeight;
		}
	}
	
	public float getX() {
		return x;
	}
	
	public void setX(float x) {
		this.x = x;
	}
	
	public float getY() {
		return y;
	}
	
	public void setY(float y) {
		this.y = y;
	}
	
}
