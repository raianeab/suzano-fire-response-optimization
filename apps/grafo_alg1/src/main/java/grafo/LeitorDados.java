package grafo;

import main.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class LeitorDados {

    /**
     * Lê as Unidades Produtivas do arquivo Excel (Fazendas)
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

                // Ignora linhas nulas ou se a primeira célula estiver vazia
                if (row == null || isCellEmpty(row.getCell(0))) {
                    continue;
                }

                try {
                    String codigoUp   = formatter.formatCellValue(row.getCell(0)).trim();
                    String idStr      = formatter.formatCellValue(row.getCell(1)).trim();
                    String nomeFazenda = formatter.formatCellValue(row.getCell(2)).trim();
                    String areaStr     = formatter.formatCellValue(row.getCell(3)).replace(",", ".").trim();
                    String nomeNucleo  = formatter.formatCellValue(row.getCell(4)).trim();
                    String xStr        = formatter.formatCellValue(row.getCell(5)).replace(",", ".").trim();
                    String yStr        = formatter.formatCellValue(row.getCell(6)).replace(",", ".").trim();
                    String estado      = formatter.formatCellValue(row.getCell(7)).replace(",", ".").trim();

                    // Conversões seguras
                    long idUp    = idStr.isEmpty() ? 0L : Long.parseLong(idStr);
                    double area  = areaStr.isEmpty() ? 0.0 : Double.parseDouble(areaStr);
                    double x     = xStr.isEmpty() ? 0.0 : Double.parseDouble(xStr);
                    if (Double.isNaN(x)) x = 0.0;
                    double y     = yStr.isEmpty() ? 0.0 : Double.parseDouble(yStr);
                    if (Double.isNaN(y)) y = 0.0;

                    BaseOperacional base = bases.computeIfAbsent(
                            estado, b -> new BaseOperacional(b,"Ativo")
                    );

                    NucleoOperacional nucleo = nucleos.computeIfAbsent(
                            nomeNucleo, n -> new NucleoOperacional(n, "Ativo", base)
                    );
                    FazendaOperacional fazenda = fazendas.computeIfAbsent(
                            nomeFazenda, f -> new FazendaOperacional(f, "Ativa", nucleo)
                    );

                    unidades.add(new UnidadeProdutiva(idUp, codigoUp, area, x, y, fazenda));

                } catch (Exception e) {
                    System.err.println("Erro ao processar a linha " + (i + 1) + " (Fazendas): " + e.getMessage());
                }
            }
        }
        return unidades;
    }

    /**
     * Lê os Rastreadores do arquivo Excel
     */
    public List<Rastreadores> lerRastreadores(String caminhoArquivo) throws IOException {
        List<Rastreadores> rastreadores = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (FileInputStream fis = new FileInputStream(caminhoArquivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Começa em 2 para pular as duas linhas de cabeçalho da sua planilha
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isCellEmpty(row.getCell(0))) continue;

                try {
                    // Coluna 0: Nome
                    String nome = formatter.formatCellValue(row.getCell(0)).trim();

                    // Coluna 1: Status (A coluna 'Ativo' que você inseriu)
                    String status = formatter.formatCellValue(row.getCell(1)).trim();

                    // Coluna 2: ID (Era 1, agora é 2)
                    String idStr = formatter.formatCellValue(row.getCell(2)).trim();
                    long id = Long.parseLong(idStr);

                    // Coluna 3: Coordenada X (Longitude)
                    double x = Double.parseDouble(formatter.formatCellValue(row.getCell(3)).replace(",", "."));
                    if (Double.isNaN(x)) x = 0.0;

                    // Coluna 4: Coordenada Y (Latitude)
                    double y = Double.parseDouble(formatter.formatCellValue(row.getCell(4)).replace(",", "."));
                    if (Double.isNaN(y)) y = 0.0;

                    // Criamos o objeto passando o status lido da planilha
                    Rastreadores rastreador = new Rastreadores(id, nome, status, x, y);

                    // RECURSOS: Todos os índices subiram +1
                    // Avião agora está na Coluna 5
                    rastreador.adicionarRecurso("Avião", lerIntSeguro(row.getCell(5), formatter));
                    rastreador.adicionarRecurso("Helicóptero",lerIntSeguro(row.getCell(6), formatter));
                    rastreador.adicionarRecurso("Brigadista Fixo",lerIntSeguro(row.getCell(7), formatter));
                    rastreador.adicionarRecurso("Brigadista Spot",lerIntSeguro(row.getCell(8), formatter));
                    rastreador.adicionarRecurso("Veículo Pipa Fixo",lerIntSeguro(row.getCell(9), formatter));
                    rastreador.adicionarRecurso("Veículo Pipa Spot",lerIntSeguro(row.getCell(10), formatter));
                    rastreador.adicionarRecurso("Veículo 4x2",lerIntSeguro(row.getCell(11), formatter));
                    rastreador.adicionarRecurso("Veículo Multi Uso",lerIntSeguro(row.getCell(12), formatter));
                    rastreador.adicionarRecurso("Veículo 4x4",lerIntSeguro(row.getCell(13), formatter));

                    rastreadores.add(rastreador);
                } catch (Exception e) {
                    System.err.println("Erro na linha " + (i + 1) + " (Rastreadores): " + e.getMessage());
                }
            }
        }
        return rastreadores;
    }

    /**
     * Auxiliar para converter valores numéricos do Excel com segurança
     */
    private int lerIntSeguro(Cell cell, DataFormatter formatter) {
        String valor = formatter.formatCellValue(cell).trim();
        if (valor.isEmpty()) return 0;
        try {
            //parseDouble lida com "1.0" gerado pelo Excel, depois convertemos para int
            return (int) Double.parseDouble(valor.replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Auxiliar para verificar se a célula está de fato vazia
     */
    private boolean isCellEmpty(Cell cell) {
        return cell == null || cell.getCellType() == CellType.BLANK ||
                (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty());
    }
}
