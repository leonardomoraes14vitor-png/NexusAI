package com.nexusai.nexusai;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;

public class LeitorPDF {

    public String extrairTexto(byte[] arquivo) throws IOException {

        try (PDDocument documento = Loader.loadPDF(arquivo)) {

            PDFTextStripper extrator = new PDFTextStripper();

            return extrator.getText(documento);
        }
    }
}