package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.SystemSetting;

import java.util.List;

public interface SystemSettingService {

    String getSettingValue(String key);

    long getLongSettingValue(String key);

    SystemSetting updateSetting(String key, String value);

    List<SystemSetting> getAllSettings();

    void defaultSettings();
}
