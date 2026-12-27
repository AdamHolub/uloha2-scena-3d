package solid;

import transform.Col;
import transform.Point3D;

public class Cone extends Solid {
    public Cone(){
        int segment = 20;
        double radius = 0.1;
        double height = 0.2;

        for (int i = 0; i < segment; i++){
            double angle = 2 * Math.PI * i / segment;

            double x = 0.9 + radius * Math.cos(angle);
            double y = 0.5 + radius * Math.sin(angle);

            vertexBuffer.add(new Point3D(x, y, 0));
        }

        int top = vertexBuffer.size();
        vertexBuffer.add(new Point3D(0.9, 0.5, height));

        for (int i = 0; i < segment; i++){
            int next = (i + 1) % segment;

            indexBuffer.add(i);
            indexBuffer.add(next);

            indexBuffer.add(i);
            indexBuffer.add(top);
        }
        color = new Col(0x770077);
    }
}
