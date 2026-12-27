package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transform.Mat4;
import transform.Point3D;
import transform.Vec3D;

import java.util.List;

public class Renderer {
    private int width;
    private int height;
    private LineRasterizer lineRasterizer;

    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    public void render(Solid solid) {
        lineRasterizer.setColor(solid.getColor());

        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        List<Integer> indices = solid.getIndexBuffer();
        List<Point3D> vertices = solid.getVertexBuffer();

        for (int i = 0; i < indices.size() - 1; i += 2){
            Point3D pointA = vertices.get(indices.get(i)).mul(mvp);
            Point3D pointB = vertices.get(indices.get(i + 1)).mul(mvp);

            if (!isInside(pointA) || !isInside(pointB)) continue;

            Vec3D vecA = pointA.mul(1 / pointA.getW()).ignoreW();
            Vec3D vecB = pointB.mul( 1 / pointB.getW()).ignoreW();

            vecA = transformToWindow(vecA);
            vecB = transformToWindow(vecB);

            lineRasterizer.rasterize(
                    (int) Math.round(vecA.getX()),
                    (int) Math.round(vecA.getY()),
                    (int) Math.round(vecB.getX()),
                    (int) Math.round(vecB.getY())
            );
        }
    }

    public Vec3D transformToWindow(Vec3D vec) {
        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    private boolean isInside(Point3D point) {
        double w = point.getW();
        return w > 0 && -w <= point.getX() && point.getX() <= w
                && -w <= point.getY() && point.getY() <= w
                && 0 <= point.getZ() && point.getZ() <= w;
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
