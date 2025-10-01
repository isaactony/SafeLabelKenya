package com.safelabel.service;

import com.safelabel.dto.request.LabelRequest;
import com.safelabel.dto.response.LabelResponse;
import com.safelabel.exception.ResourceNotFoundException;
import com.safelabel.model.Label;
import com.safelabel.model.LabelTemplate;
import com.safelabel.model.Product;
import com.safelabel.repository.LabelRepository;
import com.safelabel.repository.LabelTemplateRepository;
import com.safelabel.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LabelService {

    private final ProductRepository productRepository;
    private final LabelRepository labelRepository;
    private final LabelTemplateRepository labelTemplateRepository;

    @Transactional
    public LabelResponse create(Long userId, LabelRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }

        Label label = new Label();
        label.setProduct(product);
        label.setVersion(request.getVersion());
        label.setFrontPanelContent(request.getFrontPanelContent());
        label.setBackPanelContent(request.getBackPanelContent());
        label.setTemplateName(request.getTemplateName());
        if (request.getTemplateId() != null) {
            LabelTemplate template = labelTemplateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Template not found"));
            label.setTemplate(template);
        }
        label = labelRepository.save(label);
        return toResponse(label);
    }

    @Transactional(readOnly = true)
    public LabelResponse get(Long userId, Long id) {
        Label label = labelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));
        if (!label.getProduct().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Label not found");
        }
        return toResponse(label);
    }

    private LabelResponse toResponse(Label label) {
        LabelResponse r = new LabelResponse();
        r.setId(label.getId());
        r.setVersion(label.getVersion());
        r.setFrontPanelContent(label.getFrontPanelContent());
        r.setBackPanelContent(label.getBackPanelContent());
        r.setTemplateName(label.getTemplateName());
        r.setStatus(label.getStatus());
        r.setRequiresFrontOfPackWarning(label.getRequiresFrontOfPackWarning());
        r.setApproved(label.getApproved());
        r.setApprovedBy(label.getApprovedBy());
        r.setReviewComments(label.getReviewComments());
        r.setExportedFilePath(label.getExportedFilePath());
        r.setProductId(label.getProduct() != null ? label.getProduct().getId() : null);
        r.setCreatedAt(label.getCreatedAt());
        r.setUpdatedAt(label.getUpdatedAt());
        return r;
    }
}


