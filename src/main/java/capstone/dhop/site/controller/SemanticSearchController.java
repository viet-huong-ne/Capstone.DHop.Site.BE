package capstone.dhop.site.controller;

import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/semantic-search")
class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    @GetMapping("/search")
    public ResponseEntity<List<Document>> search(@RequestParam("q") String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<Document> results = semanticSearchService.searchChoreographer(query);

        return ResponseEntity.ok(results);
    }
}
