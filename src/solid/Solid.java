package solid;

import transform.Col;
import transform.Mat4;
import transform.Mat4Identity;
import transform.Point3D;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vertexBuffer = new ArrayList<>();
    protected List<Integer> indexBuffer = new ArrayList<>();

    protected Mat4 model = new Mat4Identity();
    protected Col color = new Col(0xffffff);
    protected boolean selected = false;

    public List<Point3D> getVertexBuffer() {
        return vertexBuffer;
    }

    public List<Integer> getIndexBuffer() {
        return indexBuffer;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public Col getColor() {
        return selected ? new Col(0xffff00) : color;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public Point3D getCenter() {
        double x = 0, y = 0, z = 0;
        for (Point3D p : vertexBuffer) {
            x += p.getX();
            y += p.getY();
            z += p.getZ();
        }
        int n = vertexBuffer.size();
        return new Point3D(x / n, y / n, z / n).mul(model);
    }
}
