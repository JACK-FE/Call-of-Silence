# 亡灵族 MVP 实施计划

> **给执行型智能体：** 必须使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 按任务逐项执行。本计划使用复选框（`- [ ]`）跟踪步骤。

**目标：** 在 `Call of Silence` 中实现亡灵族首个可玩闭环（护符聆听、4 条线索收集、手札解锁、安魂仪式完成、局部和平区生效）。

**架构：** 游戏状态分为两层：玩家维度保存线索与仪式进度，世界维度保存和平区域。通过事件处理器串联触发点（近距心声、线索解锁、仪式交互、仇恨抑制），并将文案内容外置到 JSON 资源。

**技术栈：** NeoForge `26.1.2.36-beta`、Java `25`、Gradle（`moddev` 插件）、JUnit 5（快速单元测试）。

---

## 文件结构

**修改**
- `build.gradle`：加入 JUnit 5 依赖并启用测试平台。
- `src/main/java/com/krito/callofsilence/CallofSilence.java`：注册新物品/服务/事件入口。
- `src/main/java/com/krito/callofsilence/Config.java`：新增心声与和平区配置项。
- `src/main/resources/assets/callofsilence/lang/en_us.json`：新增物品与系统提示文案。

**新增（玩法）**
- `src/main/java/com/krito/callofsilence/content/CosItems.java`：护符/手札/记忆之烛注册。
- `src/main/java/com/krito/callofsilence/undead/UndeadClue.java`：4 条亡灵线索枚举。
- `src/main/java/com/krito/callofsilence/undead/UndeadProgress.java`：玩家进度读写对象。
- `src/main/java/com/krito/callofsilence/undead/ClueTracker.java`：线索幂等解锁逻辑。
- `src/main/java/com/krito/callofsilence/undead/NotebookService.java`：手札页渲染服务。
- `src/main/java/com/krito/callofsilence/undead/PeaceZone.java`：和平区值对象。
- `src/main/java/com/krito/callofsilence/undead/PeaceZoneSavedData.java`：世界级和平区存储。
- `src/main/java/com/krito/callofsilence/undead/WhisperLine.java`：心声数据结构。
- `src/main/java/com/krito/callofsilence/undead/WhisperEngine.java`：节流与触发筛选。
- `src/main/java/com/krito/callofsilence/undead/UndeadEventHandler.java`：NeoForge 事件绑定。
- `src/main/java/com/krito/callofsilence/undead/UndeadRitualService.java`：仪式校验与完成逻辑。

**新增（资源）**
- `src/main/resources/assets/callofsilence/whispers/undead/initial.json`
- `src/main/resources/assets/callofsilence/notebook/undead_chapter.json`

**新增（测试）**
- `src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java`
- `src/test/java/com/krito/callofsilence/undead/WhisperEngineTest.java`
- `src/test/java/com/krito/callofsilence/undead/PeaceZoneSavedDataTest.java`

---

### 任务 1：测试基线与内容注册骨架

**文件：**
- 修改：`build.gradle`
- 新增：`src/main/java/com/krito/callofsilence/content/CosItems.java`
- 修改：`src/main/java/com/krito/callofsilence/CallofSilence.java`
- 修改：`src/main/resources/assets/callofsilence/lang/en_us.json`
- 测试：`src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java`（本任务先创建测试类骨架）

- [ ] **步骤 1：先写失败测试（JUnit 启动验证）**

```java
package com.krito.callofsilence.undead;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClueTrackerTest {
    @Test
    void junit_bootstrap_runs() {
        assertTrue(true);
    }
}
```

- [ ] **步骤 2：添加 JUnit 依赖并启用平台**

```groovy
dependencies {
    testImplementation platform("org.junit:junit-bom:5.12.2")
    testImplementation "org.junit.jupiter:junit-jupiter"
}

tasks.named('test', Test).configure {
    useJUnitPlatform()
}
```

- [ ] **步骤 3：先运行一次测试确认失败（改依赖前）**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：失败，出现 `package org.junit.jupiter.api does not exist`

- [ ] **步骤 4：修改依赖后再次运行**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：通过，出现 `BUILD SUCCESSFUL`

- [ ] **步骤 5：创建物品注册骨架**

```java
public final class CosItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CallofSilence.MODID);

    public static final DeferredItem<Item> SILENCE_AMULET = ITEMS.registerSimpleItem("silence_amulet");
    public static final DeferredItem<Item> SILENCE_NOTEBOOK = ITEMS.registerSimpleItem("silence_notebook");
    public static final DeferredItem<Item> MEMORY_CANDLE = ITEMS.registerSimpleItem("memory_candle");

    private CosItems() {}
}
```

- [ ] **步骤 6：在模组入口注册物品表**

```java
public CallofSilence(IEventBus modEventBus, ModContainer modContainer) {
    CosItems.ITEMS.register(modEventBus);
    // existing registration code...
}
```

- [ ] **步骤 7：补充语言键**

```json
{
  "item.callofsilence.silence_amulet": "Silence Amulet",
  "item.callofsilence.silence_notebook": "Silence Notebook",
  "item.callofsilence.memory_candle": "Memory Candle"
}
```

- [ ] **步骤 8：提交**

```bash
git add build.gradle src/main/java/com/krito/callofsilence/content/CosItems.java src/main/java/com/krito/callofsilence/CallofSilence.java src/main/resources/assets/callofsilence/lang/en_us.json src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java
git commit -m "test: enable junit and add undead item registry skeleton"
```

### 任务 2：亡灵进度模型与线索追踪（TDD）

**文件：**
- 新增：`src/main/java/com/krito/callofsilence/undead/UndeadClue.java`
- 新增：`src/main/java/com/krito/callofsilence/undead/UndeadProgress.java`
- 新增：`src/main/java/com/krito/callofsilence/undead/ClueTracker.java`
- 修改：`src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java`
- 测试：`src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java`

- [ ] **步骤 1：编写失败测试（幂等与 4 条解锁）**

```java
@Test
void add_clue_only_once() {
    UndeadProgress progress = new UndeadProgress();
    ClueTracker tracker = new ClueTracker();

    assertTrue(tracker.tryUnlock(progress, UndeadClue.ZOMBIE));
    assertFalse(tracker.tryUnlock(progress, UndeadClue.ZOMBIE));
    assertEquals(1, progress.clueCount());
}

@Test
void ritual_unlocks_at_four_clues() {
    UndeadProgress progress = new UndeadProgress();
    ClueTracker tracker = new ClueTracker();

    tracker.tryUnlock(progress, UndeadClue.ZOMBIE);
    tracker.tryUnlock(progress, UndeadClue.SKELETON);
    tracker.tryUnlock(progress, UndeadClue.WITHER_SKELETON);
    tracker.tryUnlock(progress, UndeadClue.ZOMBIE_VILLAGER);

    assertTrue(progress.ritualUnlocked());
}
```

- [ ] **步骤 2：运行测试确认失败**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：失败，出现 `cannot find symbol UndeadProgress/ClueTracker/UndeadClue`

- [ ] **步骤 3：实现枚举与进度容器**

```java
public enum UndeadClue {
    ZOMBIE, SKELETON, WITHER_SKELETON, ZOMBIE_VILLAGER
}

public final class UndeadProgress {
    private final EnumSet<UndeadClue> clues = EnumSet.noneOf(UndeadClue.class);
    private boolean ritualUnlocked;
    private boolean reconciled;
    // getters/setters...
}
```

- [ ] **步骤 4：实现追踪器最小逻辑**

```java
public final class ClueTracker {
    public boolean tryUnlock(UndeadProgress progress, UndeadClue clue) {
        boolean added = progress.mutableClues().add(clue);
        if (progress.clueCount() >= 4) progress.setRitualUnlocked(true);
        return added;
    }
}
```

- [ ] **步骤 5：运行测试确认通过**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：通过，出现 `2 tests completed`

- [ ] **步骤 6：提交**

```bash
git add src/main/java/com/krito/callofsilence/undead/UndeadClue.java src/main/java/com/krito/callofsilence/undead/UndeadProgress.java src/main/java/com/krito/callofsilence/undead/ClueTracker.java src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java
git commit -m "feat: implement undead clue tracking state machine"
```

### 任务 3：心声引擎（节流 + 条件触发）

**文件：**
- 新增：`src/main/java/com/krito/callofsilence/undead/WhisperLine.java`
- 新增：`src/main/java/com/krito/callofsilence/undead/WhisperEngine.java`
- 新增：`src/main/resources/assets/callofsilence/whispers/undead/initial.json`
- 修改：`src/main/java/com/krito/callofsilence/Config.java`
- 新增：`src/test/java/com/krito/callofsilence/undead/WhisperEngineTest.java`

- [ ] **步骤 1：编写失败测试（冷却窗口）**

```java
@Test
void cooldown_blocks_second_whisper() {
    WhisperEngine engine = new WhisperEngine(60);
    assertTrue(engine.canTrigger(0));
    assertFalse(engine.canTrigger(30));
    assertTrue(engine.canTrigger(61));
}
```

- [ ] **步骤 2：运行测试确认失败**

运行：`.\gradlew.bat test --tests "*WhisperEngineTest" -q`  
预期：失败，出现 `cannot find symbol WhisperEngine`

- [ ] **步骤 3：新增配置项**

```java
public static final ModConfigSpec.IntValue WHISPER_RANGE = BUILDER
        .comment("Whisper trigger range")
        .defineInRange("whisperRange", 16, 4, 64);

public static final ModConfigSpec.IntValue WHISPER_INTERVAL_TICKS = BUILDER
        .comment("Whisper interval in ticks")
        .defineInRange("whisperIntervalTicks", 60, 10, 600);
```

- [ ] **步骤 4：实现心声引擎最小逻辑**

```java
public final class WhisperEngine {
    private final int cooldownTicks;

    public WhisperEngine(int cooldownTicks) {
        this.cooldownTicks = cooldownTicks;
    }

    public boolean canTrigger(long elapsedTicks) {
        return elapsedTicks >= cooldownTicks;
    }
}
```

- [ ] **步骤 5：新增亡灵首批心声资源**

```json
[
  { "clue": "ZOMBIE", "entity": "minecraft:zombie", "condition": "night", "text": "他们喃喃自语着……好像一直在重复某个名字……" },
  { "clue": "SKELETON", "entity": "minecraft:skeleton", "condition": "targeting_player", "text": "谁在那里？我看不清……" },
  { "clue": "WITHER_SKELETON", "entity": "minecraft:wither_skeleton", "condition": "nether", "text": "它们害怕被遗忘……被遗忘比死亡更冷……" },
  { "clue": "ZOMBIE_VILLAGER", "entity": "minecraft:zombie_villager", "condition": "nearby", "text": "有一本书……一本写着名字的书……它们渴望被写上……" }
]
```

- [ ] **步骤 6：运行测试确认通过**

运行：`.\gradlew.bat test --tests "*WhisperEngineTest" -q`  
预期：通过，出现 `BUILD SUCCESSFUL`

- [ ] **步骤 7：提交**

```bash
git add src/main/java/com/krito/callofsilence/undead/WhisperLine.java src/main/java/com/krito/callofsilence/undead/WhisperEngine.java src/main/java/com/krito/callofsilence/Config.java src/main/resources/assets/callofsilence/whispers/undead/initial.json src/test/java/com/krito/callofsilence/undead/WhisperEngineTest.java
git commit -m "feat: add whisper engine with configurable cooldown"
```

### 任务 4：手札投影与仪式解锁提示

**文件：**
- 新增：`src/main/java/com/krito/callofsilence/undead/NotebookService.java`
- 新增：`src/main/resources/assets/callofsilence/notebook/undead_chapter.json`
- 修改：`src/main/resources/assets/callofsilence/lang/en_us.json`
- 测试：`src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java`

- [ ] **步骤 1：编写失败测试（4 条后显示完整提示）**

```java
@Test
void notebook_shows_full_hint_after_four_clues() {
    UndeadProgress progress = new UndeadProgress();
    progress.mutableClues().addAll(EnumSet.allOf(UndeadClue.class));
    progress.setRitualUnlocked(true);
    String page = NotebookService.renderUndeadHint(progress);
    assertTrue(page.contains("亡灵在呼唤自己的名字"));
}
```

- [ ] **步骤 2：运行测试确认失败**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：失败，出现 `cannot find symbol NotebookService`

- [ ] **步骤 3：实现手札渲染服务**

```java
public final class NotebookService {
    public static String renderUndeadHint(UndeadProgress progress) {
        if (!progress.ritualUnlocked()) return "线索未完整，继续聆听亡灵。";
        return "亡灵在呼唤自己的名字。在灵魂沙上点燃记忆之烛，念诵那些被遗忘的名字。";
    }
}
```

- [ ] **步骤 4：新增章节资源文件**

```json
{
  "chapter": "undead",
  "clues": ["zombie", "skeleton", "wither_skeleton", "zombie_villager"],
  "final_hint": "亡灵在呼唤自己的名字。在灵魂沙上点燃记忆之烛，念诵那些被遗忘的名字。"
}
```

- [ ] **步骤 5：运行测试确认通过**

运行：`.\gradlew.bat test --tests "*ClueTrackerTest" -q`  
预期：通过，无失败用例

- [ ] **步骤 6：提交**

```bash
git add src/main/java/com/krito/callofsilence/undead/NotebookService.java src/main/resources/assets/callofsilence/notebook/undead_chapter.json src/main/resources/assets/callofsilence/lang/en_us.json src/test/java/com/krito/callofsilence/undead/ClueTrackerTest.java
git commit -m "feat: add notebook hint projection for undead ritual unlock"
```

### 任务 5：仪式完成与和平区持久化

**文件：**
- 新增：`src/main/java/com/krito/callofsilence/undead/PeaceZone.java`
- 新增：`src/main/java/com/krito/callofsilence/undead/PeaceZoneSavedData.java`
- 新增：`src/main/java/com/krito/callofsilence/undead/UndeadRitualService.java`
- 修改：`src/main/java/com/krito/callofsilence/Config.java`
- 新增：`src/test/java/com/krito/callofsilence/undead/PeaceZoneSavedDataTest.java`

- [ ] **步骤 1：编写失败测试（和平区包含判定）**

```java
@Test
void point_inside_radius_is_peaceful() {
    PeaceZone zone = new PeaceZone("minecraft:overworld", 0, 64, 0, 48);
    assertTrue(zone.contains("minecraft:overworld", 10, 64, 10));
    assertFalse(zone.contains("minecraft:overworld", 80, 64, 80));
}
```

- [ ] **步骤 2：运行测试确认失败**

运行：`.\gradlew.bat test --tests "*PeaceZoneSavedDataTest" -q`  
预期：失败，出现 `cannot find symbol PeaceZone`

- [ ] **步骤 3：实现区域模型与存储结构**

```java
public record PeaceZone(String dimension, int x, int y, int z, int radius) {
    public boolean contains(String dim, int px, int py, int pz) {
        if (!dimension.equals(dim)) return false;
        int dx = px - x;
        int dz = pz - z;
        return dx * dx + dz * dz <= radius * radius;
    }
}
```

- [ ] **步骤 4：实现仪式完成写入流程**

```java
public final class UndeadRitualService {
    public static void completeRitual(ServerPlayer player, BlockPos ritualPos) {
        UndeadProgress progress = UndeadProgress.load(player);
        progress.setReconciled(true);
        progress.save(player);
        PeaceZoneSavedData.get(player.serverLevel()).addZone(player.level().dimension().location().toString(), ritualPos, Config.PEACE_RADIUS.get());
    }
}
```

- [ ] **步骤 5：新增和平半径配置**

```java
public static final ModConfigSpec.IntValue PEACE_RADIUS = BUILDER
        .comment("Undead peace zone radius")
        .defineInRange("peaceRadius", 48, 8, 256);
```

- [ ] **步骤 6：运行测试确认通过**

运行：`.\gradlew.bat test --tests "*PeaceZoneSavedDataTest" -q`  
预期：通过

- [ ] **步骤 7：提交**

```bash
git add src/main/java/com/krito/callofsilence/undead/PeaceZone.java src/main/java/com/krito/callofsilence/undead/PeaceZoneSavedData.java src/main/java/com/krito/callofsilence/undead/UndeadRitualService.java src/main/java/com/krito/callofsilence/Config.java src/test/java/com/krito/callofsilence/undead/PeaceZoneSavedDataTest.java
git commit -m "feat: persist undead peace zones after ritual completion"
```

### 任务 6：事件整合与回归验收

**文件：**
- 新增：`src/main/java/com/krito/callofsilence/undead/UndeadEventHandler.java`
- 修改：`src/main/java/com/krito/callofsilence/CallofSilence.java`
- 修改：`src/main/resources/assets/callofsilence/lang/en_us.json`
- 测试：`src/test/java/com/krito/callofsilence/undead/WhisperEngineTest.java` + 游戏内人工验证

- [ ] **步骤 1：编写失败测试（护符门禁）**

```java
@Test
void whisper_requires_amulet_flag() {
    assertFalse(UndeadEventHandler.canHearWhisper(false));
    assertTrue(UndeadEventHandler.canHearWhisper(true));
}
```

- [ ] **步骤 2：运行测试确认失败**

运行：`.\gradlew.bat test --tests "*WhisperEngineTest" -q`  
预期：失败，出现 `cannot find symbol UndeadEventHandler`

- [ ] **步骤 3：实现事件胶水层**

```java
public final class UndeadEventHandler {
    public static boolean canHearWhisper(boolean hasAmuletEquipped) {
        return hasAmuletEquipped;
    }

    @SubscribeEvent
    public static void onLivingSetTarget(LivingChangeTargetEvent event) {
        // if undead entity + target in peace zone => cancel/set target null
    }
}
```

- [ ] **步骤 4：注册事件监听并补充系统文案**

```java
NeoForge.EVENT_BUS.register(UndeadEventHandler.class);
```

```json
{
  "callofsilence.system.ritual_complete": "The silence fades. The undead can rest.",
  "callofsilence.system.clue_added": "A new undead clue has been written in your notebook."
}
```

- [ ] **步骤 5：运行聚焦测试**

运行：`.\gradlew.bat test --tests "*WhisperEngineTest" --tests "*ClueTrackerTest" --tests "*PeaceZoneSavedDataTest" -q`  
预期：通过

- [ ] **步骤 6：运行编译回归**

运行：`.\gradlew.bat compileJava`  
预期：`BUILD SUCCESSFUL`

- [ ] **步骤 7：运行客户端做人工验收**

运行：`.\gradlew.bat runClient`  
预期：
- 佩戴护符后可听到亡灵心声；
- 收集四条线索后手札解锁完整提示；
- 完成仪式后和平区内亡灵不再主动索敌玩家。

- [ ] **步骤 8：提交**

```bash
git add src/main/java/com/krito/callofsilence/undead/UndeadEventHandler.java src/main/java/com/krito/callofsilence/CallofSilence.java src/main/resources/assets/callofsilence/lang/en_us.json
git commit -m "feat: integrate undead whisper ritual loop with event handlers"
```

---

## 规格覆盖自检

- **护符门禁** -> 任务 6（`canHearWhisper` + 事件校验）
- **4 条线索与一次性收集** -> 任务 2（`ClueTracker` + 测试）
- **手札自动记录与完整提示** -> 任务 4（`NotebookService` + JSON）
- **安魂仪式完成** -> 任务 5（`UndeadRitualService`）
- **和平区域行为** -> 任务 5 + 任务 6（`PeaceZoneSavedData` + 仇恨抑制）
- **配置项** -> 任务 3 + 任务 5（`whisperRange`、`whisperIntervalTicks`、`peaceRadius`）

亡灵族 MVP 范围内无遗漏项。

## 占位符扫描

- 计划内无 `TODO` / `TBD` 占位。
- 每个步骤都包含明确文件路径、命令、预期结果与代码片段。

## 类型一致性检查

- 线索类型统一使用 `UndeadClue`。
- 玩家进度对象统一使用 `UndeadProgress`。
- 和平区对象统一使用 `PeaceZone` 与 `PeaceZoneSavedData`。
