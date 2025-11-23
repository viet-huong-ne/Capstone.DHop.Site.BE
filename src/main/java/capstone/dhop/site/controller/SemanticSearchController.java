package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequiredArgsConstructor
@RequestMapping("/semantic")
@Tag(name = "Semantic Search Controller")
@Slf4j(topic = "Semantic Search Controller")
class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    @GetMapping("/choreographer")
    ResponseEntity<ResponseData> searchChoreographer(@RequestParam String query) {

        List<ChoreographerResponse> choreographers = semanticSearchService.retrieveChoreographer(query);

        return ok(
                ResponseData
                        .builder()
                        .code(200)
                        .message("Tìm thấy " + choreographers.size() + " biên đạo phù hợp")
                        .result(choreographers)
                        .build()
        );
    }

    @GetMapping("/dancer")
    ResponseEntity<ResponseData> searchDancer(@RequestParam String query) {

        List<DancerResponse> retrieveDancer = semanticSearchService.retrieveDancer(query);

        return ok(
                ResponseData
                        .builder()
                        .code(200)
                        .message("Tìm thấy " + retrieveDancer.size() + " nhóm nhảy phù hợp")
                        .result(retrieveDancer)
                        .build()
        );
    }
}
