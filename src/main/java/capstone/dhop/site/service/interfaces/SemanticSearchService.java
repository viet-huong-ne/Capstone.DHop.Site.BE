package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat_box.SearchCriteria;
import capstone.dhop.site.dto.response.chat_box.ChoreographerChatResponse;
import capstone.dhop.site.dto.response.chat_box.DanceChatResponse;
import java.util.List;

public interface SemanticSearchService {

    List<ChoreographerChatResponse> retrieveChoreographer(String question);

    List<DanceChatResponse> retrieveDancer(String query);

    List<ChoreographerChatResponse> retrieveChoreographerWithCriteria(SearchCriteria criteria);

    List<DanceChatResponse> retrieveDancerWithCriteria(SearchCriteria criteria);
}
