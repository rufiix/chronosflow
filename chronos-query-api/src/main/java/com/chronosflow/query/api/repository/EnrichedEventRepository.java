package com.chronosflow.query.api.repository;

import com.chronosflow.query.api.document.EnrichedEventDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrichedEventRepository extends ElasticsearchRepository<EnrichedEventDocument, String> {
    List<EnrichedEventDocument> findByUserId(String userId);
}
