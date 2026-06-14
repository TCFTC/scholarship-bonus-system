package com.yb.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.entity.PolicyDocumentEntity;
import java.util.List;

public interface PolicyDocumentService extends IService<PolicyDocumentEntity> {

    List<PolicyDocumentEntity> getActiveDocuments();

    List<PolicyDocumentEntity> getByCategory(String category);

    void syncToVectorStore(Long documentId);
}
