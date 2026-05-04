package com.finder.match.service;

public final class GeoUtils {

    private static final double EARTH_KM = 6371.0;

    private GeoUtils() {}

    /** Расстояние по сфере (км); если нет полных координат — -1. */
    public static double distanceKm(
            double lat1, double lon1, double lat2, double lon2) {
        if (Double.isNaN(lat1) || Double.isNaN(lon1) || Double.isNaN(lat2) || Double.isNaN(lon2)) {
            return -1;
        }
        double p = Math.PI / 180.0;
        double a =
                0.5
                        - Math.cos((lat2 - lat1) * p) / 2
                        + Math.cos(lat1 * p) * Math.cos(lat2 * p) * (1 - Math.cos((lon2 - lon1) * p)) / 2;
        return 2 * EARTH_KM * Math.asin(Math.sqrt(Math.min(1, a)));
    }
}
