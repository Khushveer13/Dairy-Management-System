package com.dairy.service;

public interface QrCodeGeneratorService {
    byte[] generateQrCodeImage(String text, int width, int height);
}
