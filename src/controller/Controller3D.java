package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.Panel;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;

    private Renderer renderer;
    private Solid axisX, axisY, axisZ, square, cone;
    private CubicCurve curve;
    private int curveType = 0;
    private boolean perspective = true;
    private double orthoWidth = 3.5;
    private int mouseX, mouseY;
    private Solid helix;

    private final String[] curveNames = {"Bézier", "Ferguson", "Coons"};
    private final List<Solid> solids = new ArrayList<>();
    private int selected = 0;

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerGraphics(panel.getRaster());

        this.camera = new Camera()
                .withPosition(new Vec3D(0.5, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-22))
                .withFirstPerson(true);

        this.proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        square = new Square();
        cone = new Cone();
        curve = new CubicCurve(
                Cubic.BEZIER,
                new Point3D(0.0, 0.4, 0.0),
                new Point3D(-0.1, 0.3, 0.7),
                new Point3D(0.4, 0.9, 0.7),
                new Point3D(0.2, 0.6, 0.2),
                50,
                new Col(0x00ffff)
        );

        helix = new ParametricCurve();

        solids.add(square);
        solids.add(cone);
        solids.add(curve);
        solids.add(helix);

        placeOnGround(square, 1.5, 0.3);
        placeOnGround(cone, 1.5, 0.4);

        curve.setModel(square.getModel());
        solids.get(selected).setSelected(true);

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.setFocusTraversalKeysEnabled(false);
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleSolidKeys(e);
                if(e.getKeyCode() == KeyEvent.VK_W) {
                    camera = camera.forward(0.5);
                }
                if(e.getKeyCode() == KeyEvent.VK_A) {
                    camera = camera.left(0.5);
                }
                if(e.getKeyCode() == KeyEvent.VK_S) {
                    camera = camera.backward(0.5);
                }
                if(e.getKeyCode() == KeyEvent.VK_D) {
                    camera = camera.right(0.5);
                }
                if(e.getKeyCode() == KeyEvent.VK_Q){
                    camera = camera.addAzimuth(Math.toRadians(5));
                }
                if(e.getKeyCode() == KeyEvent.VK_E){
                    camera = camera.addAzimuth(Math.toRadians(-5));
                }
                if(e.getKeyCode() == KeyEvent.VK_SHIFT){
                    camera = camera.up(0.1);
                }
                if(e.getKeyCode() == KeyEvent.VK_CONTROL){
                    camera = camera.down(0.1);
                }
                renderer.setView(camera.getViewMatrix());

                drawScene();
            }
        });
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                panel.requestFocusInWindow();
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                double sensitivity = 0.005;
                double dx = e.getX() - mouseX;
                double dy = e.getY() - mouseY;

                camera = camera.addAzimuth(-dx * sensitivity).addZenith(-dy * sensitivity);
            mouseX = e.getX();
            mouseY = e.getY();

            renderer.setView(camera.getViewMatrix());
            drawScene();
            }
        });
        panel.addMouseWheelListener(e -> {
            if (!perspective) {
                orthoWidth *= e.getWheelRotation() > 0 ? 1.1 : 1 / 1.1;
                updateProjection();
                drawScene();
            }
        });
        updateTitle();
    }

    private void placeOnGround(Solid s, double scale, double dx) {
        Point3D c = s.getCenter();
        Mat4 m = new Mat4Transl(-c.getX(), -c.getY(), 0)
                .mul(new Mat4Scale(scale))
                .mul(new Mat4Transl(c.getX() + dx, c.getY(), 0));
        s.setModel(s.getModel().mul(m));
    }

    private void translateSelected(double dx, double dy, double dz){
        Solid s = solids.get(selected);
        s.setModel(s.getModel().mul(new Mat4Transl(dx, dy, dz)));
    }

    private void transformAroundCenter(Mat4 transform) {
        Solid s = solids.get(selected);
        Point3D c = s.getCenter();
        Mat4 m = new Mat4Transl(-c.getX(), -c.getY(), -c.getZ())
                .mul(transform)
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ()));
        s.setModel(s.getModel().mul(m));
    }

    private void updateProjection() {
        double aspect = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();

        if (perspective) {
            proj = new Mat4PerspRH(Math.toRadians(90), aspect, 0.1, 100);
        } else {
            proj = new Mat4OrthoRH(orthoWidth, orthoWidth * aspect, 0.1, 100);
        }
        renderer.setProj(proj);
    }

    private void switchProjection() {
        perspective = !perspective;
        updateProjection();
        System.out.println("Projekce: " + (perspective ? "Perspectivni" : "pravoúhlá"));
    }

    private void switchCurve(){
        curveType = (curveType + 1) % 3;
        switch(curveType){
            case 0 -> curve.rebuild(Cubic.BEZIER, new Col(0x00ffff));
            case 1 -> curve.rebuild(Cubic.FERGUSON, new Col(0xffa500));
            case 2 -> curve.rebuild(Cubic.COONS, new Col(0xff00ff));
        }
        System.out.println("Kubika: " + curveNames[curveType]);
    }

    private String solidName(Solid s){
        if (s == square) return "Krychle";
        if (s == cone) return "Kužel";
        if (s == curve) return "Kubika";
        if (s == helix) return "Kuželová spirála";
        return s.getClass().getSimpleName();
    }

    private void updateTitle() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(panel);
        if (w instanceof Frame) {
            ((java.awt.Frame) w).setTitle(
                    "Aktivní těleso: " + solidName(solids.get(selected))
                    + " | Projekce: " + (perspective ? "perspektivní" : "pravoúhlá")
                    + " | Kubika: " + curveNames[curveType]);
        }
    }

    private void handleSolidKeys(KeyEvent e){
        double step = 0.05;
        double rot = Math.toRadians(e.isShiftDown() ? -10 : 10);

        switch(e.getKeyCode()) {
            case KeyEvent.VK_TAB-> {
                solids.get(selected).setSelected(false);
                selected = (selected + 1) % solids.size();
                solids.get(selected).setSelected(true);
                System.out.println("Aktivni objekt: " + solids.get(selected).getClass().getSimpleName());
            }
            case KeyEvent.VK_LEFT -> translateSelected(-step, 0, 0);
            case KeyEvent.VK_RIGHT -> translateSelected(step, 0, 0);
            case KeyEvent.VK_UP -> translateSelected(0, step, 0);
            case KeyEvent.VK_DOWN -> translateSelected(0, -step, 0);
            case KeyEvent.VK_PAGE_UP -> translateSelected(0, 0, step);
            case KeyEvent.VK_PAGE_DOWN -> translateSelected(0, 0, -step);
            case KeyEvent.VK_X -> transformAroundCenter(new Mat4RotX(rot));
            case KeyEvent.VK_Y -> transformAroundCenter(new Mat4RotY(rot));
            case KeyEvent.VK_Z -> transformAroundCenter(new Mat4RotZ(rot));

            case KeyEvent.VK_R, KeyEvent.VK_ADD -> transformAroundCenter(new Mat4Scale(1.1));
            case KeyEvent.VK_F, KeyEvent.VK_SUBTRACT -> transformAroundCenter(new Mat4Scale(1 / 1.1));
            case KeyEvent.VK_C -> switchCurve();
            case KeyEvent.VK_P -> switchProjection();
        }
    }

    private void drawScene() {
        panel.getRaster().clear();

        renderer.render(square);
        renderer.render(cone);
        renderer.render(curve);
        renderer.render(helix);

        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        updateTitle();
        panel.repaint();
    }
}
