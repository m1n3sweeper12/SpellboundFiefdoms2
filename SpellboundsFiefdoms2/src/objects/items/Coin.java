package objects.items;

import java.awt.Graphics2D;

import objects.GameObject;
import utils.Colors;

public class Coin extends GameObject {

	public Coin(int x, int y) {
		super(5, x, y, 10, 10, 1, 0, 0);
	}

	@Override
	public void objectTick() {
		
	}

	@Override
	public void objectRender(Graphics2D g) {
		g.setColor(Colors.yellow);
		g.fillOval(getX(), getY(), bounds.width, bounds.height);
	}


}
