package grafo;

import main.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class LeitorDados {

    public List<UnidadeProdutiva> lerUnidadesProdutivas(String caminhoArquivo) throws IOException {
        List<UnidadeProdutiva> unidades = new ArrayList<>();
        Map<String, NucleoOperacional> nucleos = new HashMap<>();
        Map<String, FazendaOperacional> fazendas = new HashMap<>();

        FileInputStream fis = new FileInputStream("Fazendas_MS_com_ID.xlsx");
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        long idContador = 1L;

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String codigoUp    = row.getCell(0).getStringCellValue();
            String nomeFazenda = row.getCell(1).getStringCellValue();
            double area        = row.getCell(2).getNumericCellValue();
            String nomeNucleo  = row.getCell(3).getStringCellValue();
            double x           = row.getCell(4).getNumericCellValue();
            double y           = row.getCell(5).getNumericCellValue();

            NucleoOperacional nucleo = nucleos.computeIfAbsent(
                    nomeNucleo, n -> new NucleoOperacional(n, "Ativo", base)
            );
            FazendaOperacional fazenda = fazendas.computeIfAbsent(
                    nomeFazenda, f -> new FazendaOperacional(f, "Ativa", nucleo)
            );

            UnidadeProdutiva up = new UnidadeProdutiva(idContador++, codigoUp, area, x, y, fazenda);
            unidades.add(up);
        }

        workbook.close();
        fis.close();
        return unidades;
    }

    public List<Rastreadores> lerRastreadores(String caminhoArquivo) throws IOException {
        List<Rastreadores> rastreadores = new ArrayList<>();

        FileInputStream fis = new FileInputStream("rastreadores.xlsx");
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        // colunas: Nome | ID | X | Y | Avião | Helicóptero | Brigadista Fixo |
        //          Brigadista Spot | Veículo Pipa Fixo | Veículo Pipa Spot |
        //          Veículo 4x2 | Veículo Multi Uso | Veículo 4x4
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String nome  = row.getCell(0).getStringCellValue();
            long id      = (long) row.getCell(1).getNumericCellValue();
            double x     = row.getCell(2).getNumericCellValue();
            double y     = row.getCell(3).getNumericCellValue();

            Rastreadores rastreador = new Rastreadores(id, nome, "Ativo", x, y);

            rastreador.adicionarRecurso("Aviao",            (int) row.getCell(4).getNumericCellValue());
            rastreador.adicionarRecurso("Helicoptero",      (int) row.getCell(5).getNumericCellValue());
            rastreador.adicionarRecurso("BrigadistaFixo",   (int) row.getCell(6).getNumericCellValue());
            rastreador.adicionarRecurso("BrigadistaSpot",   (int) row.getCell(7).getNumericCellValue());
            rastreador.adicionarRecurso("VeiculoPipaFixo",  (int) row.getCell(8).getNumericCellValue());
            rastreador.adicionarRecurso("VeiculoPipaSpot",  (int) row.getCell(9).getNumericCellValue());
            rastreador.adicionarRecurso("Veiculo4x2",       (int) row.getCell(10).getNumericCellValue());
            rastreador.adicionarRecurso("VeiculoMultiUso",  (int) row.getCell(11).getNumericCellValue());
            rastreador.adicionarRecurso("Veiculo4x4",       (int) row.getCell(12).getNumericCellValue());

            rastreadores.add(rastreador);
        }

        workbook.close();
        fis.close();
        return rastreadores;
    }
}
