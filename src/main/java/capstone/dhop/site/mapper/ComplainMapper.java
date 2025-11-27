package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.complain.ComplainResponse;
import capstone.dhop.site.model.Complain;
import org.springframework.stereotype.Component;

@Component
public class ComplainMapper {
    public static ComplainResponse build(Complain complain, String currentUser) {
        //        return ComplainResponse.builder()
        //                .content(complain.getContent())
        //                .complainPersonName(currentUser)
        //                .complain(complain.getTime())
        //                .build();
        return null;
    }
}
