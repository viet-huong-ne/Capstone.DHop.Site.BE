package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;

public interface PerformanceService {

    ResponseData submitPerformance(PerformanceRequest request);
}
