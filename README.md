# 生命电量 - Life Charge

一个使用 Kotlin 和 Compose Multiplatform 开发的跨平台应用，用于展示和管理生命电量信息。

## 技术栈

- **语言**: Kotlin
- **框架**: Compose Multiplatform
- **架构**: MVVM (Model-View-ViewModel)
- **数据存储**: JSON 文件
- **UI 风格**: Material3 + 二次元卡通风格

## 项目结构

```
LifeCharge/
├── composeApp/
│   ├── src/
│   │   ├── androidMain/          # Android 平台特定代码
│   │   │   ├── kotlin/
│   │   │   │   └── com/example/lifecharge/
│   │   │   │       ├── MainActivity.kt         # 主活动
│   │   │   │       ├── data/storage/
│   │   │   │       │   └── AndroidLocalStorage.kt  # Android存储实现
│   │   │   │       └── widget/
│   │   │   │           └── BirthdayWidgetReceiver.kt  # Widget实现
│   │   │   ├── res/              # Android 资源文件
│   │   │   └── AndroidManifest.xml
│   │   └── commonMain/           # 共享代码
│   │       └── kotlin/
│   │           └── com/example/lifecharge/
│   │               ├── App.kt    # 应用入口
│   │               ├── data/
│   │               │   ├── model/
│   │               │   │   └── BirthdayInfo.kt       # 数据模型
│   │               │   ├── repository/
│   │               │   │   └── BirthdayRepository.kt # 数据仓库
│   │               │   └── storage/
│   │               │       └── LocalStorage.kt       # 存储接口
│   │               ├── ui/
│   │               │   ├── component/
│   │               │   │   ├── BirthdayDialog.kt    # 新增/编辑对话框
│   │               │   │   ├── BirthdayItem.kt      # 列表项组件
│   │               │   │   ├── Dialogs.kt           # 各种对话框
│   │               │   │   └── LifeChargeDisplay.kt # 电量显示组件
│   │               │   ├── screen/
│   │               │   │   └── MainScreen.kt        # 主屏幕
│   │               │   └── theme/
│   │               │       └── Theme.kt             # 主题配置
│   │               └── viewmodel/
│   │                   └── MainViewModel.kt         # 视图模型
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml        # 依赖版本管理
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 核心功能

### 1. 生日信息管理
- ✅ 新增生日信息（姓名、生日日期时间、预估寿命）
- ✅ 编辑已有生日信息
- ✅ 删除生日信息
- ✅ 数据本地持久化

### 2. 生命电量展示
- ✅ 显示已存在天数
- ✅ 显示已存在月数
- ✅ 显示已存在年数
- ✅ 根据预估寿命计算剩余电量百分比（精确到小数点后1位）
- ✅ 电量使用渐变色显示（绿色/黄色/红色）
- ✅ 卡通风格的圆环进度条动画

### 3. 数据导入导出
- ✅ 导出生日信息到 JSON 文件
- ✅ 从 JSON 文件导入生日信息
- ✅ 导入时自动检测数据冲突
- ✅ 冲突解决对话框，让用户选择保留哪个数据
- ✅ 导入导出进度显示

### 4. UI 特性
- ✅ 空状态：中心显示新增按钮
- ✅ 有数据后：新增按钮移至右上角
- ✅ 顶部菜单：导出/导入/退出选项
- ✅ 长按列表项显示编辑/删除菜单
- ✅ 二次元卡通风格配色
- ✅ 圆角卡片设计
- ✅ 流畅的动画效果

### 5. Android Widget
- ✅ 支持在主屏幕添加 Widget
- ✅ Widget 显示生日信息和剩余电量
- ✅ 自动更新（每小时）

## 构建和运行

### 前置要求
- JDK 11 或更高版本
- Android Studio 或 IntelliJ IDEA
- Android SDK (API 24+)

### 构建步骤

1. 克隆项目
```bash
git clone <repository-url>
cd LifeCharge
```

2. 使用 Gradle 构建
```bash
./gradlew build
```

3. 运行 Android 应用
```bash
./gradlew :composeApp:installDebug
```

或在 Android Studio 中直接点击运行按钮。

## 架构设计

### MVVM 架构
- **Model**: `BirthdayInfo` 数据模型
- **Repository**: `BirthdayRepository` 数据仓库，管理数据源
- **ViewModel**: `MainViewModel` 管理 UI 状态和业务逻辑
- **View**: Compose UI 组件

### 数据流
```
UI (Compose) 
  ↕ 
ViewModel (StateFlow)
  ↕
Repository
  ↕
LocalStorage (JSON 文件)
```

### 状态管理
使用 Kotlin Flow 和 StateFlow 进行响应式状态管理：
- `birthdayList: StateFlow<List<BirthdayInfo>>` - 生日信息列表
- `uiState: StateFlow<UiState>` - UI 状态（加载/成功/错误/导入导出进度）
- `dialogState: StateFlow<DialogState>` - 对话框状态
- `conflictState: StateFlow<ConflictState?>` - 冲突状态

## 数据格式

### 生日信息存储格式 (JSON)
```json
[
  {
    "id": "uuid-string",
    "name": "张三",
    "birthDateTime": "1990-01-01T08:30:00",
    "estimatedLifeYears": 80,
    "createdAt": 1234567890000,
    "updatedAt": 1234567890000
  }
]
```

### 导出格式
```json
{
  "version": 1,
  "exportTime": 1234567890000,
  "data": [
    // ... 生日信息列表
  ]
}
```

## UI 设计

### 配色方案（二次元卡通风格）
- 主色调：粉红色 (#FF69B4)
- 次要色：天蓝色 (#87CEEB)
- 第三色：淡紫色 (#DDA0DD)
- 背景色：浅粉色 (#FFF8F8)
- 表面色：白色 (#FFFFFF)

### 电量颜色
- 绿色：70%+ 剩余电量
- 黄色：30%-70% 剩余电量
- 红色：30%- 剩余电量

## 待优化功能

- [ ] 支持多个 Widget，每个 Widget 可选择显示不同的生日信息
- [ ] 添加通知提醒功能
- [ ] 支持主题切换（浅色/深色模式）
- [ ] 添加数据备份到云端功能
- [ ] 支持更多统计维度（小时、周等）
- [ ] 添加数据可视化图表
- [ ] Windows 平台支持（Compose Multiplatform）
- [ ] iOS 平台支持

## 许可证

MIT License

## 作者

开发团队

---

**享受你的生命旅程！** 🎂✨

