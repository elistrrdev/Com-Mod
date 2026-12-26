package dev.elistrr.com.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProfileData {
    public String name = "Default";
    public boolean compactView = false;
    public List<String> favorites = new ArrayList<String>();
    public Map<String, Boolean> moduleEnabled = new LinkedHashMap<String, Boolean>();
    public ComSettings settings = new ComSettings();
    public ModuleConfigs moduleConfigs = new ModuleConfigs();
}