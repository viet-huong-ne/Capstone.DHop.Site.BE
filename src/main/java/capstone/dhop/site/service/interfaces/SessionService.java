package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.nosql.Session;

public interface SessionService {

    Session create(Session session);

    void deleteSession(String sessionId);
}
