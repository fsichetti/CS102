package geo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Given, complete: a city, and the geometry of the Earth.
//
// A city is placed in 3 dimensions, on a sphere of radius EARTH_RADIUS_KM centered at (0, 0, 0):
// see toPoint. Then the straight-line distance between two cities, through the Earth, grows with
// their distance along the surface: the closest city in one sense is the closest in the other.
// surfaceKm and chordKm convert between the two distances.
public class City {

    public static final double EARTH_RADIUS_KM = 6371.0;

    public final String name;
    public final String country;
    public final int population;
    public final double latitude;           // degrees, -90 (south pole) to 90 (north pole)
    public final double longitude;          // degrees, -180 to 180, positive east of Greenwich
    public final Point3d point;             // in km: toPoint(latitude, longitude)

    public City(String name, String country, int population, double latitude, double longitude) {
        this.name = name;
        this.country = country;
        this.population = population;
        this.latitude = latitude;
        this.longitude = longitude;
        this.point = toPoint(latitude, longitude);
    }

    // The point on the sphere at that latitude and longitude, in 3 dimensions, in km: the x axis
    // goes through latitude 0, longitude 0; the y axis through latitude 0, longitude 90; the z axis
    // through the north pole.
    public static Point3d toPoint(double latitude, double longitude) {
        double lat = Math.toRadians(latitude), lon = Math.toRadians(longitude);
        return new Point3d(EARTH_RADIUS_KM * Math.cos(lat) * Math.cos(lon),
                EARTH_RADIUS_KM * Math.cos(lat) * Math.sin(lon),
                EARTH_RADIUS_KM * Math.sin(lat));
    }

    // The distance along the surface of two points of the sphere, from their straight-line distance.
    public static double surfaceKm(double straightKm) {
        double half = Math.min(1, straightKm / (2 * EARTH_RADIUS_KM));
        return 2 * EARTH_RADIUS_KM * Math.asin(half);
    }

    // The straight-line distance of two points of the sphere, from their distance along the surface.
    // The farthest two points can be is half the Earth around: longer distances give the diameter.
    public static double chordKm(double surfaceKm) {
        double angle = Math.min(Math.PI, surfaceKm / EARTH_RADIUS_KM);
        return 2 * EARTH_RADIUS_KM * Math.sin(angle / 2);
    }

    // The distance along the surface between this city and other, in km.
    public double distanceKm(City other) { return surfaceKm(point.distance(other.point)); }

    // The cities of file: one per line, tab-separated: name, country, population, latitude, longitude.
    public static List<City> load(Path file) throws IOException {
        List<City> cities = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            String[] f = line.split("\t");
            cities.add(new City(f[0], f[1], Integer.parseInt(f[2]), Double.parseDouble(f[3]), Double.parseDouble(f[4])));
        }
        return cities;
    }

    // Rome, Italy
    @Override
    public String toString() { return name + ", " + country; }
}
