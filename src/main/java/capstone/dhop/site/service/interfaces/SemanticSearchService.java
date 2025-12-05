package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;

import java.util.List;

public interface SemanticSearchService {

    List<?> retrieveDancerOrChoreographer(String query);

    List<ChoreographerResponse> retrieveChoreographer(String question);

    List<DancerResponse> retrieveDancer(String query);

}
