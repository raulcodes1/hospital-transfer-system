package com.example.hospitaltransfersystem.datastructure;

import com.example.hospitaltransfersystem.model.Patient;
import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.List;

/**
 * Öncelikli transfer kuyruğu.
 *
 * Veri yapısı: Min-Heap (PriorityQueue)
 *   → En yüksek öncelikli hasta en önce çıkar
 *   → Karşılaştırma: calculatePriorityScore() — büyük skor = daha acil
 *   → Ekleme: O(log N)
 *   → En acil hastayı alma: O(log N)
 *   → Gözetleme (peek): O(1)
 *
 * NOT: Java'nın PriorityQueue min-heap'tir.
 *      Biz yüksek skoru önce almak istediğimiz için
 *      compareTo'yu ters sırada yazıyoruz (b - a).
 */
public class PriorityTransferQueue {

    // Min-heap — Comparator ile büyük skor önce gelir
    private final PriorityQueue<Patient> queue;

    public PriorityTransferQueue() {
        // Büyük öncelik skoru → önce işlem görür
        this.queue = new PriorityQueue<>(
                (a, b) -> Integer.compare(
                        b.calculatePriorityScore(),  // b önce = büyük skor önce
                        a.calculatePriorityScore()
                )
        );
    }

    /** Yeni hasta kuyruğa ekle. O(log N) */
    public void enqueue(Patient patient) {
        queue.offer(patient);
    }

    /** En acil hastayı kuyruktan çıkar. O(log N) */
    public Patient dequeue() {
        return queue.poll();
    }

    /** En acil hastayı çıkarmadan göster. O(1) */
    public Patient peek() {
        return queue.peek();
    }

    /** Kuyruktaki tüm hastaları öncelik sırasında listele (kopya). */
    public List<Patient> peekAll() {
        List<Patient> sorted = new ArrayList<>(queue);
        sorted.sort((a, b) -> Integer.compare(
                b.calculatePriorityScore(),
                a.calculatePriorityScore()
        ));
        return sorted;
    }

    public void remove(Patient patient) {
        queue.remove(patient);
    }

    public boolean isEmpty()  { return queue.isEmpty(); }
    public int size()         { return queue.size(); }

    @Override
    public String toString() {
        return "Transfer kuyruğu: " + queue.size() + " hasta bekliyor";
    }
}

