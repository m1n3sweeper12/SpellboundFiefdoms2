package objects.passives;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import input.KeyHandler;
import states.Game;
import utils.Colors;

public class NPCTest extends Passive {
	
	private boolean shopMenuOpen;
	private boolean canToggleShop;
	
	public NPCTest(int x, int y) {
		super(x, y, 100, 1);
		shopMenuOpen = false;
		canToggleShop = true;
	}
	
	@Override
	public void objectTick() {
		currItem = inventory.getItem(0);
		if(isInteracting) {
			runInteractionScript();
		}
	}
	
	@Override
	public void objectRender(Graphics2D g) {
		g.setColor(Colors.blue);
		g.fill(bounds);
		g.setColor(Colors.blue.darker());
		g.draw(bounds);
		
		// draw held item
		this.drawHeldItem(g);
		
		if(isInteracting) {
			g.setColor(Colors.white);
			g.fillRect(bounds.x + bounds.width, bounds.y - bounds.width, 64, 48);
			g.setColor(Colors.white.darker().darker());
			g.drawRect(bounds.x + bounds.width, bounds.y - bounds.width, 64, 48);
			g.setColor(Colors.black);
			g.setFont(new Font("Monospaced", Font.PLAIN, 12));
			g.drawString("Press U", bounds.x + bounds.width + 4, bounds.y - bounds.width + 12);
			g.drawString("to open", bounds.x + bounds.width + 4, bounds.y - bounds.width + 24);
			g.drawString("shop", bounds.x + bounds.width + 4, bounds.y - bounds.width + 36);
			
			if(shopMenuOpen) {
				Game.drawShopMenu = true;
			} else {
				Game.drawShopMenu = false;
			}
		} else {
			shopMenuOpen = false;
			Game.drawShopMenu = false;
		}
	}
	
	private void runInteractionScript() {
		if(isInteracting) {
			if(KeyHandler.getKey(KeyEvent.VK_U)) {
				if(canToggleShop) {
					shopMenuOpen = !shopMenuOpen;
					canToggleShop = false;
				}
			} else {
				canToggleShop = true;
			}
		}
	}

}
