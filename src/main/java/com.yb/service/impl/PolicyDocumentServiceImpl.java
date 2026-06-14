package com.yb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.dao.PolicyDocumentDao;
import com.yb.entity.PolicyDocumentEntity;
import com.yb.service.PolicyDocumentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("policyDocumentService")
public class PolicyDocumentServiceImpl extends ServiceImpl<PolicyDocumentDao, PolicyDocumentEntity> implements PolicyDocumentService {

    @Override
    public List<PolicyDocumentEntity> getActiveDocuments() {
        return baseMapper.selectList(new QueryWrapper<PolicyDocumentEntity>().eq("status", "active"));
    }

    @Override
    public List<PolicyDocumentEntity> getByCategory(String category) {
        return baseMapper.selectList(new QueryWrapper<PolicyDocumentEntity>().eq("category", category).eq("status", "active"));
    }

    @Override
    public void syncToVectorStore(Long documentId) {
        // 由 RAGService 调用 ChromaDB 实现
    }
}
