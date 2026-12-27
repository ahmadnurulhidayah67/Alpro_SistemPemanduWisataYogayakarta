import java.util.*;

class PemanduWisata {

    // ===================== STRUKTUR DATA =====================
    static class Wisata {
        int id; String nama; String area; long tiket; int durasi; int skor;
        Wisata(int id, String nama, String area, long tiket, int durasi, int skor) {
            this.id = id; this.nama = nama; this.area = area;
            this.tiket = tiket; this.durasi = durasi; this.skor = skor;
        }
        public String toString() {
            return String.format("| %-4d | %-22s | %-12s | %8d | %6d | %5.1f |",
                    id, nama, area, tiket, durasi, skor / 10.0);
        }
    }

    static class NodeBST {
        Wisata data; NodeBST kiri, kanan;
        NodeBST(Wisata w) { data = w; }
    }

    static class NodeHuffman implements Comparable<NodeHuffman> {
        char karakter; int frekuensi, urutan; NodeHuffman kiri, kanan;
        NodeHuffman(char c, int f, int u) { karakter = c; frekuensi = f; urutan = u; }
        boolean daun() { return kiri == null && kanan == null; }
        public int compareTo(NodeHuffman o) {
            return frekuensi != o.frekuensi ? frekuensi - o.frekuensi : urutan - o.urutan;
        }
    }

    static final Scanner in = new Scanner(System.in);
    static final ArrayList<Wisata> daftar = new ArrayList<>();
    static NodeBST akar = null;

    // Graph: 0 adalah titik awal (Stasiun Tugu)
    static final String[] LOKASI = {"Stasiun Tugu", "Malioboro", "Keraton", "Prambanan",
            "Borobudur", "Parangtritis", "Kaliurang", "Gunungkidul"};
    static final int[][] JARAK = new int[LOKASI.length][LOKASI.length];

    // ===================== DATA DUMMY =====================
    static void isiData() {
        Object[][] d = {
            {210, "Candi Prambanan", "Prambanan", 50000, 3, 92},
            {205, "Candi Borobudur", "Borobudur", 50000, 3, 95},
            {220, "Keraton Yogyakarta", "Keraton", 15000, 2, 85},
            {202, "Jalan Malioboro", "Malioboro", 0, 2, 90},
            {214, "Pantai Parangtritis", "Parangtritis", 10000, 3, 88},
            {208, "Tebing Breksi", "Prambanan", 10000, 1, 80},
            {216, "Taman Sari", "Keraton", 15000, 2, 84},
            {204, "Benteng Vredeburg", "Malioboro", 3000, 2, 78},
            {212, "Museum Sonobudoyo", "Malioboro", 10000, 2, 76},
            {218, "Pasar Beringharjo", "Malioboro", 0, 1, 79},
            {206, "Kaliurang Park", "Kaliurang", 15000, 2, 74},
            {222, "Tlogo Putri", "Kaliurang", 10000, 1, 77},
            {209, "Museum Ullen Sentalu", "Kaliurang", 60000, 2, 86},
            {215, "Lava Tour Merapi", "Kaliurang", 350000, 4, 93},
            {203, "Pantai Indrayanti", "Gunungkidul", 15000, 3, 87},
            {211, "Goa Pindul", "Gunungkidul", 50000, 3, 89},
            {217, "Hutan Pinus Mangunan", "Gunungkidul", 10000, 2, 83},
            {207, "Heha Sky View", "Gunungkidul", 20000, 2, 82},
            {213, "Gumuk Pasir", "Parangtritis", 15000, 2, 75},
            {219, "Candi Ratu Boko", "Prambanan", 40000, 2, 88},
            {221, "Puncak Becici", "Gunungkidul", 10000, 1, 81},
            {201, "Museum Affandi", "Keraton", 25000, 2, 73},
            {223, "Candi Mendut", "Borobudur", 5000, 1, 72},
            {224, "Punthuk Setumbu", "Borobudur", 30000, 2, 91}
        };
        for (Object[] r : d) {
            Wisata w = new Wisata((int) r[0], (String) r[1], (String) r[2],
                    (int) r[3], (int) r[4], (int) r[5]);
            daftar.add(w);
            akar = sisip(akar, w);
        }
    }

    static void isiGraph() {
        tambahJalan(0, 1, 1); tambahJalan(0, 2, 3); tambahJalan(1, 2, 2);
        tambahJalan(0, 3, 17); tambahJalan(0, 4, 42); tambahJalan(2, 5, 27);
        tambahJalan(1, 6, 24); tambahJalan(3, 7, 30); tambahJalan(5, 7, 25);
        tambahJalan(3, 6, 28); tambahJalan(4, 6, 40);
    }

    static void tambahJalan(int a, int b, int km) { JARAK[a][b] = km; JARAK[b][a] = km; }

    // ===================== TAMPIL DATA =====================
    static void tampil(List<Wisata> list) {
        String garis = "+------+------------------------+--------------+----------+--------+-------+";
        System.out.println(garis);
        System.out.println("| ID   | Nama Wisata            | Area         | Tiket Rp | Jam    | Skor  |");
        System.out.println(garis);
        for (Wisata w : list) System.out.println(w);
        System.out.println(garis);
    }

    // ===================== SORTING =====================
    static void bubbleSortNama(Wisata[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean tukar = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j].nama.compareToIgnoreCase(a[j + 1].nama) > 0) {
                    Wisata t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    tukar = true;
                }
            }
            if (!tukar) break;
        }
    }

    static void quickSortTiket(Wisata[] a, int kiri, int kanan) {
        if (kiri >= kanan) return;
        long pivot = a[kanan].tiket;
        int i = kiri - 1;
        for (int j = kiri; j < kanan; j++) {
            if (a[j].tiket <= pivot) {
                i++;
                Wisata t = a[i]; a[i] = a[j]; a[j] = t;
            }
        }
        Wisata t = a[i + 1]; a[i + 1] = a[kanan]; a[kanan] = t;
        quickSortTiket(a, kiri, i);
        quickSortTiket(a, i + 2, kanan);
    }

    static void insertionSortId(Wisata[] a) {
        for (int i = 1; i < a.length; i++) {
            Wisata kunci = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].id > kunci.id) { a[j + 1] = a[j]; j--; }
            a[j + 1] = kunci;
        }
    }

    // ===================== SEARCHING =====================
    static List<Wisata> sequentialSearch(String kata) {
        List<Wisata> hasil = new ArrayList<>();
        for (Wisata w : daftar)
            if (w.nama.toLowerCase().contains(kata.toLowerCase())) hasil.add(w);
        return hasil;
    }

    static Wisata binarySearch(Wisata[] a, int id) {
        int kiri = 0, kanan = a.length - 1, langkah = 0;
        while (kiri <= kanan) {
            int tengah = (kiri + kanan) / 2;
            System.out.println("Langkah " + (++langkah) + ": periksa indeks " + tengah + " (ID " + a[tengah].id + ")");
            if (a[tengah].id == id) return a[tengah];
            if (a[tengah].id < id) kiri = tengah + 1;
            else kanan = tengah - 1;
        }
        return null;
    }

    // ===================== BINARY SEARCH TREE =====================
    static NodeBST sisip(NodeBST n, Wisata w) {
        if (n == null) return new NodeBST(w);
        if (w.id < n.data.id) n.kiri = sisip(n.kiri, w);
        else if (w.id > n.data.id) n.kanan = sisip(n.kanan, w);
        return n;
    }

    static NodeBST cariBST(int id) {
        NodeBST n = akar;
        StringBuilder jalur = new StringBuilder("Jalur pencarian:");
        while (n != null) {
            jalur.append(" ").append(n.data.id);
            if (id == n.data.id) break;
            n = id < n.data.id ? n.kiri : n.kanan;
        }
        System.out.println(jalur);
        return n;
    }

    static void inorder(NodeBST n, List<Wisata> hasil) {
        if (n == null) return;
        inorder(n.kiri, hasil);
        hasil.add(n.data);
        inorder(n.kanan, hasil);
    }

    static Wisata predecessor(int id) {
        NodeBST n = akar; Wisata calon = null;
        while (n != null) {
            if (n.data.id < id) { calon = n.data; n = n.kanan; }
            else n = n.kiri;
        }
        return calon;
    }

    static Wisata successor(int id) {
        NodeBST n = akar; Wisata calon = null;
        while (n != null) {
            if (n.data.id > id) { calon = n.data; n = n.kiri; }
            else n = n.kanan;
        }
        return calon;
    }

    // ===================== GREEDY (rasio skor/jam, tiap tempat dikunjungi sekali) =====================
    static void greedyItinerari(int jamTersedia) {
        Wisata[] a = daftar.toArray(new Wisata[0]);
        // urutkan rasio skor/durasi dari terbesar (selection sort)
        for (int i = 0; i < a.length - 1; i++) {
            int maks = i;
            for (int j = i + 1; j < a.length; j++)
                if ((double) a[j].skor / a[j].durasi > (double) a[maks].skor / a[maks].durasi) maks = j;
            Wisata t = a[i]; a[i] = a[maks]; a[maks] = t;
        }
        int totalJam = 0, totalSkor = 0; long totalTiket = 0;
        System.out.println("Tempat terpilih:");
        for (Wisata w : a) {
            if (totalJam + w.durasi <= jamTersedia) {
                totalJam += w.durasi;
                totalSkor += w.skor;
                totalTiket += w.tiket;
                System.out.printf("- %-22s %d jam, skor %.1f, tiket Rp%d, rasio %.1f/jam%n",
                        w.nama, w.durasi, w.skor / 10.0, w.tiket, (double) w.skor / w.durasi / 10.0);
            }
        }
        System.out.println("Total waktu : " + totalJam + " / " + jamTersedia + " jam");
        System.out.println("Total skor  : " + String.format("%.1f", totalSkor / 10.0));
        System.out.println("Total tiket : Rp" + totalTiket);
    }

    // ===================== HUFFMAN =====================
    static void buatKode(NodeHuffman n, String kode, Map<Character, String> peta) {
        if (n.daun()) { peta.put(n.karakter, kode.isEmpty() ? "0" : kode); return; }
        buatKode(n.kiri, kode + "0", peta);
        buatKode(n.kanan, kode + "1", peta);
    }

    static void cetakPohon(NodeHuffman n, String awalan, String label) {
        String isi = n.daun() ? "'" + n.karakter + "':" + n.frekuensi : "(" + n.frekuensi + ")";
        System.out.println(awalan + label + isi);
        if (!n.daun()) {
            cetakPohon(n.kiri, awalan + "    ", "0-");
            cetakPohon(n.kanan, awalan + "    ", "1-");
        }
    }

    static void huffman(String teks) {
        if (teks.isEmpty()) { System.out.println("Teks kosong."); return; }
        Map<Character, Integer> frek = new TreeMap<>();
        for (char c : teks.toCharArray()) frek.merge(c, 1, Integer::sum);
        PriorityQueue<NodeHuffman> antrean = new PriorityQueue<>();
        int urutan = 0;
        for (Map.Entry<Character, Integer> e : frek.entrySet())
            antrean.add(new NodeHuffman(e.getKey(), e.getValue(), urutan++));
        while (antrean.size() > 1) {
            NodeHuffman x = antrean.poll(), y = antrean.poll();
            NodeHuffman induk = new NodeHuffman('\0', x.frekuensi + y.frekuensi, urutan++);
            induk.kiri = x; induk.kanan = y;
            antrean.add(induk);
        }
        NodeHuffman puncak = antrean.poll();
        Map<Character, String> kode = new TreeMap<>();
        buatKode(puncak, "", kode);
        System.out.println("Pohon Huffman:");
        cetakPohon(puncak, "", "");
        System.out.println("Tabel kode:");
        for (char c : kode.keySet())
            System.out.println("  '" + c + "'  frek=" + frek.get(c) + "  kode=" + kode.get(c));
        StringBuilder hasil = new StringBuilder();
        for (char c : teks.toCharArray()) hasil.append(kode.get(c));
        System.out.println("Hasil encoding : " + hasil);
        System.out.println("Ukuran asli    : " + teks.length() * 8 + " bit");
        System.out.println("Ukuran Huffman : " + hasil.length() + " bit");
        System.out.printf("Penghematan    : %.2f%%%n", 100.0 - 100.0 * hasil.length() / (teks.length() * 8));
    }

    // ===================== GRAPH (Dijkstra) =====================
    static void dijkstra(int tujuan) {
        int n = LOKASI.length;
        int[] jarak = new int[n], asal = new int[n];
        boolean[] selesai = new boolean[n];
        Arrays.fill(jarak, Integer.MAX_VALUE);
        Arrays.fill(asal, -1);
        jarak[0] = 0;
        for (int i = 0; i < n; i++) {
            int u = -1;
            for (int v = 0; v < n; v++)
                if (!selesai[v] && (u == -1 || jarak[v] < jarak[u])) u = v;
            if (jarak[u] == Integer.MAX_VALUE) break;
            selesai[u] = true;
            for (int v = 0; v < n; v++) {
                if (JARAK[u][v] > 0 && jarak[u] + JARAK[u][v] < jarak[v]) {
                    jarak[v] = jarak[u] + JARAK[u][v];
                    asal[v] = u;
                }
            }
        }
        String rute = LOKASI[tujuan];
        for (int v = asal[tujuan]; v != -1; v = asal[v]) rute = LOKASI[v] + " -> " + rute;
        System.out.println("Rute terpendek : " + rute);
        System.out.println("Total jarak    : " + jarak[tujuan] + " km");
    }

    // ===================== INPUT & MENU =====================
    static String bacaTeks(String pesan) {
        System.out.print(pesan);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    static int bacaAngka(String pesan) {
        while (true) {
            try { return Integer.parseInt(bacaTeks(pesan)); }
            catch (NumberFormatException e) { System.out.println("Input harus berupa angka."); }
        }
    }

    static void menuSorting() {
        System.out.println("1. Bubble Sort (nama A-Z)\n2. Quick Sort (tiket termurah)\n3. Insertion Sort (ID)");
        int p = bacaAngka("Pilih: ");
        Wisata[] a = daftar.toArray(new Wisata[0]);
        if (p == 1) bubbleSortNama(a);
        else if (p == 2) quickSortTiket(a, 0, a.length - 1);
        else if (p == 3) insertionSortId(a);
        else { System.out.println("Pilihan tidak valid."); return; }
        tampil(Arrays.asList(a));
    }

    static void menuSearching() {
        System.out.println("1. Sequential Search (nama)\n2. Binary Search (ID)");
        int p = bacaAngka("Pilih: ");
        if (p == 1) {
            String kata = bacaTeks("Kata kunci nama: ");
            List<Wisata> h = sequentialSearch(kata);
            if (h.isEmpty()) System.out.println("Data tidak ditemukan.");
            else tampil(h);
        } else if (p == 2) {
            Wisata[] a = daftar.toArray(new Wisata[0]);
            insertionSortId(a);
            Wisata w = binarySearch(a, bacaAngka("ID wisata: "));
            if (w == null) System.out.println("Data tidak ditemukan.");
            else tampil(List.of(w));
        } else System.out.println("Pilihan tidak valid.");
    }

    static void menuBST() {
        System.out.println("1. Search\n2. Inorder\n3. Predecessor\n4. Successor");
        int p = bacaAngka("Pilih: ");
        if (p == 2) {
            List<Wisata> h = new ArrayList<>();
            inorder(akar, h);
            tampil(h);
            return;
        }
        if (p < 1 || p > 4) { System.out.println("Pilihan tidak valid."); return; }
        int id = bacaAngka("ID wisata: ");
        NodeBST n = cariBST(id);
        if (n == null) { System.out.println("Data tidak ditemukan."); return; }
        if (p == 1) tampil(List.of(n.data));
        else {
            Wisata w = p == 3 ? predecessor(id) : successor(id);
            String jenis = p == 3 ? "Predecessor" : "Successor";
            if (w == null) System.out.println(jenis + " dari ID " + id + " tidak ada.");
            else { System.out.println(jenis + " dari ID " + id + ":"); tampil(List.of(w)); }
        }
    }

    public static void main(String[] args) {
        isiData();
        isiGraph();
        while (true) {
            System.out.println("\n===== SISTEM PEMANDU WISATA YOGYAKARTA =====");
            System.out.println("1. Tampilkan Data Wisata");
            System.out.println("2. Sorting");
            System.out.println("3. Searching");
            System.out.println("4. Binary Search Tree");
            System.out.println("5. Greedy: Itinerari Wisata");
            System.out.println("6. Huffman Coding");
            System.out.println("7. Graph: Rute Perjalanan");
            System.out.println("0. Keluar");
            switch (bacaAngka("Pilih menu: ")) {
                case 1 -> tampil(daftar);
                case 2 -> menuSorting();
                case 3 -> menuSearching();
                case 4 -> menuBST();
                case 5 -> {
                    int k = bacaAngka("Waktu tersedia (jam): ");
                    if (k <= 0) System.out.println("Waktu harus lebih dari 0.");
                    else greedyItinerari(k);
                }
                case 6 -> huffman(bacaTeks("Teks yang di-encode (contoh: YOGYAKARTA): "));
                case 7 -> {
                    for (int i = 1; i < LOKASI.length; i++) System.out.println(i + ". " + LOKASI[i]);
                    int t = bacaAngka("Lokasi tujuan: ");
                    if (t < 1 || t >= LOKASI.length) System.out.println("Pilihan tidak valid.");
                    else dijkstra(t);
                }
                case 0 -> { System.out.println("Terima kasih."); return; }
                default -> System.out.println("Menu tidak tersedia.");
            }
        }
    }
}
