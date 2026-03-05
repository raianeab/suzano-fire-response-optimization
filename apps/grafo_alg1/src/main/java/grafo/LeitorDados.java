package grafo;

import main.BaseOperacional;
import main.FazendaOperacional;
import main.NucleoOperacional;
import main.UnidadeProdutiva;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeitorDados {

    public List<UnidadeProdutiva> lerUnidadesProdutivas(String caminhoArquivo) throws IOException {
        List<UnidadeProdutiva> unidades = new ArrayList<>();
        Map<String, NucleoOperacional> nucleos = new HashMap<>();
        Map<String, FazendaOperacional> fazendas = new HashMap<>();

        FileInputStream fis = new FileInputStream("data/Fazendas_MS.xlsx");
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        // base genérica até receber dados completos do parceiro
        BaseOperacional base = new BaseOperacional("Base1", "Ativo");

        // pula a primeira linha (cabeçalho)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String codigoUp   = row.getCell(0).getStringCellValue(); // coluna UP
            String nomeFazenda = row.getCell(1).getStringCellValue(); // coluna Fazenda
            double area        = row.getCell(2).getNumericCellValue(); // coluna Area em ha
            String nomeNucleo  = row.getCell(3).getStringCellValue(); // coluna Núcleo
            double x           = row.getCell(4).getNumericCellValue(); // coluna X
            double y           = row.getCell(5).getNumericCellValue(); // coluna Y

            // reusa nucleo se já foi criado
            NucleoOperacional nucleo = nucleos.computeIfAbsent(
                    nomeNucleo, n -> new NucleoOperacional(n, "Ativo", base)
            );

            // reusa fazenda se já foi criada
            FazendaOperacional fazenda = fazendas.computeIfAbsent(
                    nomeFazenda, f -> new FazendaOperacional(f, "Ativa", nucleo)
            );

            UnidadeProdutiva up = new UnidadeProdutiva(codigoUp, area, x, y, fazenda);
            unidades.add(up);
        }

        workbook.close();
        fis.close();

        return unidades;
    }
}
