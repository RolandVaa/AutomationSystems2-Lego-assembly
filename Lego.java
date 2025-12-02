package mygame;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;

public class Lego {
	Node node = new Node();
	Geometry geom;
	Box box;
	String legoColor;
	Vector3f location;
 	
	public Lego(AssetManager assetManager, String color) {
		legoColor = color;
		box = new Box(0.8f, 0.2f, 0.4f); 
		geom = new Geometry("Box", box);
		node.attachChild(geom);
		
			
		Material mat = new Material(assetManager,
				"Common/MatDefs/Light/Lighting.j3md");
		mat.setBoolean("UseMaterialColors",true);
	 	ColorRGBA c;
		if (color == "blue") {
			c = ColorRGBA.Blue;
		} else if (color == "pink") {
			c = ColorRGBA.Pink;
		} else if (color == "yellow") {
			c = ColorRGBA.Yellow;
		} else if (color == "green") {
			c = ColorRGBA.Green;
		} else if (color == "red") {
			c = ColorRGBA.Red;
		} else {
			c = ColorRGBA.DarkGray;
		}
		
		mat.setColor("Diffuse",c);
		geom.setMaterial(mat);
		
		for (int i = 1; i <= 4; i++) {
			for (int j = 0; j <= 1; j++) {
				Cylinder cyl = new Cylinder(20, 20, 0.1f, 0.1f, true);
				Geometry g = new Geometry("C", cyl);
				g.rotate(FastMath.HALF_PI, 0, 0);
				g.setLocalTranslation( 1.0f - i*0.4f, 0.2f, (j*(-2) + 1) * 0.2f);
				g.setMaterial(mat);
				node.attachChild(g);
			}
		}
			
	}
	
} 