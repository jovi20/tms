package com.ruoyi.web.controller.chengyun;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityLimit;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityRel;
import com.ruoyi.chengyun.domain.CyCompanyPolicyConfig;
import com.ruoyi.chengyun.domain.CyCompanyTravelCategory;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityLimitMapper;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityRelMapper;
import com.ruoyi.chengyun.mapper.CyCompanyTravelCategoryMapper;
import com.ruoyi.chengyun.service.ICyCompanyPolicyConfigService;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.system.service.ISysDictTypeService;

/**
 * 政策配置Controller
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/chengyun/policy")
public class PolicyConfigController extends BaseController
{
    private static final String TRAVEL_CATEGORY_DICT_TYPE = "cl_reimb_category";

    private String prefix = "chengyun/policy";

    @Autowired
    private ICyCompanyPolicyConfigService policyConfigService;

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    @Autowired
    private CyCompanyPolicyCityLimitMapper cityLimitMapper;

    @Autowired
    private CyCompanyPolicyCityRelMapper cityRelMapper;

    @Autowired
    private CyCompanyTravelCategoryMapper travelCategoryMapper;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @RequiresPermissions("chengyun:policy:view")
    @GetMapping()
    public String policy()
    {
        return prefix + "/policy";
    }

    /**
     * 查询企业列表（用于政策配置）
     */
    @PostMapping("/list")
    @RequiresPermissions("chengyun:policy:list")
    @ResponseBody
    public TableDataInfo list(CyCompanyInfoBasic company)
    {
        startPage();
        // 从从库查询企业列表，状态为normal的企业
        List<CyCompanyInfoBasic> companyList = companyInfoService.selectCyCompanyInfoBasicList(company);

        for (CyCompanyInfoBasic companyInfo : companyList)
        {
            // 查询该企业是否有政策配置（检查是否有配置了具体政策的类目）
            CyCompanyPolicyConfig policyConfig = policyConfigService.selectByCompanyAndReimbType(companyInfo.getId(), "travel");
            boolean isConfigured = false;
            
            if (policyConfig != null)
            {
                // policy_config存在，检查是否有配置了具体政策的类目
                isConfigured = true;
            }
            companyInfo.setIsConfigured(isConfigured);

        }
        return getDataTable(companyList);
    }

    /**
     * 配置页面
     */
    @GetMapping("/config/{companyId}")
    public String config(@PathVariable("companyId") String companyId, ModelMap mmap)
    {
        mmap.put("companyId", companyId);
        
        // 查询企业名称
        CyCompanyInfoBasic company = companyInfoService.selectCompanyById(companyId);
        if (company != null)
        {
            mmap.put("companyName", company.getCompanyName());
        }
        
        return prefix + "/config";
    }

    /**
     * 查询配置状态
     */
    @PostMapping("/getConfigStatus")
    @ResponseBody
    public AjaxResult getConfigStatus(@RequestParam String companyId, @RequestParam String reimbType, @RequestParam(required = false) String reimbCategory)
    {
        Map<String, Object> result = new HashMap<>();
        
        if (StringUtils.isNotEmpty(reimbCategory))
        {
            // 从 travel_category 表查询类目配置
            CyCompanyTravelCategory category = travelCategoryMapper.selectByCompanyAndCategory(companyId, reimbCategory);
            
            if (category != null)
            {
                result.put("configured", true);
                result.put("configType", category.getConfigType());
                result.put("amount", category.getAmount());
                result.put("limitType", category.getLimitType());
                result.put("unifiedLimit", category.getUnifiedLimit());
                result.put("reimbCategory", category.getCategoryCode());
                result.put("noLimit", "transport".equals(category.getCategoryCode()));
                
                // 如果是城市限额，加载城市限额明细
                if ("2".equals(category.getConfigType()) && "2".equals(category.getLimitType()))
                {
                    List<CyCompanyPolicyCityLimit> cityLimits = cityLimitMapper.selectByPolicyId(category.getId());
                    List<Map<String, Object>> cityLimitsList = new ArrayList<>();
                    
                    for (CyCompanyPolicyCityLimit limit : cityLimits)
                    {
                        Map<String, Object> limitMap = new HashMap<>();
                        limitMap.put("cityTypeName", limit.getCityTypeName());
                        limitMap.put("cityTypeCode", limit.getCityTypeCode());
                        limitMap.put("limitAmount", limit.getLimitAmount());
                        limitMap.put("sortOrder", limit.getSortOrder());
                        
                        // 加载该城市类型关联的城市
                        List<CyCompanyPolicyCityRel> cityRels = cityRelMapper.selectByCityLimitId(limit.getId());
                        List<Map<String, String>> cities = new ArrayList<>();
                        for (CyCompanyPolicyCityRel rel : cityRels)
                        {
                            Map<String, String> cityMap = new HashMap<>();
                            cityMap.put("cityCode", rel.getCityCode());
                            cityMap.put("cityName", rel.getCityName());
                            cities.add(cityMap);
                        }
                        limitMap.put("cities", cities);
                        
                        cityLimitsList.add(limitMap);
                    }
                    
                    result.put("cityLimits", cityLimitsList);
                }
            }
            else
            {
                result.put("configured", false);
            }
        }
        else
        {
            // 查询 policy_config 表是否存在
            CyCompanyPolicyConfig config = policyConfigService.selectByCompanyAndReimbType(companyId, reimbType);
            
            if (config == null)
            {
                // policy_config不存在，肯定未配置
                result.put("configured", false);
            }
            else
            {
                // policy_config存在，检查是否有配置了具体政策的类目
                List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
                boolean hasConfiguredCategory = false;
                
                for (CyCompanyTravelCategory category : categories)
                {
                    if ("transport".equals(category.getCategoryCode()))
                    {
                        continue;
                    }
                    // 只要有任意一个类目配置了config_type，就算已配置
                    if (StringUtils.isNotEmpty(category.getConfigType()))
                    {
                        hasConfiguredCategory = true;
                        break;
                    }
                }
                
                result.put("configured", hasConfiguredCategory);
            }
        }
        
        return AjaxResult.success(result);
    }

    /**
     * 保存配置
     */
    @Log(title = "政策配置", businessType = BusinessType.UPDATE)
    @PostMapping("/save")
    @RequiresPermissions("chengyun:policy:edit")
    @ResponseBody
    public AjaxResult saveSave(@RequestBody JSONObject jsonData)
    {
        try
        {
            String companyId = jsonData.getString("companyId");
            String reimbType = jsonData.getString("reimbType");
            String reimbCategory = jsonData.getString("reimbCategory");
            String configType = jsonData.getString("configType");
            
            // 参数校验
            if (StringUtils.isEmpty(companyId)) {
                return AjaxResult.error("企业ID不能为空");
            }
            if (StringUtils.isEmpty(reimbType)) {
                return AjaxResult.error("报销类型不能为空");
            }
            if (StringUtils.isEmpty(reimbCategory)) {
                return AjaxResult.error("差旅类目不能为空");
            }
            if ("transport".equals(reimbCategory)) {
                return AjaxResult.error("交通费按票据金额报销，无需配置政策");
            }

            Map<String, SysDictData> categoryDictMap = getTravelCategoryDictMap();
            SysDictData categoryDict = categoryDictMap.get(reimbCategory);
            if (categoryDict == null) {
                return AjaxResult.error("差旅类目无效或已停用：" + reimbCategory);
            }
            
            logger.info("保存政策配置 - companyId: {}, reimbType: {}, reimbCategory: {}", companyId, reimbType, reimbCategory);
            
            // 1. 先保存或获取 policy_config 记录（只存 company_id + reimb_type）
            CyCompanyPolicyConfig existPolicy = policyConfigService.selectByCompanyAndReimbType(companyId, reimbType);
            String policyId;
            
            if (existPolicy != null)
            {
                policyId = existPolicy.getId();
            }
            else
            {
                // 创建新的政策配置记录
                CyCompanyPolicyConfig newPolicy = new CyCompanyPolicyConfig();
                newPolicy.setId(IdUtils.fastSimpleUUID());
                newPolicy.setCompanyId(companyId);
                newPolicy.setReimbType(reimbType);
                policyConfigService.insertCyCompanyPolicyConfig(newPolicy);
                policyId = newPolicy.getId();
            }
            
            // 2. 保存或更新 travel_category 记录（存储类目的具体配置）
            CyCompanyTravelCategory existCategory = travelCategoryMapper.selectByCompanyAndCategory(companyId, reimbCategory);
            
            CyCompanyTravelCategory travelCategory = new CyCompanyTravelCategory();
            if (existCategory != null)
            {
                travelCategory.setId(existCategory.getId());
            }
            else
            {
                travelCategory.setId(IdUtils.fastSimpleUUID());
            }
            
            travelCategory.setCompanyId(companyId);
            travelCategory.setPolicyId(policyId);
            travelCategory.setCategoryCode(reimbCategory);
            
            travelCategory.setCategoryName(categoryDict.getDictLabel());
            
            travelCategory.setConfigType(configType);
            travelCategory.setEnabled("1");  // 默认启用
            
            if ("1".equals(configType))
            {
                // 补助配置
                travelCategory.setAmount(jsonData.getBigDecimal("amount"));
            }
            else if ("2".equals(configType))
            {
                // 限额配置
                String limitType = jsonData.getString("limitType");
                travelCategory.setLimitType(limitType);
                
                if ("1".equals(limitType))
                {
                    // 统一限额
                    travelCategory.setUnifiedLimit(jsonData.getBigDecimal("unifiedLimit"));
                }
                else if ("2".equals(limitType))
                {
                    // 城市限额 - 保存到 city_limit 表
                    com.alibaba.fastjson.JSONArray cityLimitsArray = jsonData.getJSONArray("cityLimits");
                    if (cityLimitsArray != null && !cityLimitsArray.isEmpty())
                    {
                        saveCityLimits(travelCategory.getId(), cityLimitsArray, existCategory != null);
                    }
                }
            }
            
            int result;
            if (existCategory != null)
            {
                result = travelCategoryMapper.updateCyCompanyTravelCategory(travelCategory);
            }
            else
            {
                result = travelCategoryMapper.insertCyCompanyTravelCategory(travelCategory);
            }
            
            return toAjax(result);
        }
        catch (Exception e)
        {
            logger.error("保存政策配置失败", e);
            return AjaxResult.error("保存失败：" + e.getMessage());
        }
    }

    /**
     * 保存城市限额明细
     */
    private void saveCityLimits(String policyId, com.alibaba.fastjson.JSONArray cityLimitsArray, boolean isUpdate)
    {
        // 如果是更新，先删除旧数据
        if (isUpdate)
        {
            // 先查询旧的城市限额ID列表
            List<CyCompanyPolicyCityLimit> oldLimits = cityLimitMapper.selectByPolicyId(policyId);
            for (CyCompanyPolicyCityLimit oldLimit : oldLimits)
            {
                // 删除城市关联
                cityRelMapper.deleteByCityLimitId(oldLimit.getId());
            }
            // 删除城市限额
            cityLimitMapper.deleteByPolicyId(policyId);
        }
        
        for (int i = 0; i < cityLimitsArray.size(); i++)
        {
            com.alibaba.fastjson.JSONObject limitObj = cityLimitsArray.getJSONObject(i);
            
            // 创建城市限额记录
            CyCompanyPolicyCityLimit cityLimit = new CyCompanyPolicyCityLimit();
            cityLimit.setId(IdUtils.fastSimpleUUID());
            cityLimit.setCategoryId(policyId);
            cityLimit.setCityTypeName(limitObj.getString("cityTypeName"));
            cityLimit.setCityTypeCode(limitObj.getString("cityTypeCode"));
            cityLimit.setLimitAmount(limitObj.getBigDecimal("limitAmount"));
            cityLimit.setSortOrder(limitObj.getInteger("sortOrder"));
            
            // 插入城市限额
            cityLimitMapper.insertCyCompanyPolicyCityLimit(cityLimit);
            
            // 处理城市关联
            com.alibaba.fastjson.JSONArray citiesArray = limitObj.getJSONArray("cities");
            if (citiesArray != null && citiesArray.size() > 0)
            {
                java.util.List<CyCompanyPolicyCityRel> cityRels = new java.util.ArrayList<>();
                
                for (int j = 0; j < citiesArray.size(); j++)
                {
                    com.alibaba.fastjson.JSONObject cityObj = citiesArray.getJSONObject(j);
                    
                    CyCompanyPolicyCityRel cityRel = new CyCompanyPolicyCityRel();
                    cityRel.setId(IdUtils.fastSimpleUUID());
                    cityRel.setCityLimitId(cityLimit.getId());
                    cityRel.setCityCode(cityObj.getString("cityCode"));
                    cityRel.setCityName(cityObj.getString("cityName"));
                    
                    cityRels.add(cityRel);
                }
                
                // 批量插入城市关联
                if (!cityRels.isEmpty())
                {
                    cityRelMapper.batchInsertCityRel(cityRels);
                }
            }
        }
    }

    /**
     * 差旅报销配置页面
     */
    @GetMapping("/travel/{companyId}")
    public String travelConfig(@PathVariable("companyId") String companyId, 
                               @RequestParam(required = false) String reimbCategory,
                               ModelMap mmap)
    {
        mmap.put("companyId", companyId);
        mmap.put("reimbCategory", reimbCategory);
        
        // 查询企业名称
        CyCompanyInfoBasic company = companyInfoService.selectCompanyById(companyId);
        if (company != null)
        {
            mmap.put("companyName", company.getCompanyName());
        }
        
        // 从 travel_category 表查询类目配置
        CyCompanyTravelCategory category = null;
        if (StringUtils.isNotEmpty(reimbCategory))
        {
            category = travelCategoryMapper.selectByCompanyAndCategory(companyId, reimbCategory);
        }
        
        if (category != null)
        {
            mmap.put("config", category);
            
            // 如果是城市限额，加载城市限额明细并转为JSON
            if ("2".equals(category.getConfigType()) && "2".equals(category.getLimitType()))
            {
                List<CyCompanyPolicyCityLimit> cityLimits = cityLimitMapper.selectByPolicyId(category.getId());
                List<Map<String, Object>> cityLimitsList = new ArrayList<>();
                
                for (CyCompanyPolicyCityLimit limit : cityLimits)
                {
                    Map<String, Object> limitMap = new HashMap<>();
                    limitMap.put("cityTypeName", limit.getCityTypeName());
                    limitMap.put("cityTypeCode", limit.getCityTypeCode());
                    limitMap.put("limitAmount", limit.getLimitAmount());
                    limitMap.put("sortOrder", limit.getSortOrder());
                    
                    // 加载该城市类型关联的城市
                    List<CyCompanyPolicyCityRel> cityRels = cityRelMapper.selectByCityLimitId(limit.getId());
                    List<Map<String, String>> cities = new ArrayList<>();
                    for (CyCompanyPolicyCityRel rel : cityRels)
                    {
                        Map<String, String> cityMap = new HashMap<>();
                        cityMap.put("cityCode", rel.getCityCode());
                        cityMap.put("cityName", rel.getCityName());
                        cities.add(cityMap);
                    }
                    limitMap.put("cities", cities);
                    
                    cityLimitsList.add(limitMap);
                }
                
                // 将城市限额列表转为JSON字符串
                mmap.put("cityLimitsJson", com.alibaba.fastjson.JSON.toJSONString(cityLimitsList));
            }
        }
        else
        {
            mmap.put("config", null);
        }
        
        return prefix + "/travel";
    }

    /**
     * 获取差旅报销总类目选项
     */
    @GetMapping("/getTravelCategoryOptions")
    @ResponseBody
    public AjaxResult getTravelCategoryOptions()
    {
        List<SysDictData> dictList = dictTypeService.selectDictDataByType(TRAVEL_CATEGORY_DICT_TYPE);
        List<Map<String, Object>> result = new ArrayList<>();

        for (SysDictData dict : dictList)
        {
            Map<String, Object> map = new HashMap<>();
            map.put("categoryCode", dict.getDictValue());
            map.put("categoryName", dict.getDictLabel());
            map.put("sortOrder", dict.getDictSort());
            result.add(map);
        }

        return AjaxResult.success(result);
    }

    /**
     * 获取企业启用的类目列表
     */
    @PostMapping("/getEnabledCategories")
    @ResponseBody
    public AjaxResult getEnabledCategories(@RequestParam String companyId)
    {
        List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
        Map<String, SysDictData> categoryDictMap = getTravelCategoryDictMap();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (CyCompanyTravelCategory category : categories)
        {
            SysDictData categoryDict = categoryDictMap.get(category.getCategoryCode());
            if (categoryDict == null)
            {
                continue;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("categoryCode", category.getCategoryCode());
            map.put("categoryName", resolveTravelCategoryName(category.getCategoryCode(), categoryDictMap));
            map.put("sortOrder", categoryDict.getDictSort());
            map.put("configType", "transport".equals(category.getCategoryCode()) ? "2" : category.getConfigType());
            map.put("limitType", category.getLimitType());
            map.put("noLimit", "transport".equals(category.getCategoryCode()));
            result.add(map);
        }
        
        return AjaxResult.success(result);
    }

    /**
     * 保存启用的类目列表
     */
    @Log(title = "保存启用类目", businessType = BusinessType.UPDATE)
    @PostMapping("/saveEnabledCategories")
    @RequiresPermissions("chengyun:policy:edit")
    @ResponseBody
    public AjaxResult saveEnabledCategories(@RequestBody JSONObject jsonData)
    {
        try
        {
            String companyId = jsonData.getString("companyId");
            String reimbType = jsonData.getString("reimbType");  // 获取报销类型
            com.alibaba.fastjson.JSONArray categoriesArray = jsonData.getJSONArray("categories");
            Map<String, SysDictData> categoryDictMap = getTravelCategoryDictMap();

            if (categoriesArray != null && categoriesArray.size() > 0)
            {
                for (int i = 0; i < categoriesArray.size(); i++)
                {
                    com.alibaba.fastjson.JSONObject catObj = categoriesArray.getJSONObject(i);
                    String categoryCode = catObj.getString("categoryCode");
                    if (StringUtils.isEmpty(categoryCode))
                    {
                        return AjaxResult.error("差旅类目编码不能为空");
                    }
                    if (!categoryDictMap.containsKey(categoryCode))
                    {
                        return AjaxResult.error("差旅类目无效或已停用：" + categoryCode);
                    }
                }
            }
            
            // 1. 先保存或获取 policy_config 记录
            CyCompanyPolicyConfig existPolicy = policyConfigService.selectByCompanyAndReimbType(companyId, reimbType);
            String policyId;
            
            if (existPolicy != null)
            {
                policyId = existPolicy.getId();
            }
            else
            {
                // 创建新的政策配置记录
                CyCompanyPolicyConfig newPolicy = new CyCompanyPolicyConfig();
                newPolicy.setId(IdUtils.fastSimpleUUID());
                newPolicy.setCompanyId(companyId);
                newPolicy.setReimbType(reimbType);
                policyConfigService.insertCyCompanyPolicyConfig(newPolicy);
                policyId = newPolicy.getId();
            }
            
            // 2. 获取现有的类目列表（包括停用的）
            List<CyCompanyTravelCategory> existingCategories = travelCategoryMapper.selectAllByCompanyId(companyId);
            Map<String, CyCompanyTravelCategory> existingMap = new HashMap<>();
            for (CyCompanyTravelCategory cat : existingCategories)
            {
                existingMap.put(cat.getCategoryCode(), cat);
                logger.info("现有类目: {} - enabled={}", cat.getCategoryCode(), cat.getEnabled());
            }
            
            // 3. 处理前端传来的类目列表
            Set<String> newCategoryCodes = new HashSet<>();
            if (categoriesArray != null && categoriesArray.size() > 0)
            {
                for (int i = 0; i < categoriesArray.size(); i++)
                {
                    com.alibaba.fastjson.JSONObject catObj = categoriesArray.getJSONObject(i);
                    String categoryCode = catObj.getString("categoryCode");
                    if (StringUtils.isEmpty(categoryCode))
                    {
                        return AjaxResult.error("差旅类目编码不能为空");
                    }
                    SysDictData categoryDict = categoryDictMap.get(categoryCode);
                    if (categoryDict == null)
                    {
                        return AjaxResult.error("差旅类目无效或已停用：" + categoryCode);
                    }
                    String enabled = StringUtils.isEmpty(catObj.getString("enabled")) ? "1" : catObj.getString("enabled");
                    Integer sortOrder = categoryDict.getDictSort() == null ? i + 1 : categoryDict.getDictSort().intValue();
                    newCategoryCodes.add(categoryCode);
                    
                    CyCompanyTravelCategory existingCat = existingMap.get(categoryCode);
                    
                    if (existingCat != null)
                    {
                        // 已存在，只更新enabled和policy_id
                        logger.info("更新类目: {}", categoryCode);
                        existingCat.setCategoryName(categoryDict.getDictLabel());
                        existingCat.setEnabled(enabled);
                        existingCat.setPolicyId(policyId);
                        existingCat.setSortOrder(sortOrder);
                        if ("transport".equals(categoryCode))
                        {
                            existingCat.setConfigType("2");
                            existingCat.setLimitType("1");
                        }
                        travelCategoryMapper.updateCyCompanyTravelCategory(existingCat);
                    }
                    else
                    {
                        // 不存在，新增
                        logger.info("新增类目: {}", categoryCode);
                        CyCompanyTravelCategory category = new CyCompanyTravelCategory();
                        category.setId(IdUtils.fastSimpleUUID());
                        category.setCompanyId(companyId);
                        category.setPolicyId(policyId);
                        category.setCategoryCode(categoryCode);
                        category.setCategoryName(categoryDict.getDictLabel());
                        category.setEnabled(enabled);
                        if ("transport".equals(categoryCode))
                        {
                            category.setConfigType("2");
                            category.setLimitType("1");
                        }
                        category.setSortOrder(sortOrder);
                        
                        travelCategoryMapper.insertCyCompanyTravelCategory(category);
                    }
                }
            }
            
            // 4. 将前端不再需要的类目设置为停用（enabled='0'），而不是删除
            // 这样可以保留已配置的数据，用户再次启用时配置还在
            for (CyCompanyTravelCategory existingCat : existingCategories)
            {
                if (!newCategoryCodes.contains(existingCat.getCategoryCode()))
                {
                    existingCat.setEnabled("0");  // 设置为停用
                    travelCategoryMapper.updateCyCompanyTravelCategory(existingCat);
                }
            }
            
            return AjaxResult.success();
        }
        catch (Exception e)
        {
            logger.error("保存启用类目失败", e);
            return AjaxResult.error("保存失败：" + e.getMessage());
        }
    }

    private Map<String, SysDictData> getTravelCategoryDictMap()
    {
        List<SysDictData> dictList = dictTypeService.selectDictDataByType(TRAVEL_CATEGORY_DICT_TYPE);
        Map<String, SysDictData> categoryDictMap = new HashMap<>();
        for (SysDictData dict : dictList)
        {
            if (StringUtils.isNotEmpty(dict.getDictValue()))
            {
                categoryDictMap.put(dict.getDictValue(), dict);
            }
        }
        return categoryDictMap;
    }

    private String resolveTravelCategoryName(String categoryCode, Map<String, SysDictData> categoryDictMap)
    {
        SysDictData categoryDict = categoryDictMap.get(categoryCode);
        if (categoryDict != null && StringUtils.isNotEmpty(categoryDict.getDictLabel()))
        {
            return categoryDict.getDictLabel();
        }
        return categoryCode;
    }
}
