package grafo2;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Network Simplex — Alocação de recursos de combate a incêndios (Suzano).
 * Mesma estrutura do SSP (alg1): DBSCAN → grafo por tipo → relatório idêntico.
 *
 * @author G02
 * @version 1.0
 */
public class Main {

    private static final String ARQUIVO_RASTREADORES = "data/rastreadores.xlsx";
    private static final String ARQUIVO_FAZENDAS     = "data/Fazendas_MS_com_ID.xlsx";

    private static final double DBSCAN_EPSILON = 50.0; // km
    private static final int    DBSCAN_MIN_PTS = 1;

    private static final Map<String, Integer> DEMANDA_POR_TIPO = new LinkedHashMap<>();
    static {
        DEMANDA_POR_TIPO.put("Avião",             5);
        DEMANDA_POR_TIPO.put("Helicóptero",       2);
        DEMANDA_POR_TIPO.put("Brigadista Fixo",  10);
        DEMANDA_POR_TIPO.put("Brigadista Spot",   8);
        DEMANDA_POR_TIPO.put("Veículo Pipa Fixo", 3);
        DEMANDA_POR_TIPO.put("Veículo Pipa Spot", 3);
        DEMANDA_POR_TIPO.put("Veículo 4x2",       8);
        DEMANDA_POR_TIPO.put("Veículo Multi Uso", 4);
        DEMANDA_POR_TIPO.put("Veículo 4x4",      10);
    }

    // =========================================================================
    // main
    // =========================================================================

    public static void main(String[] args) {
        List<DadosRastreador> rastreadores = lerRastreadores(ARQUIVO_RASTREADORES);
        List<DadosUP>         ups          = lerUPs(ARQUIVO_FAZENDAS);

        if (rastreadores.isEmpty() || ups.isEmpty()) {
            System.out.println("Dados insuficientes para executar."); return;
        }

        System.out.println("Rastreadores: " + rastreadores.size() + " | UPs: " + ups.size());

        Map<String, List<DadosRastreador>> porTipo = agruparPorTipo(rastreadores);

        Map<Long, String> codsUP = new HashMap<>();
        ups.forEach(u -> codsUP.put(u.id, u.codigo));

        long t0 = System.currentTimeMillis();

        for (Map.Entry<String, Integer> entry : DEMANDA_POR_TIPO.entrySet()) {
            String tipo   = entry.getKey();
            int    demand = entry.getValue();

            List<DadosRastreador> rastrTipo = porTipo.get(tipo);
            if (rastrTipo == null || rastrTipo.isEmpty()) continue;

            List<Cluster> clusters = dbscan(rastrTipo, DBSCAN_EPSILON, DBSCAN_MIN_PTS);

            // Mapeia id do cluster → nome do representante (após DBSCAN)
            Map<Long, String> nomesR = new HashMap<>();
            for (Cluster c : clusters) {
                DadosRastreador rep = c.getRastreadorRepresentante();
                if (rep != null) nomesR.put(c.id, rep.nome);
            }

            System.out.println("\n--- Iniciando Alocação: " + tipo +
                               " (demanda por UP: " + demand +
                               ") | Clusters: " + clusters.size() + " ---");

            long t1 = System.currentTimeMillis();
            ResultadoNS resultado = new ResultadoNS();

            for (DadosUP up : ups) {
                Grafo g = construirGrafo(clusters, up, tipo, demand);
                if (g == null) continue;

                ResultadoNetworkSimplex resNS = new NetworkSimplex(g).resolver();
                resultado.registrarDemandaOriginal(up.id, demand);

                for (Map.Entry<Long, Map<Long, Integer>> eR : resNS.getAlocacao().entrySet()) {
                    Cluster c = buscarCluster(clusters, eR.getKey());
                    if (c == null) continue;
                    DadosRastreador rep = c.getRastreadorRepresentante();
                    if (rep == null) continue;
                    double dist = haversine(c.centroideLatitude, c.centroideLongitude,
                                            up.latitude, up.longitude);
                    eR.getValue().forEach((upId, qtd) -> {
                        if (qtd > 0) {
                            resultado.adicionarAlocacao(c.id, up.id, qtd);
                            resultado.registrarDistancia(c.id, up.id, dist);
                        }
                    });
                }

                if (!resNS.isOtimo())
                    resultado.registrarDemandaNaoAtendida(up.id, resNS.getDeficit());
            }

            resultado.imprimirComNomes(tipo, nomesR, codsUP);
            System.out.println("Tempo de execução (" + tipo + "): " +
                               (System.currentTimeMillis() - t1) + " ms");
        }

        System.out.println("\nTempo total: " + (System.currentTimeMillis() - t0) + " ms");
    }

    // =========================================================================
    // DBSCAN
    // =========================================================================

    private static List<Cluster> dbscan(List<DadosRastreador> lista,
                                         double eps, int minPts) {
        List<Cluster> clusters = new ArrayList<>();
        boolean[] visitado = new boolean[lista.size()];
        boolean[] alocado  = new boolean[lista.size()];
        long nextId = 1;

        for (int i = 0; i < lista.size(); i++) {
            if (visitado[i]) continue;
            visitado[i] = true;
            List<Integer> viz = vizinhos(lista, i, eps);

            Cluster c = new Cluster(nextId++);
            c.adicionarRastreador(lista.get(i));
            alocado[i] = true;

            if (viz.size() >= minPts) {
                Queue<Integer> fila = new LinkedList<>(viz);
                while (!fila.isEmpty()) {
                    int j = fila.poll();
                    if (!visitado[j]) {
                        visitado[j] = true;
                        List<Integer> vizJ = vizinhos(lista, j, eps);
                        if (vizJ.size() >= minPts) fila.addAll(vizJ);
                    }
                    if (!alocado[j]) { c.adicionarRastreador(lista.get(j)); alocado[j] = true; }
                }
            }
            clusters.add(c);
        }
        return clusters;
    }

    private static List<Integer> vizinhos(List<DadosRastreador> lista, int i, double eps) {
        List<Integer> v = new ArrayList<>();
        DadosRastreador ri = lista.get(i);
        for (int j = 0; j < lista.size(); j++)
            if (i != j && haversine(ri.latitude, ri.longitude,
                    lista.get(j).latitude, lista.get(j).longitude) <= eps) v.add(j);
        return v;
    }

    // =========================================================================
    // Grafo
    // =========================================================================

    private static Grafo construirGrafo(List<Cluster> clusters, DadosUP up,
                                         String tipo, int demand) {
        Grafo g = new Grafo(tipo);
        g.adicionarNoDestino(up.id, demand);
        int oferta = 0;
        for (Cluster c : clusters) {
            int disp = c.getDisponibilidade(tipo);
            if (disp <= 0) continue;
            g.adicionarNoOrigem(c.id);
            g.getNoPorId(c.id).setDemanda(-disp);
            g.adicionarAresta(c.id, up.id,
                    haversine(c.centroideLatitude, c.centroideLongitude,
                              up.latitude, up.longitude), disp);
            oferta += disp;
        }
        return oferta > 0 ? g : null;
    }

    // =========================================================================
    // Auxiliares
    // =========================================================================

    private static Map<String, List<DadosRastreador>> agruparPorTipo(
            List<DadosRastreador> lista) {
        Map<String, List<DadosRastreador>> m = new LinkedHashMap<>();
        lista.forEach(r -> m.computeIfAbsent(r.tipo, k -> new ArrayList<>()).add(r));
        return m;
    }

    private static Cluster buscarCluster(List<Cluster> clusters, long id) {
        for (Cluster c : clusters) if (c.id == id) return c;
        return null;
    }

    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0, dLat = Math.toRadians(lat2-lat1), dLon = Math.toRadians(lon2-lon1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon/2)*Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    // =========================================================================
    // Leitura POI
    // =========================================================================

    private static List<DadosRastreador> lerRastreadores(String path) {
        List<DadosRastreador> lista = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(new FileInputStream(path))) {
            Sheet s = wb.getSheetAt(0);
            Map<String, Integer> c = mapCols(s.getRow(0));
            for (int i = 1; i <= s.getLastRowNum(); i++) {
                Row row = s.getRow(i); if (row == null) continue;
                String nome = str(row, c, "Nome").trim();
                String tipo = str(row, c, "Tipo").trim();
                if (nome.isEmpty() || tipo.isEmpty()) continue;
                DadosRastreador r = new DadosRastreador();
                r.nome = nome; r.id = (long) num(row, c, "ID");
                r.longitude = num(row, c, "X"); r.latitude = num(row, c, "Y");
                r.tipo = tipo;
                lista.add(r);
            }
        } catch (IOException e) { System.err.println("Erro: " + e.getMessage()); }
        return lista;
    }

    private static List<DadosUP> lerUPs(String path) {
        List<DadosUP> lista = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(new FileInputStream(path))) {
            Sheet s = wb.getSheetAt(0);
            Map<String, Integer> c = mapCols(s.getRow(0));
            for (int i = 1; i <= s.getLastRowNum(); i++) {
                Row row = s.getRow(i); if (row == null) continue;
                String cod = str(row, c, "UP").trim(); if (cod.isEmpty()) continue;
                DadosUP up = new DadosUP();
                up.codigo = cod; up.id = (long) num(row, c, "ID");
                up.fazenda = str(row, c, "FAZENDA"); up.nucleo = str(row, c, "NÚCLEO");
                up.longitude = num(row, c, "x"); up.latitude = num(row, c, "y");
                up.estado = str(row, c, "Estado");
                lista.add(up);
            }
        } catch (IOException e) { System.err.println("Erro: " + e.getMessage()); }
        return lista;
    }

    private static Map<String, Integer> mapCols(Row row) {
        Map<String, Integer> m = new LinkedHashMap<>();
        if (row != null) for (Cell c : row) { String n = val(c).trim(); if (!n.isEmpty()) m.put(n, c.getColumnIndex()); }
        return m;
    }

    private static String str(Row row, Map<String, Integer> c, String nome) {
        Integer i = c.get(nome); return i == null ? "" : val(row.getCell(i));
    }

    private static double num(Row row, Map<String, Integer> c, String nome) {
        Integer i = c.get(nome); if (i == null) return 0;
        Cell cell = row.getCell(i); if (cell == null) return 0;
        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        try { return Double.parseDouble(val(cell).replace(",", ".")); } catch (Exception e) { return 0; }
    }

    private static String val(Cell c) {
        if (c == null) return "";
        switch (c.getCellType()) {
            case STRING:  return c.getStringCellValue();
            case NUMERIC: return String.valueOf((long) c.getNumericCellValue());
            case BOOLEAN: return String.valueOf(c.getBooleanCellValue());
            case FORMULA: try { return String.valueOf(c.getNumericCellValue()); }
                          catch (Exception e) { return c.getStringCellValue(); }
            default: return "";
        }
    }

    // =========================================================================
    // Classes internas
    // =========================================================================

    static class DadosRastreador {
        long id; String nome, tipo;
        double latitude, longitude;
        boolean disponivel = true;
        void alocar()  { disponivel = false; }
        void liberar() { disponivel = true;  }
        boolean isDisponivel() { return disponivel; }
    }

    static class DadosUP {
        long id; String codigo, fazenda, nucleo, estado;
        double latitude, longitude;
    }

    static class Cluster {
        final long id;
        final List<DadosRastreador> rastreadores = new ArrayList<>();
        double centroideLatitude, centroideLongitude;

        Cluster(long id) { this.id = id; }

        void adicionarRastreador(DadosRastreador r) {
            rastreadores.add(r);
            double sLat = 0, sLon = 0;
            for (DadosRastreador x : rastreadores) { sLat += x.latitude; sLon += x.longitude; }
            centroideLatitude  = sLat / rastreadores.size();
            centroideLongitude = sLon / rastreadores.size();
        }

        int getDisponibilidade(String tipo) {
            int n = 0;
            for (DadosRastreador r : rastreadores)
                if (r.tipo.equals(tipo) && r.isDisponivel()) n++;
            return n;
        }

        DadosRastreador getRastreadorRepresentante() {
            for (DadosRastreador r : rastreadores) if (r.isDisponivel()) return r;
            return rastreadores.isEmpty() ? null : rastreadores.get(0);
        }
    }

    /** Resultado NS — mesmo formato do ResultadoAlocacao do SSP. */
    static class ResultadoNS {
        private final Map<Long, Map<Long, Integer>> alocacoes = new LinkedHashMap<>();
        private final Map<String, Double> distancias          = new HashMap<>();
        private final Map<Long, Integer>  demandasOriginais   = new HashMap<>();
        private final Map<Long, Integer>  demandasNaoAtend    = new HashMap<>();

        void registrarDemandaOriginal(long upId, int d)        { demandasOriginais.put(upId, d); }
        void registrarDemandaNaoAtendida(long upId, int d)     { if (d > 0) demandasNaoAtend.put(upId, d); }
        void registrarDistancia(long rId, long upId, double d) { distancias.put(rId + "-" + upId, d); }
        int  getDeficit() { return demandasNaoAtend.values().stream().mapToInt(i -> i).sum(); }

        void adicionarAlocacao(long rId, long upId, int qtd) {
            if (qtd > 0) alocacoes.computeIfAbsent(rId, k -> new LinkedHashMap<>())
                                   .merge(upId, qtd, Integer::sum);
        }

        private int totalPorUP(long upId) {
            return alocacoes.values().stream().mapToInt(m -> m.getOrDefault(upId, 0)).sum();
        }

        void imprimirComNomes(String recurso, Map<Long, String> nomesR, Map<Long, String> codsUP) {
            System.out.println("\n" + "-".repeat(82));
            System.out.println("   RELATORIO DE LOGISTICA - RECURSO: " + recurso.toUpperCase());
            System.out.println("-".repeat(82));

            if (alocacoes.isEmpty()) {
                System.out.println("  Nenhuma alocacao realizada.");
            } else {
                List<String[]> linhas = new ArrayList<>();
                for (var eR : alocacoes.entrySet()) {
                    long rId = eR.getKey();
                    String nome = nomesR.getOrDefault(rId, "Cluster #" + rId);
                    for (var eUP : eR.getValue().entrySet()) {
                        long upId = eUP.getKey();
                        String cod  = codsUP.getOrDefault(upId, "ID:" + upId);
                        double dist = distancias.getOrDefault(rId + "-" + upId, 0.0);
                        linhas.add(new String[]{ cod, String.valueOf(dist),
                            String.format(" %-18s  ->  CODIGO UP: %-10s | Qtd: %d | Dist: %.2f km",
                                    nome, cod, eUP.getValue(), dist) });
                    }
                }
                linhas.sort(Comparator.comparing((String[] l) -> l[0])
                                      .thenComparingDouble(l -> Double.parseDouble(l[1])));
                linhas.forEach(l -> System.out.println(l[2]));
            }

            System.out.println("-".repeat(82));
            System.out.println("\n  STATUS DE ATENDIMENTO:");

            List<Long> ok = new ArrayList<>(), parcial = new ArrayList<>(), alerta = new ArrayList<>();
            for (long upId : demandasOriginais.keySet()) {
                int aloc = totalPorUP(upId);
                if      (aloc == 0)                          alerta.add(upId);
                else if (demandasNaoAtend.containsKey(upId)) parcial.add(upId);
                else                                         ok.add(upId);
            }

            if (!ok.isEmpty()) {
                System.out.println("\n  [OK] Ocorrencias totalmente atendidas (" + ok.size() + "):");
                ok.forEach(upId -> System.out.println("    " + codsUP.getOrDefault(upId, "ID:" + upId)
                        + " — demanda: " + demandasOriginais.get(upId)
                        + " | alocado: "  + totalPorUP(upId)));
            }
            if (!parcial.isEmpty()) {
                System.out.println("\n  [PARCIAL] Ocorrencias parcialmente atendidas (" + parcial.size() + "):");
                parcial.forEach(upId -> System.out.println("    " + codsUP.getOrDefault(upId, "ID:" + upId)
                        + " — demanda: " + demandasOriginais.get(upId)
                        + " | alocado: "  + totalPorUP(upId)
                        + " | faltaram: " + demandasNaoAtend.getOrDefault(upId, 0)));
            }
            if (!alerta.isEmpty()) {
                System.out.println("\n  [ALERTA] Ocorrencias sem recursos (" + alerta.size() + "):");
                alerta.forEach(upId -> System.out.println("    " + codsUP.getOrDefault(upId, "ID:" + upId)
                        + " — demanda: " + demandasOriginais.get(upId)
                        + " | nenhum recurso alocado"));
            }
        }
    }
}