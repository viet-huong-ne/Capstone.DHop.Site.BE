package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import java.util.List;

public interface PerformanceService {

    ResponseData submitPerformance(PerformanceRequest request);

    List<PerformanceResponse> getAllPerformanceOfChoreography(long choreographyId);

    ResponseData updatePerformance(long id, PerformanceRequest request);

    ResponseData flagPerformance(long id);

    ResponseData deletePerformance(long id);

    List<PerformanceResponse> getAllPerformanceOfDancer(long dancerId);

    List<PerformanceResponse> getMyPerformances();

    ResponseData resubmitPerformance(long id);

    ResponseData reviewPerformance(long id, String action);

    List<PerformanceResponse> getAllPendingPerformances();
}
