# 通用报销标准配置层设计方案 v2

## 1. 背景与目标

诚通人力作为劳务派遣/外包公司，其员工分散在多家用工单位（客户），每家客户有**独立的报销制度**。系统需要：
- 将各客户的制度文本翻译为**结构化配置数据**
- 支持**多客户并存**，新客户可快速接入
- 配置变更（标准调整）**不需要改代码**，只需修改配置

> [!NOTE]
> 分析基于中煤开发、国能智深天津、广利核三家客户差旅制度 + 诚通人力管理办法。
> 诚通人力自身无公司级兜底标准，完全以各用工单位标准为准。

---

## 2. 三家客户差异对比

| 维度 | 中煤开发 | 国能智深天津 | 广利核 |
|------|----------|------------|--------|
| **人员等级** | 2级: 领导+总助 / 部室负责人以下 | 2级: 副处级以上 / 其他 | 1级: 统一普通员工 |
| **城市分级** | 2级: 一般/特殊 + 重大商务场景 | 2级: 一般/特殊(含经济特区) | 未明确(引用中广核标准) |
| **交通-飞机** | 两级均可经济舱 | 领导可坐; 其他需条件 | 经济舱(无条件限制) |
| **交通-火车** | 领导:软席/一等座; 其他:硬席/二等座 | 两级均硬席/二等座 | 二等座/硬座/硬卧 |
| **住宿** | 领导600-900; 普通500-800 | 领导500-700; 普通400-500; 现场包干150 | 引用中广核普通员工标准 |
| **旺季上浮** | 最高20% | 最高20% | 未明确 |
| **补贴模式** | 分项: 伙食100+交通100 | 合并: 综合200 | 综合200(仅首尾天)+差旅补贴(引用中广核) |
| **补贴条件** | 按自然天数 | 按自然天数 | **需跨城交通票据**, 无票无补贴 |
| **超标处理** | 超标自理/经审批报销 | 超标自理/特殊审批 | 紧急项目经**甲方确认**后实报实销 |
| **出差合并** | 无 | 无 | 同地点间隔<=5天, 天数合并计算住宿标准 |
| **票据丢失** | 截图+说明->部门审批->全额 | 丢失证明->多级审批->按70% | 未明确 |

**核心发现:**
1. 所有客户围绕 **人员等级 x 城市等级 x 出差类型** 三维矩阵定标准
2. 广利核引入**外部标准引用**模式("参照中广核集团标准"), 系统需支持
3. 广利核的**补贴与票据挂钩**和**出差合并规则**是新维度

---

## 3. 配置层架构

### 3.1 模块总览

```mermaid
graph TD
    A["ClientPolicy<br/>客户报销政策"] --> B["MasterData<br/>主数据"]
    A --> C["TransportPolicy<br/>交通标准"]
    A --> D["AccommodationPolicy<br/>住宿标准"]
    A --> E["SubsidyPolicy<br/>补贴标准"]
    A --> F["InvoicePolicy<br/>票据规则"]
    A --> G["ApprovalPolicy<br/>审批规则"]
    A --> H["TimelinePolicy<br/>时效规则"]
    B --> B1["StaffLevel 人员等级"]
    B --> B2["CityLevel 城市分级"]
    B --> B3["TripType 出差类型"]
    C --> C1["TransportStandard 标准矩阵"]
    C --> C2["FlightCondition 乘机条件"]
    D --> D1["AccomStandard 限额矩阵"]
    D --> D2["TripMergeRule 出差合并"]
    E --> E1["SubsidyStandard 补贴标准"]
    E --> E2["DeductionRule 扣减规则"]
```

### 3.2 ER 模型(核心表)

```mermaid
erDiagram
    CLIENT_POLICY ||--o{ STAFF_LEVEL : has
    CLIENT_POLICY ||--o{ CITY_LEVEL : has
    CLIENT_POLICY ||--o{ TRIP_TYPE : has
    CLIENT_POLICY ||--o{ TRANSPORT_STANDARD : has
    CLIENT_POLICY ||--o{ ACCOM_STANDARD : has
    CLIENT_POLICY ||--o{ SUBSIDY_STANDARD : has
    CLIENT_POLICY ||--o{ APPROVAL_RULE : has
    CLIENT_POLICY ||--o{ POLICY_TIP : has
    CLIENT_POLICY ||--o{ TRIP_MERGE_RULE : has
    CITY_LEVEL ||--o{ CITY_LEVEL_MEMBER : contains

    CLIENT_POLICY {
        bigint id PK
        varchar client_id FK
        varchar policy_name
        date effective_date
        date expiry_date
        int version
        enum status
        json invoice_config
        json timeline_config
    }
    STAFF_LEVEL {
        bigint id PK
        bigint policy_id FK
        varchar level_code
        varchar level_name
        int rank
    }
    CITY_LEVEL {
        bigint id PK
        bigint policy_id FK
        varchar level_code
        varchar level_name
    }
    CITY_LEVEL_MEMBER {
        bigint id PK
        bigint city_level_id FK
        varchar city_name
    }
    TRANSPORT_STANDARD {
        bigint id PK
        bigint policy_id FK
        bigint staff_level_id FK
        enum transport_type
        json allowed_classes
        json flight_conditions
        json duration_rules
    }
    ACCOM_STANDARD {
        bigint id PK
        bigint policy_id FK
        bigint staff_level_id FK
        bigint city_level_id FK
        bigint trip_type_id FK
        decimal daily_limit
        varchar ref_policy_code
        decimal peak_markup_pct
        boolean long_term_enabled
        int long_term_trigger_days
        decimal long_term_flat_rate
    }
    SUBSIDY_STANDARD {
        bigint id PK
        bigint policy_id FK
        enum subsidy_type
        enum calc_mode
        decimal daily_amount
        enum applicable_days
        json proof_requirement
        json deduction_rules
    }
    APPROVAL_RULE {
        bigint id PK
        bigint policy_id FK
        enum trigger_type
        decimal amount_threshold
        json approval_chain
        json required_docs
    }
    POLICY_TIP {
        bigint id PK
        bigint policy_id FK
        varchar tip_code
        varchar tip_title
        text tip_content
        enum trigger_scenario
    }
    TRIP_MERGE_RULE {
        bigint id PK
        bigint policy_id FK
        int max_gap_days
        enum merge_effect
        text description
    }
```

---

## 4. 各模块详细设计

### 4.1 主数据模块

**人员等级** - 每客户自定义, `rank` 决定高低:
```json
{"zhongmei": [
  {"level_code": "LEADER", "level_name": "公司领导(含总监)及总经理助理", "rank": 1},
  {"level_code": "STAFF",  "level_name": "部室负责人(含)以下", "rank": 2}
],
"guanglihe": [
  {"level_code": "NORMAL", "level_name": "普通员工", "rank": 1}
]}
```

**城市分级** - `__OTHER__` 通配符表示未列出的城市默认归入此等级。广利核不定义城市分级时, 可只设一个 `DEFAULT` 级别。

**出差类型** - 各客户差异较大:
- 中煤: NORMAL / MAJOR_BIZ(重大商务) / MEETING
- 国能: NORMAL / FIELD_WORK(现场调试) / MEETING
- 广利核: NORMAL / MEETING

### 4.2 交通标准模块

标准矩阵 `transport_standard` 核心字段:
```json
// 国能智深 - 普通员工乘机需条件
{
  "staff_level": "NORMAL",
  "transport_type": "FLIGHT",
  "allowed_classes": ["经济舱"],
  "flight_conditions": {
    "logic": "OR",
    "conditions": [
      {"type": "NO_DIRECT_HSR_AND_TRAIN_GT", "hours": 8},
      {"type": "HSR_GT", "hours": 6},
      {"type": "FLIGHT_CHEAPER_THAN_TRAIN"},
      {"type": "EMERGENCY_APPROVED"}
    ]
  }
}
// 广利核 - 无条件限制
{
  "staff_level": "NORMAL",
  "transport_type": "FLIGHT",
  "allowed_classes": ["经济舱"],
  "flight_conditions": null
}
```

### 4.3 住宿标准模块

限额矩阵 + 新增**外部引用**和**出差合并**:

| 客户 | staff_level | city_level | daily_limit | ref_policy | peak_pct |
|------|-----------|-----------|------------|-----------|---------|
| 中煤 | LEADER | SPECIAL | 800 | - | 20% |
| 中煤 | STAFF | SPECIAL | 700 | - | 20% |
| 中煤 | STAFF | GENERAL | 500 | - | 20% |
| 国能 | NORMAL | SPECIAL | 500 | - | 20% |
| 国能 | NORMAL | GENERAL | 400 | - | 20% |
| 广利核 | NORMAL | DEFAULT | null | CGN_GROUP | - |

> `ref_policy_code` 非空时, `daily_limit` 为 null, 系统查引用标准取值。MVP 可简化: 管理员查阅后手动填金额。

**出差合并规则** `trip_merge_rule` (广利核特有):
```json
{
  "max_gap_days": 5,
  "merge_effect": "COMBINE_DAYS_FOR_ACCOM",
  "description": "同一地点两次出差间隔<=5天, 天数合并计算住宿标准(长差vs短差)"
}
```

### 4.4 补贴标准模块

新增 `applicable_days` 和 `proof_requirement` 字段支持广利核模式:

```json
// 中煤 - 分项按天
[
  {"subsidy_type": "MEAL", "calc_mode": "PER_DAY", "daily_amount": 100,
   "applicable_days": "ALL"},
  {"subsidy_type": "TRANSPORT", "calc_mode": "PER_DAY", "daily_amount": 100,
   "applicable_days": "ALL"}
]
// 国能 - 合并按天
[
  {"subsidy_type": "COMBINED", "calc_mode": "PER_DAY", "daily_amount": 200,
   "applicable_days": "ALL"}
]
// 广利核 - 条件补贴(仅首尾天 + 需票据)
[
  {"subsidy_type": "COMBINED", "calc_mode": "CONDITIONAL", "daily_amount": 200,
   "applicable_days": "FIRST_LAST_ONLY",
   "proof_requirement": {"type": "INTERCITY_TICKET", "no_proof_action": "NO_SUBSIDY"}},
  {"subsidy_type": "TRAVEL_ALLOWANCE", "calc_mode": "EXTERNAL_REF",
   "ref_standard": "CGN_GROUP"}
]
```

扣减规则(JSON字段):
```json
// 中煤: 统一安排食宿 -> 仅发往返途中补贴
[{"trigger": "UNIFIED_MEALS", "action": "ZERO_SUBSIDY", "scope": "NON_TRAVEL_DAYS"}]
// 国能: 统一安排食宿 -> 降为100/天
[{"trigger": "UNIFIED_MEALS", "action": "REDUCE_TO", "daily_amount": 100}]
```

### 4.5 票据遗失 / 审批 / 时效

这三块差异不大, 用 JSON 字段存于 `client_policy` 表:
```json
{
  "lost_ticket": {
    "zhongmei": {"rate": 1.0, "docs": ["订票截图","说明"], "approval": "DEPT_HEAD"},
    "guoneng":  {"rate": 0.7, "docs": ["丢失证明"], "approval": "GM"}
  },
  "timeline": {
    "zhongmei": {"deadline_days": 15, "unit": "WORKING_DAY", "year_end": "NEXT_JAN_MID"},
    "guoneng":  {"deadline_days": null, "year_end": {"jan_nov": "CURRENT_YEAR", "dec": "NEXT_Q1"}}
  }
}
```

---

## 5. 枚举值定义

```typescript
enum TransportType { FLIGHT, TRAIN, SHIP, BUS, TAXI, OTHER }
enum SubsidyType { MEAL, TRANSPORT, COMBINED, TRAVEL_ALLOWANCE, NIGHT_ALLOWANCE }
enum CalcMode { PER_DAY, PER_MEAL, FLAT_TOTAL, CONDITIONAL, EXTERNAL_REF }
enum ApplicableDays { ALL, FIRST_LAST_ONLY, TRAVEL_DAYS_ONLY }
enum ApprovalTrigger { OVER_STANDARD, OVER_AMOUNT, TICKET_LOSS, CLIENT_CONFIRM }
enum TipScenario { SECONDMENT, FAMILY_VISIT, HOST_TRANSPORT, HOST_MEAL, LONG_TERM_TAX }
enum PolicyStatus { DRAFT, ACTIVE, EXPIRED, ARCHIVED }
enum MergeEffect { COMBINE_DAYS_FOR_ACCOM, NONE }
```

---

## 6. 配置管理功能

### 6.1 模板与版本
- **克隆模板**: 新客户可克隆已有配置, 仅改差异
- **央企通用模板**: 预填常见标准 + 低频场景提示文案(借调/省亲等)
- **版本管理**: `effective_date`/`expiry_date` 控制时间窗口, 报销单创建时锁定版本

### 6.2 管理后台功能
1. 客户政策 CRUD(含版本)
2. 主数据维护(人员等级/城市分级/出差类型)
3. 标准矩阵可视化编辑
4. 提示文案管理(`policy_tip`)

---

## 7. 判定引擎调用流程

```
输入: 报销单(员工信息 + 费用明细)
  |
  +- 1. 定位客户 -> ClientPolicy
  +- 2. 匹配 StaffLevel / CityLevel / TripType
  +- 3. 逐项校验:
  |    +- 交通: TransportStandard -> 校验舱位 + FlightCondition
  |    +- 住宿: AccomStandard -> 限额(含旺季/合并/外部引用)
  |    +- 补贴: SubsidyStandard -> 天数*标准 - 扣减(含票据条件)
  +- 4. 票据校验 + 汇总
  +- 5. 触发 PolicyTip (MVP: 仅文字提示)
  +- 6. 路由审批: ApprovalRule -> 审批链

输出: {合规状态, 可报销金额, 个人承担, 审批链, 提示[], 补充材料[]}
```

---

## 8. 决策记录

| # | 问题 | 决策 |
|---|------|------|
| Q1 | 诚通是否有公司级兜底标准? | 无, 完全以各用工单位标准为准 |
| Q2 | 广利核 PDF 扫描件 | 已通过截图手动录入并纳入分析 |
| Q3 | 特殊规则如何处理? | MVP 做**文字提示**(`policy_tip`表), 不做可执行规则引擎 |
| Q4 | 借调/省亲等低频场景 | 通过**模板兜底**: 央企通用模板预填提示文案, 管理员按需删改 |

### 特殊规则 MVP 策略

`POLICY_TIP` 表替代原 `SPECIAL_RULE`:
- 不含 `condition_expr` / `action_expr` 等可执行字段
- 仅存 `trigger_scenario` + 提示文案
- 系统在用户填报时根据场景弹出提示, **由人工判断**是否适用
- 后续版本可升级为可执行规则引擎

### 外部标准引用(广利核模式)

- `accom_standard` / `subsidy_standard` 支持 `ref_policy_code` 字段
- MVP 简化: 管理员查阅被引用标准后手动填入具体金额
- 后续版本可实现自动跨策略查询
