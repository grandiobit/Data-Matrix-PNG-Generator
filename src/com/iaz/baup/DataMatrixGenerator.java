package com.iaz.baup;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.datamatrix.DataMatrixWriter;
import com.google.zxing.datamatrix.encoder.SymbolShapeHint;
import com.google.zxing.WriterException;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;

public class DataMatrixGenerator {
    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(1);
        }

        String text = args[0];
        String outputFile = args[1];
        int size = 200;
        String encoding = "UTF-8";

        for (int i = 2; i < args.length; i++) {
            if (args[i].equals("-s") && i + 1 < args.length) {
                try {
                    size = Integer.parseInt(args[++i]);
                    if (size < 50 || size > 1000) {
                        System.err.println("Размер должен быть от 50 до 1000. Используется значение по умолчанию: 200");
                        size = 200;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Неверный формат размера. Используется значение по умолчанию: 200");
                }
            } else if (args[i].equals("-e") && i + 1 < args.length) {
                encoding = args[++i].toUpperCase();
                if (!encoding.equals("UTF-8") && !encoding.equals("WINDOWS-1251") && !encoding.equals("CP1251")) {
                    System.err.println("Поддерживаемые кодировки: UTF-8, WINDOWS-1251, CP1251");
                    System.err.println("Используется кодировка по умолчанию: UTF-8");
                    encoding = "UTF-8";
                }
                if (encoding.equals("CP1251")) encoding = "windows-1251";
            }
        }

        try {
            Charset charset = getCharset(encoding);
            generateDataMatrix(text, outputFile, size, charset);
            System.out.println("Data Matrix успешно создан: " + outputFile);
            System.out.println("Текст: " + text);
            System.out.println("Кодировка: " + encoding);
            System.out.println("Размер: " + size + "x" + size + " пикселей");
        } catch (WriterException | IOException | IllegalArgumentException e) {
            System.err.println("Ошибка при генерации Data Matrix:");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Charset getCharset(String encoding) {
        switch (encoding.toUpperCase()) {
            case "UTF-8":
                return StandardCharsets.UTF_8;
            case "WINDOWS-1251":
                return Charset.forName("windows-1251");
            default:
                throw new IllegalArgumentException("Неподдерживаемая кодировка: " + encoding);
        }
    }

    private static void generateDataMatrix(String text, String outputFile, int size, Charset charset) throws WriterException, IOException {
        
        Map<EncodeHintType, Object> hints = new HashMap<>();
        
        hints.put(EncodeHintType.DATA_MATRIX_COMPACT, true);
        hints.put(EncodeHintType.CHARACTER_SET, charset.name());
        hints.put(EncodeHintType.DATA_MATRIX_SHAPE, SymbolShapeHint.FORCE_SQUARE);
        //hints.put(EncodeHintType.GS1_FORMAT, true);

        DataMatrixWriter writer = new DataMatrixWriter();

        BitMatrix bitMatrix = writer.encode(text,
                                          BarcodeFormat.DATA_MATRIX,
                                          size, size, hints);

        try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        }
    }

    private static void printUsage() {
        System.out.println("Генерация Data Matrix с поддержкой кириллицы");
        System.out.println();
        System.out.println("Базовый синтаксис:");
        System.out.println("  java -jar datamatrix-generator.jar \"<текст>\" <файл.png> [опции]");
        System.out.println();
        System.out.println("Опции:");
        System.out.println("  -s <размер>    - размер изображения в пикселях (50-1000, по умолчанию 200)");
        System.out.println("  -e <кодировка> - кодировка текста: UTF-8 или WINDOWS-1251 (по умолчанию UTF-8)");
        System.out.println();
        System.out.println("Примеры:");
        System.out.println("  java -jar datamatrix-generator.jar \"Привет мир\" output.png");
        System.out.println("  java -jar datamatrix-generator.jar \"Текст в CP1251\" cp1251.png -e WINDOWS-1251");
        System.out.println("  java -jar datamatrix-generator.jar \"Большой код\" big.png -s 300 -e UTF-8");
        System.out.println();
        System.out.println("Поддерживаемые кодировки:");
        System.out.println("  UTF-8        - современный стандарт, поддерживает все языки");
        System.out.println("  WINDOWS-1251 - для совместимости со старыми Windows системами");
        System.out.println();
        System.out.println("Важно: При сканировании Data Matrix,");
        System.out.println("сканер должен использовать ту же кодировку для декодирования!");
    }
}