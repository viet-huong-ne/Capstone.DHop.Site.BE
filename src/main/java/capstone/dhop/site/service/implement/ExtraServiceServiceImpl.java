package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.extra_service.*;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.ExtraServiceRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ExtraServiceService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Extra Service")
class ExtraServiceServiceImpl implements ExtraServiceService {
    private final UserRepository userRepository;
    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final ExtraServiceRepository extraServiceRepository;
    private final ModelMapper modelMapper;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;

    @Override
    public List<ExtraServiceResponse> getExtraServiceOfDancerOrChoreographer(Long userId) {
        List<ExtraService> extraServices =
                (userId != null) ? extraServiceRepository.findByUserId(userId) : extraServiceRepository.findAll();

        List<ExtraServiceResponse> responses = extraServices.stream()
                .map(es -> modelMapper.map(es, ExtraServiceResponse.class))
                .collect(Collectors.toList());
        return responses;
    }

    @Override
    public List<ExtraServiceResponse> createExtraServices(CreateExtraServiceRequest request) {
        User user = userRepository
                .findUserById(request.getUserId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<ExtraService> extraServices = new ArrayList<>();

        for (ExtraServiceRequest esReq : request.getExtraServices()) {
            ExtraService extraService = modelMapper.map(esReq, ExtraService.class);
            extraService.setStatus(statusHelperService.get(StatusEnum.ACTIVE));
            if (user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.DANCER)) {
                Dancer dancer = dancerRepository
                        .findByUserId(request.getUserId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
                extraService.setDancer(dancer);
            } else if (user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.CHOREOGRAPHY)) {
                Choreography choreography = choreographyRepository
                        .findByUserId(request.getUserId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
                extraService.setChoreography(choreography);
            }

            extraServices.add(extraService);
        }

        List<ExtraService> saved = extraServiceRepository.saveAll(extraServices);
        return saved.stream()
                .map(es -> modelMapper.map(es, ExtraServiceResponse.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ExtraServiceResponse> updateExtraServices(UpdateExtraServiceListRequest request) {
        List<ExtraServiceResponse> responses = new ArrayList<>();

        for (UpdateExtraServiceRequest updateReq : request.getUpdates()) {
            ExtraService extraService = extraServiceRepository
                    .findById(updateReq.getId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

            boolean changed = false;

            if (updateReq.getName() != null && !updateReq.getName().equals(extraService.getName())) {
                extraService.setName(updateReq.getName());
                changed = true;
            }
            if (updateReq.getDescription() != null
                    && !updateReq.getDescription().equals(extraService.getDescription())) {
                extraService.setDescription(updateReq.getDescription());
                changed = true;
            }
            if (updateReq.getPrice() != null && updateReq.getPrice().compareTo(extraService.getPrice()) != 0) {
                extraService.setPrice(updateReq.getPrice());
                changed = true;
            }

            if (changed) {
                ExtraService updated = extraServiceRepository.save(extraService);
                responses.add(modelMapper.map(updated, ExtraServiceResponse.class));
            } else {
                responses.add(modelMapper.map(extraService, ExtraServiceResponse.class));
            }
        }

        return responses;
    }

    @Override
    public void deleteExtraServices(DeleteExtraServiceRequest request) {
        extraServiceRepository.deleteAllById(request.getIds());
    }
}
