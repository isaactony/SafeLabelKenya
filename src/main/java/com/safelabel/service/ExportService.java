package com.safelabel.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.safelabel.exception.ResourceNotFoundException;
import com.safelabel.model.Ingredient;
import com.safelabel.model.Label;
import com.safelabel.model.NutritionFact;
import com.safelabel.model.Product;
import com.safelabel.repository.IngredientRepository;
import com.safelabel.repository.LabelRepository;
import com.safelabel.repository.NutritionFactRepository;
import com.safelabel.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final ProductRepository productRepository;
    private final LabelRepository labelRepository;
    private final IngredientRepository ingredientRepository;
    private final NutritionFactRepository nutritionFactRepository;

    @Value("${app.export.dir:exports}")
    private String exportDir;

    @Transactional(readOnly = true)
    public byte[] exportLabelPdf(Long userId, Long labelId) {
        Label label = labelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
        Product product = label.getProduct();
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Label not found");
        }

        try {
            Files.createDirectories(Paths.get(exportDir));
            String filename = "label-" + label.getId() + "-" + System.currentTimeMillis() + ".pdf";
            Path output = Paths.get(exportDir, filename);

            try (PdfWriter writer = new PdfWriter(output.toString());
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf, PageSize.A4)) {

                document.add(new Paragraph("SafeLabel Kenya - Label Export").setBold());
                document.add(new Paragraph("Generated: " + LocalDateTime.now()));
                document.add(new Paragraph(" "));

                // Product summary
                Table productTable = new Table(UnitValue.createPercentArray(new float[]{30, 70})).useAllAvailableWidth();
                productTable.addCell("Product");
                productTable.addCell(nullToEmpty(product.getName()));
                productTable.addCell("Version");
                productTable.addCell(nullToEmpty(label.getVersion()));
                productTable.addCell("Brand");
                productTable.addCell(nullToEmpty(product.getBrand()));
                productTable.addCell("Manufacturer");
                productTable.addCell(nullToEmpty(product.getManufacturerName()));
                productTable.addCell("Net Weight");
                productTable.addCell(nullToEmpty(product.getNetWeight()) + (product.getNetWeightUnit() != null ? (" " + product.getNetWeightUnit()) : ""));
                productTable.addCell("Batch No.");
                productTable.addCell(nullToEmpty(product.getBatchNumber()));
                productTable.addCell("Storage");
                productTable.addCell(nullToEmpty(product.getStorageInstructions()));
                document.add(productTable);

                document.add(new Paragraph(" "));

                // Front/Back panel content
                document.add(new Paragraph("Front Panel").setBold());
                document.add(new Paragraph(nullToEmpty(label.getFrontPanelContent())));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Back Panel").setBold());
                document.add(new Paragraph(nullToEmpty(label.getBackPanelContent())));

                document.add(new Paragraph(" "));

                // Ingredients table
                List<Ingredient> ingredients = ingredientRepository.findByProductIdOrderByDisplayOrderAsc(product.getId());
                if (!ingredients.isEmpty()) {
                    document.add(new Paragraph("Ingredients (descending by ingoing weight)").setBold());
                    Table ingTable = new Table(UnitValue.createPercentArray(new float[]{70, 15, 15})).useAllAvailableWidth();
                    ingTable.addCell("Name");
                    ingTable.addCell("%");
                    ingTable.addCell("Allergen");
                    ingredients.stream()
                            .sorted(Comparator.comparing(Ingredient::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)))
                            .forEach(i -> {
                                ingTable.addCell(nullToEmpty(i.getName()));
                                ingTable.addCell(i.getPercentage() != null ? String.valueOf(i.getPercentage()) : "");
                                ingTable.addCell(Boolean.TRUE.equals(i.getIsAllergen()) ? "Yes" : "No");
                            });
                    document.add(ingTable);
                }

                document.add(new Paragraph(" "));

                // Nutrition facts
                NutritionFact nf = nutritionFactRepository.findByProductId(product.getId()).orElse(null);
                if (nf != null) {
                    document.add(new Paragraph("Nutrition Facts (per serving)").setBold());
                    Table nfTable = new Table(UnitValue.createPercentArray(new float[]{50, 50})).useAllAvailableWidth();
                    addPair(nfTable, "Serving Size", toUnit(nf.getServingSize(), nf.getServingSizeUnit()));
                    addPair(nfTable, "Energy", toVal(nf.getEnergy()));
                    addPair(nfTable, "Protein", toVal(nf.getProtein()));
                    addPair(nfTable, "Total Fat", toVal(nf.getTotalFat()));
                    addPair(nfTable, "Saturated Fat", toVal(nf.getSaturatedFat()));
                    addPair(nfTable, "Trans Fat", toVal(nf.getTransFat()));
                    addPair(nfTable, "Carbohydrates", toVal(nf.getCarbohydrates()));
                    addPair(nfTable, "Total Sugars", toVal(nf.getTotalSugars()));
                    addPair(nfTable, "Added Sugars", toVal(nf.getAddedSugars()));
                    addPair(nfTable, "Dietary Fiber", toVal(nf.getDietaryFiber()));
                    addPair(nfTable, "Sodium", toVal(nf.getSodium()));
                    document.add(nfTable);
                }
            }

            label.setExportedFilePath(output.toString());
            labelRepository.save(label);
            return Files.readAllBytes(output);
        } catch (IOException e) {
            throw new RuntimeException("Failed to export PDF", e);
        }
    }

    private static void addPair(Table table, String key, String value) {
        table.addCell(key);
        table.addCell(value);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String toVal(Double v) { return v == null ? "" : String.valueOf(v); }

    private static String toUnit(Double v, String unit) {
        if (v == null) return "";
        return unit == null ? String.valueOf(v) : v + " " + unit;
    }

    public byte[] generateBarcodePng(String contents, int width, int height) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(contents, BarcodeFormat.CODE_128, width, height);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate barcode", e);
        }
    }
}


