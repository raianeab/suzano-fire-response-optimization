package grafo2;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Ponto de entrada do Network Simplex para alocação de recursos
 * de combate a incêndios — Parceiro Suzano.
 *
 * Lê os dados reais de:
 *  - data/rastreadores.xlsx       → bases com coordenadas e quantidade por tipo
 *  - data/Fazendas_MS_com_ID.xlsx → UPs com código, coordenadas e núcleo
 *
 * Para cada tipo de recurso, constrói um grafo independente e executa
 * o Network Simplex, alocando recursos com menor custo logístico total.
 *
 * Custo logístico = distância via Haversine (km) entre rastreador e UP.
 *
 * @author G02
 * @version 1.0
 */
public class Main {

    // -------------------------------------------------------------------------
    // Caminhos dos arquivos de dados
    // -------------------------------------------------------------------------
    private static final String ARQUIVO_RASTREADORES = "data/rastreadores.xlsx";
    private static final String ARQUIVO_FAZENDAS     = "data/Fazendas_MS_com_ID.xlsx";

    // -------------------------------------------------------------------------
    // Tipos de recurso — devem bater exatamente com os cabeçalhos da planilha
    // -------------------------------------------------------------------------
    private static final String[] TIPOS_RECURSO = {
        "Avião",
        "Helicóptero",
        "Brigadista Fixo",
        "Brigadista Spot",
        "Veículo Pipa Fixo",
        "Veículo Pipa Spot",
        "Veículo 4x2",
        "Veículo Multi Uso",
        "Veículo 4x4"
    };

    // -------------------------------------------------------------------------
    // Demanda por UP por tipo de recurso
    // Ajustar conforme definição do parceiro Suzano
    // -------------------------------------------------------------------------
    private static final Map<String, Integer> DEMANDA_POR_TIPO = new LinkedHashMap<>();
    static {
        DEMANDA_POR_TIPO.put("Avião",              5);
        DEMANDA_POR_TIPO.put("Helicóptero",        2);
        DEMANDA_POR_TIPO.put("Brigadista Fixo",   10);
        DEMANDA_POR_TIPO.put("Brigadista Spot",    8);
        DEMANDA_POR_TIPO.put("Veículo Pipa Fixo",  3);
        DEMANDA_POR_TIPO.put("Veículo Pipa Spot",  3);
        DEMANDA_POR_TIPO.put("Veículo 4x2",        8);
        DEMANDA_POR_TIPO.put("Veículo Multi Uso",  4);
        DEMANDA_POR_TIPO.put("Veículo 4x4",       10);
    }

    // =========================================================================
    // Main
    // =========================================================================

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║   Network Simplex — Alocação de Recursos         ║");
        System.out.println("║   Combate a Incêndios — Parceiro Suzano          ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        // 1. Lê os dados das planilhas
        List<DadosRastreador> rastreadores = lerRastreadores(ARQUIVO_RASTREADORES);
        List<DadosUP> ups = lerUPs(ARQUIVO_FAZENDAS);

        if (rastreadores.isEmpty()) {
            System.out.println("Nenhum rastreador ativo encontrado.");
            return;
        }
        if (ups.isEmpty()) {
            System.out.println("Nenhuma UP encontrada.");
            return;
        }

        System.out.println("Rastreadores ativos carregados : " + rastreadores.size());
        System.out.println("UPs carregadas                 : " + ups.size());
        System.out.println();

        long tempoInicioTotal = System.currentTimeMillis();

        // 2. Para cada tipo de recurso, executa o Network Simplex por UP
        for (String tipoRecurso : TIPOS_RECURSO) {
            int demandaPorUP = DEMANDA_POR_TIPO.getOrDefault(tipoRecurso, 0);
            if (demandaPorUP == 0) continue;

            System.out.println("--- Iniciando Alocação: " + tipoRecurso +
                               " (demanda por UP: " + demandaPorUP + ") ---\n");

            long inicio = System.currentTimeMillis();

            System.out.println("-".repeat(82));
            System.out.printf("   RELATÓRIO DE LOGÍSTICA - RECURSO: %s%n",
                    tipoRecurso.toUpperCase());
            System.out.println("-".repeat(82));

            for (DadosUP up : ups) {
                Grafo g = construirGrafo(rastreadores, up, tipoRecurso, demandaPorUP);
                if (g == null) continue;

                NetworkSimplex ns = new NetworkSimplex(g);
                ResultadoNetworkSimplex resultado = ns.resolver();

                imprimirLinhasRelatorio(resultado, up, g);
            }

            System.out.println("-".repeat(82));

            long fim = System.currentTimeMillis();
            System.out.println("Tempo de execução (" + tipoRecurso + "): " +
                               (fim - inicio) + " ms\n");
        }

        long tempoTotalFim = System.currentTimeMillis();
        System.out.println("Tempo total de execução: " +
                           (tempoTotalFim - tempoInicioTotal) + " ms");
    }

    // =========================================================================
    // Construção do grafo
    // =========================================================================

    /**
     * Constrói o grafo de fluxo para um tipo de recurso e uma UP específica.
     *
     * Nós de origem : rastreadores ativos com quantidade > 0 para o tipo.
     * Nó de destino : a UP com a demanda definida.
     * Arestas       : distância Haversine entre cada rastreador e a UP.
     * Capacidade    : quantidade disponível do rastreador para este tipo.
     *
     * @param rastreadores lista de rastreadores carregados da planilha
     * @param up           UP de destino
     * @param tipoRecurso  tipo de recurso a alocar
     * @param demandaPorUP quantidade necessária na UP
     * @return grafo pronto para o NetworkSimplex, ou null se sem oferta
     */
    private static Grafo construirGrafo(List<DadosRastreador> rastreadores,
                                         DadosUP up,
                                         String tipoRecurso,
                                         int demandaPorUP) {
        Grafo g = new Grafo(tipoRecurso);

        // Nó de destino — UP com demanda
        g.adicionarNoDestino(up.id, demandaPorUP);

        int ofertaTotal = 0;

        for (DadosRastreador r : rastreadores) {
            int oferta = r.getQuantidade(tipoRecurso);
            if (oferta <= 0) continue;

            g.adicionarNoOrigem(r.id);
            g.getNoPorId(r.id).setDemanda(-oferta);
            ofertaTotal += oferta;

            // Custo = distância Haversine em km
            // Coordenada X = longitude, Coordenada Y = latitude na planilha
            double distancia = calcularHaversine(
                    r.latitude,  r.longitude,
                    up.latitude, up.longitude);

            // Capacidade da aresta = oferta do rastreador para este tipo
            g.adicionarAresta(r.id, up.id, distancia, oferta);
        }

        return ofertaTotal > 0 ? g : null;
    }

    // =========================================================================
    // Relatório
    // =========================================================================

    /**
     * Imprime as linhas de alocação no formato do SSP para comparação.
     *
     * @param resultado resultado do Network Simplex
     * @param up        UP atendida
     * @param grafo     grafo utilizado
     */
    private static void imprimirLinhasRelatorio(ResultadoNetworkSimplex resultado,
                                                 DadosUP up,
                                                 Grafo grafo) {
        for (Map.Entry<Long, Map<Long, Integer>> entryR :
                resultado.getAlocacao().entrySet()) {

            long rastreadorId = entryR.getKey();

            for (Map.Entry<Long, Integer> entryO :
                    entryR.getValue().entrySet()) {

                int qtd = entryO.getValue();
                if (qtd <= 0) continue;

                // Busca a distância da aresta correspondente
                double dist = 0;
                for (Aresta a : grafo.getArestas()) {
                    if (!a.isReversa()
                            && a.getOrigem().getId() == rastreadorId
                            && a.getDestino().getId() == up.id) {
                        dist = a.getCustoLogistico();
                        break;
                    }
                }

                System.out.printf(
                        " Rastreador %-20s → CÓDIGO UP: %-8s | Qtd: %2d | Dist: %,.2f km%n",
                        "ID-" + rastreadorId,
                        up.codigo,
                        qtd,
                        dist);
            }
        }
    }

    // =========================================================================
    // Haversine
    // =========================================================================

    /**
     * Calcula a distância em quilômetros entre dois pontos geográficos.
     *
     * Atenção: na planilha rastreadores.xlsx, Coordenada X = longitude
     * e Coordenada Y = latitude. Passar na ordem correta ao chamar.
     *
     * @param lat1 latitude do rastreador  (Coordenada Y)
     * @param lon1 longitude do rastreador (Coordenada X)
     * @param lat2 latitude da UP          (coluna y)
     * @param lon2 longitude da UP         (coluna x)
     * @return distância em km
     */
    public static double calcularHaversine(double lat1, double lon1,
                                            double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // =========================================================================
    // Utilitários de leitura de planilha (Apache POI)
    // =========================================================================

    /**
     * Lê rastreadores.xlsx e retorna apenas os rastreadores com status "Ativo".
     *
     * Linha 1 (índice 0): cabeçalho mesclado ("INFORMAÇÕES DO RASTREADOR" / "RECURSOS...")
     * Linha 2 (índice 1): nomes reais das colunas
     * Linha 3+ (índice 2+): dados dos rastreadores
     */
    private static List<DadosRastreador> lerRastreadores(String caminho) {
        List<DadosRastreador> lista = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(caminho);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheetAt(0);

            // Cabeçalho real está na linha 2 (índice 1)
            Row cabecalho = sheet.getRow(1);
            if (cabecalho == null) {
                System.err.println("Cabeçalho não encontrado: " + caminho);
                return lista;
            }

            Map<String, Integer> colunas = mapearColunas(cabecalho);

            // Dados a partir da linha 3 (índice 2)
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String status = getCelula(row, colunas, "Ativo").trim();
                if (!"Ativo".equalsIgnoreCase(status)) continue;

                DadosRastreador r = new DadosRastreador();
                r.nome      = getCelula(row, colunas, "Nome do Rastreador");
                r.id        = (long) getNumero(row, colunas, "ID");
                r.longitude = getNumero(row, colunas, "Coordenada X"); // X = longitude
                r.latitude  = getNumero(row, colunas, "Coordenada Y"); // Y = latitude

                for (String tipo : TIPOS_RECURSO) {
                    if (colunas.containsKey(tipo)) {
                        r.quantidades.put(tipo, (int) getNumero(row, colunas, tipo));
                    }
                }

                lista.add(r);
            }

        } catch (IOException e) {
            System.err.println("Erro ao ler " + caminho + ": " + e.getMessage());
        }

        return lista;
    }

    /**
     * Lê Fazendas_MS_com_ID.xlsx e retorna a lista de UPs.
     *
     * Linha 1 (índice 0): cabeçalho com nomes das colunas
     * Linha 2+ (índice 1+): dados das UPs
     */
    private static List<DadosUP> lerUPs(String caminho) {
        List<DadosUP> lista = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(caminho);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sheet = wb.getSheetAt(0);
            Row cabecalho = sheet.getRow(0);
            if (cabecalho == null) return lista;

            Map<String, Integer> colunas = mapearColunas(cabecalho);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String codigo = getCelula(row, colunas, "UP").trim();
                if (codigo.isEmpty()) continue;

                DadosUP up = new DadosUP();
                up.codigo    = codigo;
                up.id        = (long) getNumero(row, colunas, "ID");
                up.fazenda   = getCelula(row, colunas, "FAZENDA");
                up.nucleo    = getCelula(row, colunas, "NÚCLEO");
                up.longitude = getNumero(row, colunas, "x"); // x = longitude
                up.latitude  = getNumero(row, colunas, "y"); // y = latitude
                up.estado    = getCelula(row, colunas, "Estado");

                lista.add(up);
            }

        } catch (IOException e) {
            System.err.println("Erro ao ler " + caminho + ": " + e.getMessage());
        }

        return lista;
    }

    // -------------------------------------------------------------------------
    // Helpers de leitura
    // -------------------------------------------------------------------------

    private static Map<String, Integer> mapearColunas(Row cabecalho) {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        for (Cell cell : cabecalho) {
            String nome = valorCelula(cell).trim();
            if (!nome.isEmpty()) mapa.put(nome, cell.getColumnIndex());
        }
        return mapa;
    }

    private static String getCelula(Row row, Map<String, Integer> colunas,
                                     String nome) {
        Integer idx = colunas.get(nome);
        if (idx == null) return "";
        Cell cell = row.getCell(idx);
        return cell == null ? "" : valorCelula(cell);
    }

    private static double getNumero(Row row, Map<String, Integer> colunas,
                                     String nome) {
        Integer idx = colunas.get(nome);
        if (idx == null) return 0;
        Cell cell = row.getCell(idx);
        if (cell == null) return 0;
        if (cell.getCellType() == CellType.NUMERIC)
            return cell.getNumericCellValue();
        try {
            return Double.parseDouble(valorCelula(cell).replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String valorCelula(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return String.valueOf(cell.getNumericCellValue()); }
                catch (Exception e) { return cell.getStringCellValue(); }
            default: return "";
        }
    }

    // =========================================================================
    // Classes internas de dados
    // =========================================================================

    /**
     * Dados de um rastreador lidos da planilha rastreadores.xlsx.
     */
    static class DadosRastreador {
        long   id;
        String nome;
        double latitude;   // Coordenada Y
        double longitude;  // Coordenada X
        Map<String, Integer> quantidades = new LinkedHashMap<>();

        /**
         * Retorna a quantidade disponível do tipo de recurso.
         *
         * @param tipoRecurso tipo de recurso
         * @return quantidade, ou 0 se não disponível
         */
        int getQuantidade(String tipoRecurso) {
            return quantidades.getOrDefault(tipoRecurso, 0);
        }
    }

    /**
     * Dados de uma UP lidos da planilha Fazendas_MS_com_ID.xlsx.
     */
    static class DadosUP {
        long   id;
        String codigo;
        String fazenda;
        String nucleo;
        double latitude;   // coluna y
        double longitude;  // coluna x
        String estado;
    }
}