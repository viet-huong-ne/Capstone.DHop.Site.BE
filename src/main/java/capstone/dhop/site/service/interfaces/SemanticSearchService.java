package capstone.dhop.site.service.interfaces;

import org.springframework.ai.document.Document;

import java.util.List;

public interface SemanticSearchService {

    List<Document> executeSemanticSearch(String query);

}
