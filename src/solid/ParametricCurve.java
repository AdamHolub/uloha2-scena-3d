package solid;

import transform.Col;
import transform.Point3D;

import java.awt.*;

public class ParametricCurve extends Solid{
    public ParametricCurve() {
        int segments = 200;
        double turns = 4 * Math.PI;

        for (int i = 0; i <= segments; i++) {
            double t = turns * i / segments;

            double x = -0.6 + 0.03 * t * Math.cos(t);
            double y = 0.5 + 0.03 * t * Math.sin(t);
            double z = 0.05 * t;

            vertexBuffer.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            indexBuffer.add(i);
            indexBuffer.add(i + 1);
        }
        color = new Col(0xff6600);
    }
}
