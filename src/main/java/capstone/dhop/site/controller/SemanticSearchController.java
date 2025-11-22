package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j(topic = "Semantic Search Controller")
class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    @GetMapping("/search")
    ResponseEntity<List<ResponseData>> search(
            @RequestParam String query
    ) {

        List<Document> docs = semanticSearchService.executeSemanticSearch(query);

        List<ResponseData> results = docs.stream().map(doc -> ResponseData.builder()
                .code(null)
                .message(doc.getText())
                .result(null)
                .build()).toList();

        return ResponseEntity.ok(results);
    }
}
