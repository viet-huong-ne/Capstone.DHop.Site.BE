package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;

import java.util.List;

public interface SemanticSearchService {

    List<ChoreographerResponse> retrieveChoreographer(String query);

    List<DancerResponse> retrieveDancer(String query);

}
