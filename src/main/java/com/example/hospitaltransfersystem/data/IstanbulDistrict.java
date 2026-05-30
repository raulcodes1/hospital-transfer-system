package com.example.hospitaltransfersystem.data;

/**
 * İstanbul ilçeleri ve yaklaşık merkez koordinatları (hasta evi konumu için).
 */
public enum IstanbulDistrict {
    KADIKOY("Kadıköy", 40.9927, 29.0277),
    BESIKTAS("Beşiktaş", 41.0422, 29.0083),
    SISLI("Şişli", 41.0602, 28.9877),
    USKUDAR("Üsküdar", 41.0254, 29.0175),
    FATIH("Fatih", 41.0182, 28.9450),
    BAKIRKOY("Bakırköy", 40.9780, 28.8775),
    MALTEPE("Maltepe", 40.9357, 29.1550),
    BEYOGLU("Beyoğlu", 41.0370, 28.9850),
    ATASEHIR("Ataşehir", 40.9923, 29.1244),
    BAGCILAR("Bağcılar", 41.0395, 28.8567),
    UMRANIYE("Ümraniye", 41.0165, 29.1218),
    KARTAL("Kartal", 40.9050, 29.1895),
    ESENYURT("Esenyurt", 41.0340, 28.6850),
    PENDIK("Pendik", 40.8770, 29.2330),
    BASAKSEHIR("Başakşehir", 41.0921, 28.8024);

    private final String label;
    private final double latitude;
    private final double longitude;

    IstanbulDistrict(String label, double latitude, double longitude) {
        this.label = label;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getLabel() { return label; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() { return label; }
}
