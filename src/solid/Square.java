package solid;

import transform.Col;
import transform.Point3D;

public class Square extends Solid {
    public Square() {
        vertexBuffer.add(new Point3D(0.0, 0.4, 0.0));     // v0
        vertexBuffer.add(new Point3D(0.2, 0.4, 0.0));     // v1
        vertexBuffer.add(new Point3D(0.0, 0.6, 0.0));     // v2
        vertexBuffer.add(new Point3D(0.2, 0.6, 0.0));     // v3
        vertexBuffer.add(new Point3D(0.0, 0.4, 0.2));     // v4
        vertexBuffer.add(new Point3D(0.2, 0.4, 0.2));     // v5
        vertexBuffer.add(new Point3D(0.0, 0.6, 0.2));     // v6
        vertexBuffer.add(new Point3D(0.2, 0.6, 0.2));     // v7


        indexBuffer.add(0);
        indexBuffer.add(1);

        indexBuffer.add(0);
        indexBuffer.add(4);

        indexBuffer.add(0);
        indexBuffer.add(2);

        indexBuffer.add(1);
        indexBuffer.add(3);

        indexBuffer.add(1);
        indexBuffer.add(5);

        indexBuffer.add(2);
        indexBuffer.add(6);

        indexBuffer.add(3);
        indexBuffer.add(2);

        indexBuffer.add(3);
        indexBuffer.add(7);

        indexBuffer.add(4);
        indexBuffer.add(6);

        indexBuffer.add(4);
        indexBuffer.add(5);

        indexBuffer.add(5);
        indexBuffer.add(7);

        indexBuffer.add(6);
        indexBuffer.add(7);

        color = new Col(0xf09f9f);
    }
}
