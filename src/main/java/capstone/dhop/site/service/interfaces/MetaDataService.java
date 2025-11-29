package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;

public interface MetaDataService {
    void syncDancerToMetaData(Dancer dancer);

    void syncChoreographerToMetaData(Choreography choreography);

    void syncAllDancerToMetaData();

    void syncAllChoreographerToMetaData();
}
