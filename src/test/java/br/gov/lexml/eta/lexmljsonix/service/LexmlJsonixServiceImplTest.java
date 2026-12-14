package br.gov.lexml.eta.lexmljsonix.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.web.client.RestTemplate;

import br.gov.lexml.eta.lexmljsonix.conversor.ConversorLexmlJsonix;
import br.gov.lexml.eta.lexmljsonix.conversor.LexmlJsonixProperties;

class LexmlJsonixServiceImplTest {

    private static final String TEMPLATE = "<Identificacao URN=\"urn:lex:br:%s:LEXML_URN_ID\"/>";

    @ParameterizedTest
    @CsvSource({
        "PLS, senado.federal:projeto.lei;pl, senado.federal:projeto.lei;pls",
        "pls, senado.federal:projeto.lei;pl, senado.federal:projeto.lei;pls",
        "PLS, senado.federal:projeto.lei;pls, senado.federal:projeto.lei;pls",
        "PL, senado.federal:projeto.lei;pl, senado.federal:projeto.lei;pl",
        "PLP, senado.federal:projeto.lei;pl, senado.federal:projeto.lei.complementar;plp"
    })
    void corrigeUrnDoTextoConformeSigla(String sigla, String urnOrigem, String urnEsperada) throws IOException {
        RestTemplate restTemplate = mock(RestTemplate.class);
        when(restTemplate.getForObject(anyString(), eq(byte[].class)))
                .thenReturn(zip(String.format(TEMPLATE, urnOrigem)));
        LexmlJsonixService service = new LexmlJsonixServiceImpl(
                mock(ConversorLexmlJsonix.class), new LexmlJsonixProperties(), restTemplate);

        String xml = service.getTextoProposicaoAsXml("id", sigla);

        assertEquals(String.format(TEMPLATE, urnEsperada), xml);
    }

    private static byte[] zip(String textoXml) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("texto.xml"));
            zip.write(textoXml.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return bytes.toByteArray();
    }
}
