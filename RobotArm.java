package mygame;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

public class RobotArm {

	Node node = new Node();
	Node tooltipNode = new Node();
	Box mast;
	Box xArm;
	Box yArm;
	Box zArm;
	Box tooltip;
	Geometry mastGeom;
	Geometry xArmGeom;
	Geometry yArmGeom;
	Geometry zArmGeom;
	Geometry tooltipGeom;

	private Vector3f targetLocation; // v‰lietappi
	float step = 2f; // et‰isyys akselia kohden mik‰ liikutaan yhden syklin aikana

	public RobotArm(AssetManager assetManager, Node rootNode) {

		mast = new Box(0.2f, 6, 0.2f);
		xArm = new Box(18, 0.2f, 0.2f);
		yArm = new Box(0.2f, 6, 0.2f);
		zArm = new Box(0.2f, 0.2f, 20);
		tooltip = new Box(0.14f, 0.4f, 0.14f);

		mastGeom = new Geometry("Mast", mast);
		node.attachChild(mastGeom);
		Material mat1 = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat1.setBoolean("UseMaterialColors",true);
		mat1.setColor("Diffuse", ColorRGBA.Orange);
		mastGeom.setMaterial(mat1);
		mastGeom.setLocalTranslation(-8, 0, -10);

		xArmGeom = new Geometry("XArm", xArm);
		node.attachChild(xArmGeom);
		Material mat2 = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat2.setBoolean("UseMaterialColors",true);
		mat2.setColor("Diffuse", ColorRGBA.Orange);
		xArmGeom.setMaterial(mat2);
		xArmGeom.setLocalTranslation(6, 6, 0);

		yArmGeom = new Geometry("YArm", yArm);
		node.attachChild(yArmGeom);
		Material mat3 = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat3.setBoolean("UseMaterialColors",true);
		mat3.setColor("Diffuse", ColorRGBA.Orange);
		yArmGeom.setMaterial(mat3);
		yArmGeom.setLocalTranslation(-7, 6, 0);

		zArmGeom = new Geometry("ZArm", zArm);
		node.attachChild(zArmGeom);
		Material mat4 = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat4.setBoolean("UseMaterialColors",true);
		mat4.setColor("Diffuse", ColorRGBA.Orange);
		zArmGeom.setMaterial(mat4);
		zArmGeom.setLocalTranslation(-8, 6, -8);

		tooltipGeom = new Geometry("Tooltip", tooltip);
		node.attachChild(tooltipNode);
		Material mat5 = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat5.setBoolean("UseMaterialColors",true);
		mat5.setColor("Diffuse", ColorRGBA.Orange);
		tooltipGeom.setMaterial(mat5);
		tooltipNode.setLocalTranslation(-7, -0.4f, 0);
		
		tooltipNode.attachChild(tooltipGeom);
		node.attachChild(tooltipNode);	
		rootNode.attachChild(node);
	}

	// target on v‰lietappi johon kuuluu ajaa
	public void initMove(Vector3f target) {
		targetLocation = target;
	}
	// palauttaa tooltipin alapinnan keskipisteen koordinaatit maailma-koordinaateissa
	// k‰yt‰ Geometry luokan getWorldTranslation()
	public Vector3f getToolTipLocation() {
        Vector3f location = tooltipGeom.getWorldTranslation();
        return location.add(0, -1 * tooltip.yExtent, 0);
    }
	// moves towards target location and returns false when it reached the location
	public boolean move() {
		Vector3f location = getToolTipLocation();
		// lasketaan et‰isyys m‰‰r‰np‰‰h‰n maailma-koordinaateissa
		float xDistance = targetLocation.getX() - location.getX();
		float zDistance = targetLocation.getZ() - location.getZ();
		float yDistance = targetLocation.getY() - location.getY();
		// booleanit ilmaisee ett‰ onko kyseisen akselin suuntainen liike valmis
		boolean xReady = false;
		boolean yReady = false;
		boolean zReady = false;
		float x; // x-akselin suuntainen liike t‰m‰n syklin aikana
		float y; // y-akselin suuntainen liike t‰m‰n syklin aikana
		float z; // z-akselin suuntainen liike t‰m‰n syklin aikana
		// siirryt‰‰n stepin verran oikeaan suuntaan jos matkaa on yli stepin verran
		// muuten siirryt‰‰n targetLocationin x koordinaattiit
		if (xDistance > step ) {
			x = step;
		} else if ((-1 * xDistance) > step) {
			x = -1 * step;
		} else {
			xReady = true;
			x = xDistance;
		}
		
		if (zDistance > step ) {
			z = step;
		} else if ((-1 * zDistance) > step) {
			z = -1 * step;
		} else {
			zReady = true;
			z = zDistance;
		}

		if (yDistance > step ) {
			y = step;
		} else if ((-1 * yDistance) > step) {
			y = -1 * step;
		} else {
			yReady = true;
			y = yDistance;
		}
		
		// siirret‰‰n mastossa kiinni oleva zArm, joka liikkuu siis z-suuntaan
		// 0.5f siit‰ syyst‰ ett‰ robotti ulottuu paremmin (xArm liikuu zArmia pitkin)
		Vector3f v = new Vector3f(0, 0, 0.5f*z);
		zArmGeom.setLocalTranslation(zArmGeom.getLocalTranslation().add(v));
		// xArm on zArmin varassa mink‰ lis‰ksi se liikkuu sit‰ pitkin, joten nyt ei
		// k‰ytet‰ 0.5f kerrointa kuten ‰sken
		Vector3f v1 = new Vector3f(0, 0, z);
		xArmGeom.setLocalTranslation(xArmGeom.getLocalTranslation().add(v1));
		// yArm liikkuu xArm Pitkin x suuntaan ja tekee myˆs y-suuntaisen liikkeen,
		// mink‰ lis‰ksi zArmin liike siirt‰‰ myˆs yArmia
		Vector3f v2 = new Vector3f(x, y, z);
		yArmGeom.setLocalTranslation(yArmGeom.getLocalTranslation().add(v2));
		// nodetoolTip paikaksi on m‰‰ritelty yArm alapinta, mutta nodetoolTipin parent
		// noodi ei liiku, joten nodetoolTip pit‰‰ siirt‰‰ kuten yArm
		// samalla liikkuu nodetoolTippiin liitetty tooltipin geometria
		tooltipNode.setLocalTranslation(tooltipNode.getLocalTranslation().add(v2));
		if((yReady && xReady) && zReady) {
			return false; //i.e. not moving anymore
		} else {
			return true;
		}
	} 


}
