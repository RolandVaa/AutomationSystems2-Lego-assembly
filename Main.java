package mygame;

import java.util.ArrayList;

import com.jme3.app.SimpleApplication;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.RenderManager;
import com.jme3.light.PointLight;
import com.jme3.math.Vector3f;

/**
 * This is the Main Class of your Game. You should only do initialization here.
 * Move your Logic into AppStates or Controls
 * @author normenhansen
 */

public class Main extends SimpleApplication {

	public static float floorHeight = -15;
	public AssemblyStation station;
	public static RobotArm robotArm;
	public LegoBuffer legoBuffer;
	boolean freeze = false; // debug tarkoituksiin ñ laita true siin‰ kohdassa koodia
	// mihin haluat robotin pys‰htyv‰n
	boolean moving = false; // true kun robotti liikkuu
	boolean goingToLego = false; // true kun menn‰‰n hakemaan legoa bufferista
	Lego lego;
	int slotIndex = 0; // kokoonpanoaseman slot
	final int numColors = 4; // final on sama kuin C-kielen const
	int colorIndex = 0; // ìcolorsî (kts alla) listan indeksi
	// listan perusteella tiedet‰‰n miss‰ j‰rjestyksess‰ lajitellaan v‰rin mukaan
	ArrayList<String> colors = new ArrayList(numColors);
	boolean stackMode = true;
	int legoCount = 0;


	public static void main(String[] args) {
		Main app = new Main();
		app.start();
	}

	@Override
	public void simpleInitApp() {

		flyCam.setMoveSpeed(10);

		/*
		 Lego legoBlue = new Lego(assetManager, "blue");
		 Lego legoPink = new Lego(assetManager, "pink");
		 Lego legoYellow = new Lego(assetManager, "yellow");
		 Lego legoGreen = new Lego(assetManager, "green");
		 Lego legoGray = new Lego(assetManager, "defaultColor");
		 rootNode.attachChild(legoBlue.node);
		 rootNode.attachChild(legoPink.node);
		 rootNode.attachChild(legoYellow.node);
		 rootNode.attachChild(legoGreen.node);
		 rootNode.attachChild(legoGray.node);
		 legoBlue.node.setLocalTranslation(-4f, 0, 0);
		 legoPink.node.setLocalTranslation(-2f, 0, 0);
		 legoGreen.node.setLocalTranslation(2f, 0, 0);
		 legoGray.node.setLocalTranslation(4f, 0, 0);
		 */


		robotArm = new RobotArm(assetManager, rootNode);
		station = new AssemblyStation(assetManager, rootNode, 5, -11);
		legoBuffer = new LegoBuffer(assetManager, rootNode, 5f, -29f, 10, 6);


		PointLight lamp_light = new PointLight();
		lamp_light.setColor(ColorRGBA.White);
		lamp_light.setRadius(400f);
		lamp_light.setPosition(new Vector3f(2f, 8.0f, 10.0f));
		rootNode.addLight(lamp_light);

		colors.add("yellow");
		// lis‰‰ muut v‰rit teht‰v‰nannon mukaisessa j‰rjestyksess‰
		colors.add("blue");
		colors.add("pink");
		colors.add("green");


	}

	@Override
	public void simpleUpdate(float tpf) {
		
		if(!freeze && moving) {
			moving = station.move();
		}

		if (!stackMode) {
			if(!moving && !freeze) {
				// moving=false tarkoittaa ett‰ saavuttiin reitin p‰‰h‰n, joten on 2 tapausta:
				// otetaan lego mukaan tai j‰tet‰‰n se
				if(goingToLego) { // otetaan lego mukaan
					// nyt ollaan bufferilla sen legon kohdalla mik‰ otetaan mukaan
					// v:hen laitetaan kokoonpanoaseman slot numero îslotIndexî koordinaatit
					Vector3f v = station.slotPosition(slotIndex);
					slotIndex++;
					// suoritetaan APP kohteeseen v
					station.initMoveToStation(lego, v);
					goingToLego = false;
					moving = true;
				} else { // j‰tet‰‰n lego t‰h‰n
					if(lego != null) { // k‰ynnistyksen yhteydess‰ t‰t‰ koodia ei suoriteta
						// lego on nyt toimitettu oikeaan paikkaan kokoonpanoasemalle
						// otetaan paikka talteen ennen kuin irrotetaan noodi
						Vector3f loc = lego.node.getWorldTranslation();
						// irrota legon node tooltipin nodesta
						// (t‰m‰ on pitk‰ rimpsu jossa k‰ytet‰‰n monen olion nime‰
						lego.node.removeFromParent();
						lego.node.setLocalTranslation(loc);
						// legon node ei ole nyt kiinni miss‰‰n nodessa, joten se ei tule
						// n‰kyviin ennen kuin korjaat asian
						station.node.attachChild(lego.node);
					}
					// haetaan bufferista seuraava lego, jonka v‰ri on: colors.get(colorIndex)
					// eli p‰ivit‰ muuttujan ílegoí arvo
					lego = legoBuffer.giveLego(colors.get(colorIndex));
					moving = true;
					if (lego == null) {
						// bufferissa ei ole enemp‰‰ t‰m‰nv‰risi‰ legoja
						colorIndex++;
						if(colorIndex >= numColors) {
							// kaikki legot on siirretty
							freeze = true; // t‰m‰n j‰lkeen mit‰‰n ei tapahdu
						} else {
							// haetaan bufferista seuraava lego, jonka v‰ri on:
							// colors.get(colorIndex)
							lego = legoBuffer.giveLego(colors.get(colorIndex));
						}
					}
					if(!freeze) {
						station.initMoveToLego(lego);
					}
					goingToLego = true;
				}
			}
		} else {
			if(!moving && !freeze) {
				// moving=false tarkoittaa ett‰ saavuttiin reitin p‰‰h‰n, joten on 2 tapausta:
				// otetaan lego mukaan tai j‰tet‰‰n se
				if(goingToLego) { // otetaan lego mukaan
					// nyt ollaan bufferilla sen legon kohdalla mik‰ otetaan mukaan
					// v:hen laitetaan kokoonpanoaseman slot numero îslotIndexî koordinaatit
					Vector3f v = station.slotPosition(slotIndex);
					v = v.add(0, legoCount * lego.box.yExtent * 2, 0);
					legoCount++;
					// suoritetaan APP kohteeseen v
					station.initMoveToStation(lego, v);
					goingToLego = false;
					moving = true;
				} else { // j‰tet‰‰n lego t‰h‰n
					if(lego != null) { // k‰ynnistyksen yhteydess‰ t‰t‰ koodia ei suoriteta
						// lego on nyt toimitettu oikeaan paikkaan kokoonpanoasemalle
						// otetaan paikka talteen ennen kuin irrotetaan noodi
						Vector3f loc = lego.node.getWorldTranslation();
						// irrota legon node tooltipin nodesta
						// (t‰m‰ on pitk‰ rimpsu jossa k‰ytet‰‰n monen olion nime‰
						lego.node.removeFromParent();
						lego.node.setLocalTranslation(loc);
						// legon node ei ole nyt kiinni miss‰‰n nodessa, joten se ei tule
						// n‰kyviin ennen kuin korjaat asian
						station.node.attachChild(lego.node);
					}
					// haetaan bufferista seuraava lego, jonka v‰ri on: colors.get(colorIndex)
					// eli p‰ivit‰ muuttujan ílegoí arvo
					lego = legoBuffer.giveLego(colors.get(colorIndex));
					moving = true;
					if (lego == null) {
						// bufferissa ei ole enemp‰‰ t‰m‰nv‰risi‰ legoja
						colorIndex++;
						legoCount = 0;
						slotIndex++;
						if(colorIndex >= numColors) {
							// kaikki legot on siirretty
							freeze = true; // t‰m‰n j‰lkeen mit‰‰n ei tapahdu
						} else {
							// haetaan bufferista seuraava lego, jonka v‰ri on:
							// colors.get(colorIndex)
							lego = legoBuffer.giveLego(colors.get(colorIndex));
						}
					}
					if(!freeze) {
						station.initMoveToLego(lego);
					}
					goingToLego = true;
				}
			}
		}
	}


	@Override
	public void simpleRender(RenderManager rm) {
		//TODO: add render code
	}
} 