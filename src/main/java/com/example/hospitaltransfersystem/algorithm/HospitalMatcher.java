package com.example.hospitaltransfersystem.algorithm;


import com.example.hospitaltransfersystem.model.Hospital;
import com.example.hospitaltransfersystem.model.Patient;
import java.util.*;

/**
 * Multi-kriterli hastane seçim algoritması.
 *
 * Puanlama sistemi (toplam 100 üzerinden):
 *   Uzmanlık eşleşmesi : +40 puan  (en kritik faktör)
 *   Kapasite durumu    : +25 puan  (yatak müsaitliği oranı)
 *   Mesafe cezası      : -0.5/km   (uzaklık ceza puanı)
 *   Kan bankası uyumu  : +15 puan
 *   YBÜ gerekliyse     : +10 puan (CRITICAL hastalarda)
 *   Helipad bonusu     : +5  puan (çok uzak mesafede)
 *
 * Bu yöntem arkadaşının projesinden farklıdır:
 *   Sadece en yakın hastane değil, en UYGUN hastane seçilir.
 */
public class HospitalMatcher {

    private final DijkstraAlgorithm dijkstra;

    public HospitalMatcher(DijkstraAlgorithm dijkstra) {
        this.dijkstra = dijkstra;
    }

    /**
     * Verilen hasta için en uygun hedef hastaneyi seçer.
     *
     * @param patient         Transfer edilecek hasta
     * @param candidates      Aday hastane listesi (kaynak hariç)
     * @return En yüksek puan alan hastane, null ise uygun yok
     */
    public Hospital findBestHospital(Patient patient, List<Hospital> candidates) {
        // Önce Dijkstra çalıştır (kaynak hastaneden tüm mesafeler)
        dijkstra.compute(patient.getSourceHospital());

        Hospital best   = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Hospital h : candidates) {
            // Kaynakla aynıysa veya doluysa atla
            if (h.equals(patient.getSourceHospital())) continue;
            if (!h.hasCapacity()) continue;
            if (!dijkstra.isReachable(h)) continue;

            double score = calculateScore(patient, h);

            if (score > bestScore) {
                bestScore = score;
                best = h;
            }
        }

        return best;
    }

    /**
     * Tüm adayları skorlarıyla birlikte döndürür.
     * UI'da "alternatif hastaneler" listesi için kullanılır.
     */
    public List<Map.Entry<Hospital, Double>> rankHospitals(
            Patient patient, List<Hospital> candidates) {

        dijkstra.compute(patient.getSourceHospital());

        List<Map.Entry<Hospital, Double>> ranked = new ArrayList<>();

        for (Hospital h : candidates) {
            if (h.equals(patient.getSourceHospital())) continue;
            if (!dijkstra.isReachable(h)) continue;

            double score = calculateScore(patient, h);
            ranked.add(Map.entry(h, score));
        }

        ranked.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return ranked;
    }

    /**
     * Tek bir hastane için puanı hesaplar.
     * Her faktörün katkısı ayrı ayrı hesaplanır.
     */
    public double calculateScore(Patient patient, Hospital hospital) {
        double score = 0.0;

        // 1. Uzmanlık eşleşmesi — en önemli faktör (+40)
        if (hospital.hasSpecialty(patient.getRequiredSpecialty())) {
            score += 40.0;
        }

        // 2. Kapasite oranı — dolu hastane az puan alır (+0 ile +25 arası)
        if (hospital.getTotalBeds() > 0) {
            double capacityRatio = (double) hospital.getAvailableBeds()
                    / hospital.getTotalBeds();
            score += capacityRatio * 25.0;
        }

        // 3. Mesafe cezası — her km için -0.5 puan
        double distKm = dijkstra.distanceTo(hospital);
        score -= distKm * 0.5;

        // 4. Kan bankası uyumu (+15)
        if (hospital.acceptsBloodType(patient.getBloodType())) {
            score += 15.0;
        }

        // 5. YBÜ bonusu — CRITICAL hastalarda YBÜ şart (+10)
        if (patient.getUrgencyLevel().getPriority() == 1 && hospital.isHasICU()) {
            score += 10.0;
        }

        // 6. Helipad bonusu — çok uzak mesafede (+5)
        if (distKm > 20.0 && hospital.isHasHelipads()) {
            score += 5.0;
        }

        return score;
    }
}
