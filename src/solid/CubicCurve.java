package solid;

import transform.Col;
import transform.Mat4;
import transform.Point3D;
import transform.Cubic;

public class CubicCurve extends Solid{
    private final Point3D p1, p2, p3, p4;
    private final int segments;

    public CubicCurve(Mat4 baseMat, Point3D p1, Point3D p2, Point3D p3, Point3D p4, int segments, Col color) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
        this.p4 = p4;
        this.segments = segments;
        rebuild(baseMat, color);
    }

    public void rebuild(Mat4 baseMat, Col color) {
        vertexBuffer.clear();
        indexBuffer.clear();

        Cubic cubic;
        if (baseMat == Cubic.FERGUSON){
            cubic = new Cubic(baseMat, p1, p4, diff(p1, p2, 1.5), diff(p3, p4, 1.5));
        } else {
            cubic = new Cubic(baseMat, p1, p2, p3, p4);
        }

        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            vertexBuffer.add(cubic.compute(t));
        }
        for (int i = 0; i < segments; i++) {
            indexBuffer.add(i);
            indexBuffer.add(i + 1);
        }
        this.color = color;
    }

    private Point3D diff(Point3D a, Point3D b, double k){
        return new Point3D((b.getX() - a.getX()) * k, (b.getY() - a.getY()) * k, (b.getZ() - a.getZ()) * k);
    }

}
