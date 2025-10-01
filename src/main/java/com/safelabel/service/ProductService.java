package com.safelabel.service;

import com.safelabel.dto.request.IngredientRequest;
import com.safelabel.dto.request.NutritionFactRequest;
import com.safelabel.dto.request.ProductRequest;
import com.safelabel.dto.response.ProductResponse;
import com.safelabel.dto.response.IngredientResponse;
import com.safelabel.dto.response.NutritionFactResponse;
import com.safelabel.exception.ResourceNotFoundException;
import com.safelabel.model.*;
import com.safelabel.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;
    private final NutritionFactRepository nutritionFactRepository;

    @Transactional
    public ProductResponse create(Long userId, ProductRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Product product = new Product();
        applyProductFields(product, request);
        product.setUser(user);
        product = productRepository.save(product);

        if (request.getIngredients() != null) {
            int order = 1;
            for (IngredientRequest ir : request.getIngredients()) {
                Ingredient ingredient = toIngredient(ir);
                if (ingredient.getDisplayOrder() == null) {
                    ingredient.setDisplayOrder(order++);
                }
                ingredient.setProduct(product);
                ingredientRepository.save(ingredient);
                product.getIngredients().add(ingredient);
            }
        }

        if (request.getNutritionFact() != null) {
            NutritionFact nf = toNutritionFact(request.getNutritionFact());
            nf.setProduct(product);
            nutritionFactRepository.save(nf);
            product.setNutritionFact(nf);
        }

        return toResponse(productRepository.findById(product.getId()).orElseThrow());
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long userId, Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listMine(Long userId) {
        return productRepository.findByUserId(userId).stream()
                .sorted(Comparator.comparing(Product::getCreatedAt).reversed())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse update(Long userId, Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }

        applyProductFields(product, request);
        productRepository.save(product);

        // Replace ingredients
        if (request.getIngredients() != null) {
            ingredientRepository.findByProductId(product.getId()).forEach(ingredientRepository::delete);
            int order = 1;
            for (IngredientRequest ir : request.getIngredients()) {
                Ingredient ingredient = toIngredient(ir);
                if (ingredient.getDisplayOrder() == null) {
                    ingredient.setDisplayOrder(order++);
                }
                ingredient.setProduct(product);
                ingredientRepository.save(ingredient);
            }
        }

        // Replace nutrition facts
        if (request.getNutritionFact() != null) {
            nutritionFactRepository.findByProductId(product.getId())
                    .ifPresent(nutritionFactRepository::delete);
            NutritionFact nf = toNutritionFact(request.getNutritionFact());
            nf.setProduct(product);
            nutritionFactRepository.save(nf);
        }

        return toResponse(productRepository.findById(product.getId()).orElseThrow());
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }
        productRepository.delete(product);
    }

    private void applyProductFields(Product product, ProductRequest request) {
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setBrand(request.getBrand());
        product.setManufacturerName(request.getManufacturerName());
        product.setManufacturerAddress(request.getManufacturerAddress());
        product.setManufacturerCountry(request.getManufacturerCountry());
        product.setNetWeight(request.getNetWeight());
        product.setNetWeightUnit(request.getNetWeightUnit());
        product.setStorageInstructions(request.getStorageInstructions());
        product.setBatchNumber(request.getBatchNumber());
        product.setProductionDate(request.getProductionDate());
        product.setExpiryDate(request.getExpiryDate());
        product.setShelfLifeDays(request.getShelfLifeDays());
        product.setTargetJurisdictions(request.getTargetJurisdictions());
        product.setClaims(request.getClaims());
        product.setContainsGMO(Boolean.TRUE.equals(request.getContainsGMO()));
        product.setIsImported(Boolean.TRUE.equals(request.getIsImported()));
    }

    private Ingredient toIngredient(IngredientRequest ir) {
        Ingredient i = new Ingredient();
        i.setName(ir.getName());
        i.setPercentage(ir.getPercentage());
        i.setDisplayOrder(ir.getDisplayOrder());
        i.setIsAllergen(Boolean.TRUE.equals(ir.getIsAllergen()));
        i.setIsAdditive(Boolean.TRUE.equals(ir.getIsAdditive()));
        i.setAdditiveCode(ir.getAdditiveCode());
        i.setIsCompound(Boolean.TRUE.equals(ir.getIsCompound()));
        i.setCompoundIngredients(ir.getCompoundIngredients());
        return i;
    }

    private NutritionFact toNutritionFact(NutritionFactRequest nr) {
        NutritionFact nf = new NutritionFact();
        nf.setServingSize(nr.getServingSize());
        nf.setServingSizeUnit(nr.getServingSizeUnit());
        nf.setEnergy(nr.getEnergy());
        nf.setProtein(nr.getProtein());
        nf.setTotalFat(nr.getTotalFat());
        nf.setSaturatedFat(nr.getSaturatedFat());
        nf.setTransFat(nr.getTransFat());
        nf.setCarbohydrates(nr.getCarbohydrates());
        nf.setTotalSugars(nr.getTotalSugars());
        nf.setAddedSugars(nr.getAddedSugars());
        nf.setDietaryFiber(nr.getDietaryFiber());
        nf.setSodium(nr.getSodium());
        nf.setCalcium(nr.getCalcium());
        nf.setIron(nr.getIron());
        nf.setVitaminA(nr.getVitaminA());
        nf.setVitaminC(nr.getVitaminC());
        nf.setVitaminD(nr.getVitaminD());
        nf.setPotassium(nr.getPotassium());
        nf.setAdditionalNutrients(nr.getAdditionalNutrients());
        return nf;
    }

    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setCategory(p.getCategory());
        r.setBrand(p.getBrand());
        r.setManufacturerName(p.getManufacturerName());
        r.setManufacturerAddress(p.getManufacturerAddress());
        r.setManufacturerCountry(p.getManufacturerCountry());
        r.setNetWeight(p.getNetWeight());
        r.setNetWeightUnit(p.getNetWeightUnit());
        r.setStorageInstructions(p.getStorageInstructions());
        r.setBatchNumber(p.getBatchNumber());
        r.setProductionDate(p.getProductionDate());
        r.setExpiryDate(p.getExpiryDate());
        r.setShelfLifeDays(p.getShelfLifeDays());
        r.setTargetJurisdictions(p.getTargetJurisdictions());
        r.setClaims(p.getClaims());
        r.setContainsGMO(p.getContainsGMO());
        r.setIsImported(p.getIsImported());
        if (p.getIngredients() != null) {
            List<IngredientResponse> ir = p.getIngredients().stream()
                    .sorted(Comparator.comparing(Ingredient::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)))
                    .map(i -> {
                        IngredientResponse x = new IngredientResponse();
                        x.setId(i.getId());
                        x.setName(i.getName());
                        x.setPercentage(i.getPercentage());
                        x.setDisplayOrder(i.getDisplayOrder());
                        x.setIsAllergen(i.getIsAllergen());
                        x.setIsAdditive(i.getIsAdditive());
                        x.setAdditiveCode(i.getAdditiveCode());
                        x.setIsCompound(i.getIsCompound());
                        x.setCompoundIngredients(i.getCompoundIngredients());
                        return x;
                    }).toList();
            r.setIngredients(ir);
        }
        if (p.getNutritionFact() != null) {
            NutritionFact nf = p.getNutritionFact();
            NutritionFactResponse nfr = new NutritionFactResponse();
            nfr.setId(nf.getId());
            nfr.setServingSize(nf.getServingSize());
            nfr.setServingSizeUnit(nf.getServingSizeUnit());
            nfr.setEnergy(nf.getEnergy());
            nfr.setProtein(nf.getProtein());
            nfr.setTotalFat(nf.getTotalFat());
            nfr.setSaturatedFat(nf.getSaturatedFat());
            nfr.setTransFat(nf.getTransFat());
            nfr.setCarbohydrates(nf.getCarbohydrates());
            nfr.setTotalSugars(nf.getTotalSugars());
            nfr.setAddedSugars(nf.getAddedSugars());
            nfr.setDietaryFiber(nf.getDietaryFiber());
            nfr.setSodium(nf.getSodium());
            nfr.setCalcium(nf.getCalcium());
            nfr.setIron(nf.getIron());
            nfr.setVitaminA(nf.getVitaminA());
            nfr.setVitaminC(nf.getVitaminC());
            nfr.setVitaminD(nf.getVitaminD());
            nfr.setPotassium(nf.getPotassium());
            nfr.setAdditionalNutrients(nf.getAdditionalNutrients());
            r.setNutritionFact(nfr);
        }
        r.setCreatedAt(p.getCreatedAt());
        r.setUpdatedAt(p.getUpdatedAt());
        return r;
    }
}


