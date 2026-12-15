package android.graphics;

public class Path {
    final java.awt.geom.Path2D.Float path = new java.awt.geom.Path2D.Float();
    public enum FillType { WINDING, EVEN_ODD }
    public void setFillType(FillType t) { path.setWindingRule(t == FillType.EVEN_ODD ? java.awt.geom.Path2D.WIND_EVEN_ODD : java.awt.geom.Path2D.WIND_NON_ZERO); }
    public void reset() { int rule = path.getWindingRule(); path.reset(); path.setWindingRule(rule); }
    public void moveTo(float x, float y) { path.moveTo(x, y); }
    public void lineTo(float x, float y) { path.lineTo(x, y); }
    public void quadTo(float x1, float y1, float x2, float y2) { path.quadTo(x1, y1, x2, y2); }
    public void cubicTo(float x1, float y1, float x2, float y2, float x3, float y3) { path.curveTo(x1, y1, x2, y2, x3, y3); }
    public void close() { path.closePath(); }
}
