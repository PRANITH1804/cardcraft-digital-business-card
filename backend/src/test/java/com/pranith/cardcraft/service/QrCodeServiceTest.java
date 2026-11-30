package com.pranith.cardcraft.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.pranith.cardcraft.exception.ApiExceptions.BadRequestException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QrCodeServiceTest {

    private final QrCodeService service = new QrCodeService();

    @Test
    void generatedQrCodeDecodesBackToTheOriginalUrl() throws Exception {
        String url = "http://localhost:5173/c/abc123def456";

        byte[] png = service.generatePng(url, 300);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));

        assertEquals(300, image.getWidth());
        assertEquals(300, image.getHeight());

        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        String decoded = new MultiFormatReader().decode(bitmap).getText();
        assertEquals(url, decoded);
    }

    @Test
    void rejectsSizesOutsideTheAllowedRange() {
        assertThrows(BadRequestException.class, () -> service.generatePng("x", 10));
        assertThrows(BadRequestException.class, () -> service.generatePng("x", 5000));
    }
}
