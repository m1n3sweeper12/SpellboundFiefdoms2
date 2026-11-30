package objects;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

import input.KeyHandler;
import map.Map;
import objects.items.Inventory;
import states.Game;

public class Player extends GameObject {
	
	private Inventory inventory;
	private int currSlot; // tracks index of current item
	private boolean canMoveSlot, canUseItem; // tracks key press for moving current slot
	private int power, powerIncTimer; // controls how much a player can use an item
	private Rectangle roamBoundary;
	private int gold;
	
	public Player(int x, int y) {
		super(0, x, y, Map.TILE_SIZE, Map.TILE_SIZE, 200, 2, 200);
		inventory = new Inventory(10);
		heldItem = null;
		currSlot = 0;
		canMoveSlot = true;
		canUseItem = true;
		power = 100;
		powerIncTimer = 10;
		roamBoundary = new Rectangle(getCenterX() - Map.TILE_SIZE, getCenterY() - Map.TILE_SIZE,
				Map.TILE_SIZE*3, Map.TILE_SIZE*3);
		gold = 0;
	}
	
	@Override
	public void objectTick() {
		// infinite stamina if debugging
		if(Game.debugging) runStamina = maxRunStamina;
		
		// regain power
		powerIncTimer--;
		if(powerIncTimer <= 0) {
			power++;
			powerIncTimer = 10;
		}
		if(power > 100) power = 100;
		if(power < 0) power = 0;
		
		if(KeyHandler.getKey(KeyEvent.VK_P)) {
			Game.save();
		}
		
		// BUG: for some reason, when both W & D are pressed, Key Event for E is not registering
		if(KeyHandler.getKey(KeyEvent.VK_E)) { // use current item
			if(canUseItem && power >= 10 && (xDir != 0 || yDir != 0)) {
				if(heldItem != null) {
					heldItem.useItem(this);
					power -= 10;
				}
				canUseItem = false;
			}
		} else {
			canUseItem = true;
		}
		
		if(KeyHandler.getKey(KeyEvent.VK_SHIFT)) { // player running
			isRunning = true;
		} else {
			isRunning = false;
		}
		
		if(KeyHandler.getKey(KeyEvent.VK_W)) { // player moves up
			setY((int)(this.bounds.y - this.currSpeed));
			yDir = -1;
		}
		if(KeyHandler.getKey(KeyEvent.VK_S)) { // player moves down
			setY((int)(this.bounds.y + this.currSpeed));
			yDir = 1;
		}
		// set y direction to 0 if not moving up or down
		if(!KeyHandler.getKey(KeyEvent.VK_W) && !KeyHandler.getKey(KeyEvent.VK_S)) {
			yDir = 0;
		}
		
		if(KeyHandler.getKey(KeyEvent.VK_A)) {// player moves left
			setX((int)(this.bounds.x - this.currSpeed));
			xDir = -1;
		}
		if(KeyHandler.getKey(KeyEvent.VK_D)) { // player moves right
			setX((int)(this.bounds.x + this.currSpeed));
			xDir = 1;
		}
		// set x direction to 0 if not moving left or right
		if(!KeyHandler.getKey(KeyEvent.VK_A) && !KeyHandler.getKey(KeyEvent.VK_D)) {
			xDir = 0;
		}
		
		if(KeyHandler.getKey(KeyEvent.VK_LEFT)) { // move current slot to the left
			if(canMoveSlot) {
				currSlot--;
				canMoveSlot = false;
				if(currSlot < 0) {
					currSlot = 9;
				}
			}
		} else if(KeyHandler.getKey(KeyEvent.VK_RIGHT)) { // move current slot to the right
			if(canMoveSlot) {
				currSlot++;
				canMoveSlot = false;
				if(currSlot > 9) {
					currSlot = 0;
				}
			}
		} else {
			canMoveSlot = true;
		}
		heldItem = inventory.getItem(currSlot);
		if(heldItem != null) {
			heldItem.setX(getCenterX());
			heldItem.setY(getCenterY());
		}
		if(heldItem != null) { // tick current item
			heldItem.objectTick();
		}
		
		roamBoundary.x = getX() - Map.TILE_SIZE;
		roamBoundary.y = getY() - Map.TILE_SIZE;
	}
	
	@Override
	public void objectRender(Graphics2D g) {
		// render player
		g.setColor(c);
		g.fill(bounds);
		g.setColor(c.darker());
		g.draw(bounds);
		// draw currently held item
		this.drawHeldItem(g);
		
		if(Game.debugging) {
			g.setColor(Color.black);
			g.draw(roamBoundary);
		}
	}
	
	public Inventory getInventory() {
		return inventory;
	}
	
	public int getCurrSlot() {
		return currSlot;
	}
	
	public void setCurrSlot(int currSlot) {
		this.currSlot = currSlot;
	}
	
	public int getPower() {
		return power;
	}
	
	public void setPower(int power) {
		this.power = power;
	}
	
	public Rectangle getRoamBoundary() {
		return roamBoundary;
	}
	
	public int getGold() {
		return gold;
	}
	
	public void setGold(int gold) {
		this.gold = gold;
	}

}
