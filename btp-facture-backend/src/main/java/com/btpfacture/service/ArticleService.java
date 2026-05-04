package com.btpfacture.service;

import com.btpfacture.dto.request.ArticleRequest;
import com.btpfacture.dto.response.ArticleResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.Article;
import com.btpfacture.entity.Tenant;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.ArticleMapper;
import com.btpfacture.repository.ArticleRepository;
import com.btpfacture.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final TenantRepository tenantRepository;
    private final ArticleMapper articleMapper;

    public PageResponse<ArticleResponse> findAll(Long tenantId, String search, Pageable pageable) {
        var page = (search != null && !search.isBlank())
                ? articleRepository.searchByTenantId(tenantId, search, pageable)
                : articleRepository.findAllByTenantIdAndActifTrue(tenantId, pageable);
        return PageResponse.of(page.map(articleMapper::toResponse));
    }

    public ArticleResponse findById(Long articleId, Long tenantId) {
        return articleMapper.toResponse(getArticleOfTenant(articleId, tenantId));
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request, Long tenantId) {
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Article article = articleMapper.toEntity(request);
        article.setTenant(tenant);
        return articleMapper.toResponse(articleRepository.save(article));
    }

    @Transactional
    public ArticleResponse update(Long articleId, ArticleRequest request, Long tenantId) {
        Article article = getArticleOfTenant(articleId, tenantId);
        articleMapper.updateEntity(request, article);
        return articleMapper.toResponse(articleRepository.save(article));
    }

    @Transactional
    public void delete(Long articleId, Long tenantId) {
        Article article = getArticleOfTenant(articleId, tenantId);
        article.setActif(false);
        articleRepository.save(article);
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private Article getArticleOfTenant(Long articleId, Long tenantId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", articleId));
        if (!article.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Article", "id", articleId);
        }
        return article;
    }
}
