package geo;

// Given, complete: a point in 3 dimensions. Immutable.
public final class Point3d {

    public final double x, y, z;

    public Point3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    // Coordinate number axis: x for 0, y for 1, z for 2.
    // IllegalArgumentException for any other axis.
    public double coord(int axis) {
        switch (axis) {
            case 0: return x;
            case 1: return y;
            case 2: return z;
            default: throw new IllegalArgumentException("no axis " + axis);
        }
    }

    // The straight-line (Euclidean) distance to other.
    public double distance(Point3d other) {
        double dx = x - other.x, dy = y - other.y, dz = z - other.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point3d)) return false;
        Point3d p = (Point3d) o;
        return x == p.x && y == p.y && z == p.z;
    }

    @Override
    public int hashCode() { return Double.hashCode(x) * 961 + Double.hashCode(y) * 31 + Double.hashCode(z); }

    // (2.0, 3.0, 0.0)
    @Override
    public String toString() { return "(" + x + ", " + y + ", " + z + ")"; }
}
