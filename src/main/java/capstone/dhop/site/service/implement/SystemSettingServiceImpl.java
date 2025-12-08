package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.SystemSettingConstant;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.SystemSetting;
import capstone.dhop.site.repository.SystemSettingRepository;
import capstone.dhop.site.service.interfaces.SystemSettingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "System Setting Service")
class SystemSettingServiceImpl implements SystemSettingService {

    private final SystemSettingRepository systemSettingRepository;

    @Override
    public long getLongSettingValue(String key) {
        try {
            String val = getSettingValue(key);
            return Long.parseLong(val);
        } catch (Exception e) {
            throw new RuntimeException("Invalid long value for key: " + key);
        }
    }

    @Override
    public String getSettingValue(String key) {
        return systemSettingRepository
                .findByKey(key)
                .map(SystemSetting::getValue)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SYSTEM_VALUE_NOT_FOUND));
    }

    @Override
    public SystemSetting updateSetting(String key, String value) {
        SystemSetting setting = systemSettingRepository
                .findByKey(key)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SYSTEM_VALUE_NOT_FOUND));

        setting.setValue(value);
        return systemSettingRepository.save(setting);
    }

    @Override
    public List<SystemSetting> getAllSettings() {
        return systemSettingRepository.findAll();
    }

    @Override
    public void defaultSettings() {
        SystemSettingConstant.DEFAULT_CONFIGS.forEach((key, defaultValue) -> {
            if (systemSettingRepository.findByKey(key).isEmpty()) {

                SystemSetting newSetting = SystemSetting.builder()
                        .key(key)
                        .value(defaultValue)
                        .description("Default system setting")
                        .build();

                systemSettingRepository.save(newSetting);
            }
        });
    }
}
