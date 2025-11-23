package capstone.dhop.site.event;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class MetaDataEvent extends ApplicationEvent {
    private final Dancer dancer;
    private final Choreography choreography;

    public MetaDataEvent(Object source, Dancer dancer, Choreography choreography) {
        super(source);
        this.dancer = dancer;
        this.choreography = choreography;
    }
}
