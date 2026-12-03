package ua.lpnu.kzp.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Регресійні й негативні перевірки CSV state machine. */
class CsvParserLab05Test {
    @Test
    void parsesOrdinaryDocumentAndTrailingCrlf() throws Exception {
        assertEquals(List.of(List.of("a", "b"), List.of("1", "2")),
                CsvParser.parseDocument("a,b\r\n1,2\r\n"));
    }

    @Test
    void preservesCommaInsideQuotes() throws Exception {
        assertEquals(List.of("Біг, інтервали", "50"),
                CsvParser.parseRecord("\"Біг, інтервали\",50"));
    }

    @Test
    void preservesEscapedQuotesInsideField() throws Exception {
        assertEquals(List.of("Велосипед \"шосе\"", "4"),
                CsvParser.parseRecord("\"Велосипед \"\"шосе\"\"\",4"));
    }

    @Test
    void parsesMultilineAsOneLogicalRecord() throws Exception {
        assertEquals(List.of(List.of("kind", "p"), List.of("рядок 1\nрядок 2", "130")),
                CsvParser.parseDocument("kind,p\r\n\"рядок 1\nрядок 2\",130\r\n"));
    }

    @Test
    void handlesCrlfLfAndCrSeparators() throws Exception {
        List<List<String>> expected = List.of(List.of("A", "B"), List.of("C", "D"));
        assertEquals(expected, CsvParser.parseDocument("A,B\r\nC,D\r\n"));
        assertEquals(expected, CsvParser.parseDocument("A,B\nC,D\n"));
        assertEquals(expected, CsvParser.parseDocument("A,B\rC,D\r"));
    }

    @Test
    void emptyDocumentIsNotAnError() throws Exception {
        assertTrue(CsvParser.parseDocument("").isEmpty());
    }

    @Test
    void parsesEmptyColumnsAndTrailingComma() throws Exception {
        assertEquals(List.of("", "", "abc", ""), CsvParser.parseRecord(",,abc,"));
    }

    @Test
    void quotedEmptyColumnIsNotLost() throws Exception {
        assertEquals(List.of("", "x"), CsvParser.parseRecord("\"\",x"));
    }

    @Test
    void rejectsUnclosedQuotes() {
        assertThrows(DataStorageException.class,
                () -> CsvParser.parseDocument("a,b\n\"broken,x"));
    }

    @Test
    void rejectsQuoteInUnquotedField() {
        assertThrows(DataStorageException.class,
                () -> CsvParser.parseDocument("a,b\nabc\"def,5"));
    }

    @Test
    void rejectsCharactersAfterClosingQuote() {
        assertThrows(DataStorageException.class,
                () -> CsvParser.parseRecord("\"закрито\"x,12"));
    }

    @Test
    void parseRecordRejectsMultipleLogicalRecords() {
        assertThrows(DataStorageException.class,
                () -> CsvParser.parseRecord("a,b\n1,2"));
    }

    @Test
    void acceptsUtf8BomAtStart() throws Exception {
        assertEquals(List.of(List.of("дата", "пульс")),
                CsvParser.parseDocument("\ufeffдата,пульс\r\n"));
    }
}
