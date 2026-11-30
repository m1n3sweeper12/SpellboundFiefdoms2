package map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import objects.GameObject;
import objects.ObjectHandler;
import objects.Player;
import states.Game;
import utils.Colors;

public class Map {
	
	private ArrayList<MapSection> sections;
	private ArrayList<Structure> structures;
	private int mapWidth, mapHeight;
	private int sectionWidth, sectionHeight;
	public static final int TILE_SIZE = 48;
	private Rectangle mapBounds;
	
	public Map() {
		sections = new ArrayList<MapSection>();
		structures = new ArrayList<Structure>();
	}
	
	public void tick() {
		// TODO: optimize map section updating
		// tick map sections
		for(MapSection s : sections) {
			s.tick();
		}
		// tick structures
		for(Structure s : structures) {
			s.tick();
		}
	}
	
	public void render(Graphics2D g) {
		// TODO: optimize map section rendering
		// render map sections
		for(MapSection s : sections) {
			s.render(g);
		}
		// render structures
		for(Structure s : structures) {
			s.render(g);
		}
	}
	
	// renders a 5x5 window of the map as a mini map
	public void renderMiniMap(Graphics2D g, ObjectHandler oh) {
	    // get player object to center mini map
	    Player p = null;
	    for (GameObject o : oh.getObjects()) {
	        if (o.getID() == 0) {
	            p = (Player) o;
	            break;
	        }
	    }

	    if (p != null) {
	        // top-left corner of mini map on screen
	        int miniStartX = 50;
	        int miniStartY = 170;

	        int scale = 3;

	        // calculate pixel dimensions of one section and the 5x5 view window
	        int secPixelW = sectionWidth * scale;
	        int secPixelH = sectionHeight * scale;
	        int viewSize = 5;
	        int viewPixelW = viewSize * secPixelW;
	        int viewPixelH = viewSize * secPixelH;

	        // find the player's exact position in minimap pixels
	        int playerMiniX = (p.getCenterX() * scale) / Map.TILE_SIZE;
	        int playerMiniY = (p.getCenterY() * scale) / Map.TILE_SIZE;

	        // center the 5x5 view window on the player's exact minimap coordinates
	        int offsetX = playerMiniX - (viewPixelW / 2);
	        int offsetY = playerMiniY - (viewPixelH / 2);

	        // clamp offset so the camera stops at map edges (handles maps smaller than 5x5 too)
	        int maxOffsetX = Math.max(0, (mapWidth * secPixelW) - viewPixelW);
	        int maxOffsetY = Math.max(0, (mapHeight * secPixelH) - viewPixelH);
	        offsetX = Math.max(0, Math.min(offsetX, maxOffsetX));
	        offsetY = Math.max(0, Math.min(offsetY, maxOffsetY));

	        // draw background border for the fixed 5x5 window
	        g.setColor(Colors.black);
	        g.fillRect(miniStartX - scale, miniStartY - scale, viewPixelW + scale * 2, viewPixelH + scale * 2);

	        // save original clip and transform
	        java.awt.Shape oldClip = g.getClip();
	        java.awt.geom.AffineTransform oldTransform = g.getTransform();

	        // restrict all subsequent drawing to the 5x5 minimap box
	        g.setClip(miniStartX, miniStartY, viewPixelW, viewPixelH);

	        // smoothly translate canvas by the exact pixel offset
	        g.translate(-offsetX, -offsetY);

	        // determine visible section bounds (pad by 1 section for smooth partial edge rendering)
	        int minVisibleSecX = (offsetX / secPixelW) - 1;
	        int maxVisibleSecX = ((offsetX + viewPixelW) / secPixelW) + 1;
	        int minVisibleSecY = (offsetY / secPixelH) - 1;
	        int maxVisibleSecY = ((offsetY + viewPixelH) / secPixelH) + 1;

	        // draw tiles if section unlocked
	        for (MapSection s : sections) {
	            // optimization: skip sections completely outside the padded visible window
	            if (s.getX() < minVisibleSecX || s.getX() > maxVisibleSecX ||
	                s.getY() < minVisibleSecY || s.getY() > maxVisibleSecY) {
	                continue;
	            }

	            // draw rectangle over section if locked
	            if (s.isLocked()) {
	                g.setColor(Colors.orange.darker());
	                g.fillRect(miniStartX + s.getX() * secPixelW, miniStartY + s.getY() * secPixelH, secPixelW, secPixelH);
	                g.setColor(Colors.orange.darker().darker());
	                g.drawRect(miniStartX + s.getX() * secPixelW, miniStartY + s.getY() * secPixelH, secPixelW, secPixelH);
	            } else {
	                // draw tiles if not locked
	                for (Tile t : s.getTiles()) {
	                    g.setColor(t.getColor());
	                    int x = t.getBounds().x / Map.TILE_SIZE;
	                    int y = t.getBounds().y / Map.TILE_SIZE;
	                    g.fillRect(miniStartX + x * scale, miniStartY + y * scale, scale, scale);
	                }
	            }

	            // if debugging, draw section type grid
	            if (Game.debugging) {
	                switch (s.getID()) {
	                    case 0: g.setColor(Color.black); break;
	                    case 1: g.setColor(Color.red); break;
	                    case 2: g.setColor(Color.blue); break;
	                }
	                g.drawRect(miniStartX + s.getX() * secPixelW, miniStartY + s.getY() * secPixelH, secPixelW, secPixelH);
	            }
	        }

	        // draw objects (centered on their coordinates)
	        for (GameObject obj : oh.getObjects()) {
	            g.setColor(obj.getColor());
	            int objMiniX = (obj.getCenterX() * scale) / Map.TILE_SIZE;
	            int objMiniY = (obj.getCenterY() * scale) / Map.TILE_SIZE;
	            g.fillOval(miniStartX + objMiniX - scale, 
	                       miniStartY + objMiniY - scale, 
	                       scale * 2, scale * 2);
	        }

	        // restore original clip and transform
	        g.setTransform(oldTransform);
	        g.setClip(oldClip);
	    }
	}
	
	// method to load map from file
	public void loadMap(String name) {
		String tilePath = "res/maps/" + name + "/tiles.txt";
		String structPath = "res/maps/" + name + "/structs.txt";
		
		loadTiles(tilePath);
		loadStructures(structPath);
		
		mapBounds = new Rectangle(0, 0, mapWidth*sectionWidth*TILE_SIZE, mapHeight*sectionHeight*TILE_SIZE);
	}
	
	private void loadTiles(String tilePath) {
		// load data from map file
		Scanner in;
		try {
			in = new Scanner(new File(tilePath));
			// get map width and height (in map sections)
			mapWidth = in.nextInt();
			mapHeight = in.nextInt();
			
			// determine number of locks for map sections
			int numSections = mapWidth*mapHeight;
			boolean[] locks = new boolean[numSections];
			int[] ids = new int[numSections];
			
			// get locks for each section
			for(int i = 0; i < locks.length; i++) {
				int lock = in.nextInt();
				if(lock == 0) {
					locks[i] = false;
				} else {
					locks[i] = true;
				}
			}
			
			// get ids for each section
			for(int i = 0; i < ids.length; i++) {
				int id = in.nextInt();
				ids[i] = id;
			}
			
			// get section width and height (in tiles)
			sectionWidth = in.nextInt();
			sectionHeight = in.nextInt();
			
			// loop through map and instantiate each map section
			for(int y = 0; y < mapHeight; y++) {
				for(int x = 0; x < mapWidth; x++) {
					int index = y*mapWidth + x;
					MapSection section = new MapSection(ids[index], sectionWidth, sectionHeight);
					section.setX(x);
					section.setY(y);
					section.setLocked(locks[index]);
					section.setBounds(new Rectangle(x*sectionWidth*Map.TILE_SIZE,
							y*sectionHeight*Map.TILE_SIZE, sectionWidth*TILE_SIZE, sectionHeight*TILE_SIZE));
					section.setSpawnBounds(new Rectangle(x*sectionWidth*Map.TILE_SIZE + 10,
							y*sectionHeight*Map.TILE_SIZE + 10, sectionWidth*TILE_SIZE - 20,
							sectionHeight*TILE_SIZE - 20));
					sections.add(section);
				}
			}
			
			// fill sections
			/*
			 * This section is very confusing at first.
			 * The idea is to simplify map file creation,
			 * compared to just looping through the sections directly.
			 * The y variable represents the y value of the current section.
			 * The x variable represents the x value of the current section.
			 * The yy variable represents the y value of the current tile.
			 * The xx variable represents the x value of the current tile.
			 * These values can then be used to get the correct coordinate location of the current tile id.
			 * The id is then used to add the correct tile at that coordinate to that map section.
			 * Once more complex tile ids are created, this section could get very messy, and will
			 * likely have to be broken into multiple functions.
			 */
			for(int y = 0; y < mapHeight; y++) {
				for(int yy = 0; yy < sectionHeight; yy++) {
					for(int x = 0; x < mapWidth; x++) {
						MapSection curr = sections.get(y*mapWidth + x);
						for(int xx = 0; xx < sectionWidth; xx++) {
							// get tile id
							int tileID = in.nextInt();
							// get tile position
							int tileX = x*sectionWidth + xx;
							int tileY = y*sectionHeight + yy;
							// depending on tile ID, initialize proper tile
							switch(tileID) {
							case 0: // TEMP, not solid
								curr.getTiles().add(new Tile(tileX*TILE_SIZE, tileY*TILE_SIZE, TILE_SIZE, TILE_SIZE,
										false, null, Colors.green));
								break;
							case 1: // TEMP, solid
								curr.getTiles().add(new Tile(tileX*TILE_SIZE, tileY*TILE_SIZE, TILE_SIZE, TILE_SIZE,
										true, null, Colors.black.brighter().brighter()));
								break;
							case 2: // TEMP, path tile, not solid
								curr.getTiles().add(new Tile(tileX*TILE_SIZE, tileY*TILE_SIZE, TILE_SIZE, TILE_SIZE,
										false, null, Colors.red.darker().darker()));
								break;
							}
						}
					}
				}
			}
			
			in.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	private void loadStructures(String structPath) {
		// load data from structure file
		Scanner in;
		try {
			in = new Scanner(new File(structPath));
			
			// get the number of structures to load
			int numStructs = in.nextInt();
			
			// loop through each structure
			for(int i = 0; i < numStructs; i++) {
				// get structure info
				int x = in.nextInt();
				int y = in.nextInt();
				int width = in.nextInt();
				int height = in.nextInt();
				int type = in.nextInt();
				
				// create structure
				Structure s = null;
				
				String houseInt = in.next();
				
				switch(type) {
				case 0: // house
					s = new House(x, y, width, height, houseInt);
					break;
				}
				
				// load structure tiles
				for(int yy = 0; yy < height; yy++) {
					for(int xx = 0; xx < width; xx++) {
						int tileX = (x + xx)*TILE_SIZE;
						int tileY = (y + yy)*TILE_SIZE;
						int tileID = in.nextInt();
						
						switch(tileID) {
						case 0: // empty
							break;
						case 1: // wall tile
							s.exterior[yy*width + xx] = new StructTile(1, tileX, tileY, TILE_SIZE, TILE_SIZE,
									true, null, Colors.orange);
							break;
						case 2: // door
							s.exterior[yy*width + xx] = new Door(s, tileX, tileY, TILE_SIZE, TILE_SIZE,
									false, null, Colors.yellow);
							break;
						case 3: // window
							s.exterior[yy*width + xx] = new StructTile(1, tileX, tileY, TILE_SIZE, TILE_SIZE,
									true, null, Colors.black);
						}
						
						
					}
				}
				
				structures.add(s);
			}
			
			in.close();
		} catch(IOException e) {
			e.printStackTrace();
		}
	}
	
	public ArrayList<MapSection> getSections() {
		return sections;
	}
	
	public ArrayList<Structure> getStructures() {
		return structures;
	}
	
	public int getMapWidth() {
		return mapWidth;
	}
	
	public int getMapHeight() {
		return mapHeight;
	}
	
	public int getSectionWidth() {
		return sectionWidth;
	}
	
	public int getSectionHeight() {
		return sectionHeight;
	}
	
	public Rectangle getBounds() {
		return mapBounds;
	}
	
}
