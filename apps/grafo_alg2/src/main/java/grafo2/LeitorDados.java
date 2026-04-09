package grafo2;

import dominio.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Classe responsável pela leitura de dados a partir de planilhas Excel
 * e pela criação dos objetos de domínio utilizados no sistema.
 *
 * Utiliza a biblioteca Apache POI para acessar arquivos no formato XLSX.
 * Os dados lidos são convertidos em entidades como:
 *
 * - UnidadeProdutiva
 * - Rastreadores
 * - NucleoOperacional
 * - FazendaOperacional
 * - BaseOperacional
 *
 * Essa classe atua como camada de integração entre os arquivos
 * de dados externos (planilhas) e o modelo de objetos da aplicação.
 */
public class LeitorDados {

    /**
     * Lê as Unidades Produtivas a partir de um arquivo Excel contendo
     * informações de fazendas, núcleos e bases operacionais.
     *
     * Cada linha da planilha representa uma unidade produtiva e suas
     * relações hierárquicas com fazendas, núcleos e bases.
     *
     * @param caminhoArquivo caminho do arquivo Excel a ser lido
     * @return lista de unidades produtivas carregadas da planilha
     * @throws IOException caso ocorra erro na leitura do arquivo
     */
    public List<UnidadeProdutiva> lerUnidadesProdutivas(String caminhoArquivo) throws IOException {

        List<UnidadeProdutiva> unidades = new ArrayList<>();
        Map<String, NucleoOperacional> nucleos = new HashMap<>();
        Map<String, FazendaOperacional> fazendas = new HashMap<>();
        Map<String, BaseOperacional> bases = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(caminhoArquivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            // Começa em 1 para pular o cabeçalho
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                // Ignora linhas vazias
                if (row == null || isCellEmpty(row.getCell(0)))
                    continue;

                try {

                    String codigoUp    = formatter.formatCellValue(row.getCell(0)).trim();
                    String idStr       = formatter.formatCellValue(row.getCell(1)).trim();
                    String nomeFazenda = formatter.formatCellValue(row.getCell(2)).trim();
                    String areaStr     = formatter.formatCellValue(row.getCell(3)).replace(",", ".").trim();
                    String nomeNucleo  = formatter.formatCellValue(row.getCell(4)).trim();
                    String xStr        = formatter.formatCellValue(row.getCell(5)).replace(",", ".").trim();
                    String yStr        = formatter.formatCellValue(row.getCell(6)).replace(",", ".").trim();
                    String estado      = formatter.formatCellValue(row.getCell(7)).replace(",", ".").trim();

                    long idUp   = idStr.isEmpty() ? 0L : Long.parseLong(idStr);
                    double area = areaStr.isEmpty() ? 0.0 : Double.parseDouble(areaStr);
                    double x    = xStr.isEmpty() ? 0.0 : Double.parseDouble(xStr);
                    if (Double.isNaN(x)) x = 0.0;
                    double y    = yStr.isEmpty() ? 0.0 : Double.parseDouble(yStr);
                    if (Double.isNaN(y)) y = 0.0;

                    BaseOperacional base = bases.computeIfAbsent(
                            estado, b -> new BaseOperacional(b, "Ativo")
                    );

                    NucleoOperacional nucleo = nucleos.computeIfAbsent(
                            nomeNucleo, n -> new NucleoOperacional(n, "Ativo", base)
                    );

                    FazendaOperacional fazenda = fazendas.computeIfAbsent(
                            nomeFazenda, f -> new FazendaOperacional(f, "Ativa", nucleo)
                    );

                    unidades.add(new UnidadeProdutiva(idUp, codigoUp, area, y, x, fazenda));

                } catch (Exception e) {
                    System.err.println("Erro ao processar a linha " + (i + 1) + " (Fazendas): " + e.getMessage());
                }
            }
        }

        return unidades;
    }

    /**
     * Lê os rastreadores a partir de um arquivo Excel.
     *
     * Cada linha representa um rastreador instalado em um veículo ou
     * equipamento específico. O formato esperado é:
     *
     * | Nome | ID | X | Y | Tipo |
     *
     * Cada rastreador é uma unidade indivisível de um tipo de recurso.
     * Todos os rastreadores presentes no arquivo são considerados ativos.
     *
     * @param caminhoArquivo caminho do arquivo Excel contendo os rastreadores
     * @return lista de rastreadores carregados
     * @throws IOException caso ocorra erro na leitura do arquivo
     */
    public List<Rastreadores> lerRastreadores(String caminhoArquivo) throws IOException {

        List<Rastreadores> rastreadores = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (FileInputStream fis = new FileInputStream(caminhoArquivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Começa em 1 para pular o cabeçalho
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null || isCellEmpty(row.getCell(0)))
                    continue;

                try {

                    String nome = formatter.formatCellValue(row.getCell(0)).trim();

                    String idStr = formatter.formatCellValue(row.getCell(1)).trim();
                    long id = Long.parseLong(idStr);

                    double x = Double.parseDouble(
                            formatter.formatCellValue(row.getCell(2)).replace(",", ".")
                    );
                    if (Double.isNaN(x)) x = 0.0;

                    double y = Double.parseDouble(
                            formatter.formatCellValue(row.getCell(3)).replace(",", ".")
                    );
                    if (Double.isNaN(y)) y = 0.0;

                    String tipoRecurso = formatter.formatCellValue(row.getCell(4)).trim();

                    rastreadores.add(new Rastreadores(id, nome, y, x, tipoRecurso));

                } catch (Exception e) {
                    System.err.println("Erro na linha " + (i + 1) + " (Rastreadores): " + e.getMessage());
                }
            }
        }

        return rastreadores;
    }

    /**
     * Verifica se uma célula da planilha está vazia.
     *
     * @param cell célula a ser verificada
     * @return true se a célula estiver vazia
     */
    private boolean isCellEmpty(Cell cell) {

        return cell == null ||
                cell.getCellType() == CellType.BLANK ||
                (cell.getCellType() == CellType.STRING &&
                        cell.getStringCellValue().trim().isEmpty());
    }
}
