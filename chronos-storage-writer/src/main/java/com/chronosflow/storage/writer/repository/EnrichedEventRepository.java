package com.chronosflow.storage.writer.repository;

import com.chronosflow.storage.writer.document.EnrichedEventDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrichedEventRepository extends ElasticsearchRepository<EnrichedEventDocument, String> {
}
