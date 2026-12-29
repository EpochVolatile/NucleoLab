# Development / 开发说明

Use JDK 21 and the checked-in wrapper. The first Gradle run downloads the development dependencies and game assets. You can build with the checked-in textures and sound effects. Build outputs, game worlds and Gradle caches stay out of source control. On Windows, use `./gradlew.bat` from PowerShell if extension lookup is disabled.

使用 JDK 21 和仓库中的 Gradle Wrapper。仓库已包含贴图和音效，常规构建可以直接使用。首次运行需联网下载开发依赖和游戏资源。请从项目根目录依次执行以下命令。

```sh
./gradlew runData
./gradlew test
./gradlew runGameTestServer
./gradlew build
```

For pixel art changes, run `python tools/generate_textures.py` before `runData`. It uses only the Python standard library. Commit its PNG outputs with the source. The data run writes to `src/generated/resources`, including the bilingual language files and the test structure compiled from `src/main/templates`. Commit those outputs too. Regenerate before running a combined clean build so Gradle's resource processing sees the current files on its first pass.

修改像素画时，先运行 `python tools/generate_textures.py`，再执行 `runData`。贴图脚本只依赖 Python 标准库。修改后请连同 PNG 一起提交。`runData` 生成的双语语言包、测试结构等资源也纳入 Git 管理。合并执行清理与构建之前，先单独生成并核对资源，确保首次处理资源时读到最新版本。

Only sound designers regenerating the effects need to run `python tools/generate_sounds.py`. Use Python 3.11+, NumPy and SoundFile 0.13.1 (libsndfile 1.2.2).

仅在重新生成音效时需要运行 `python tools/generate_sounds.py`。脚本使用 Python 3.11 及以上版本、NumPy 和 SoundFile 0.13.1（libsndfile 1.2.2）。

The development client uses `run/`. The data run and the self-terminating GameTest server use separate directories `run-data/` and `run-gametest/`. Only the `nucleolab` GameTest namespace is selected. For a repeat JUnit measurement with unchanged sources use `./gradlew test --rerun`.

开发客户端、数据生成器和自动退出的 GameTest 服务器分别使用独立目录。测试场景仅加载本模组的命名空间。源码没有变化时，可用 `./gradlew test --rerun` 重新运行 JUnit。

## Testing the packaged mod / 验证发布包

After `./gradlew clean runData test runGameTestServer build`, start a separate NeoForge GameTest runtime. Use the generated launch arguments with an empty game directory and only the release JAR under `mods/`. The two explicit classpath entries supply the NeoForge game and Minecraft resources. Leave `MOD_CLASSES` unset and keep the project class and resource directories off the classpath.

先完成合并清理构建。以下 PowerShell 示例在独立的游戏目录中运行，沿用本次构建的 NeoForge 参数。模组目录只放发布 JAR。请在没有设置 `MOD_CLASSES` 的新终端中执行，避免加载开发目录里的类和资源。

```powershell
$dev = (Resolve-Path 'build/moddev').Path
$game = "$dev/artifacts/neoforge-21.1.215.jar"
$assets = "$dev/artifacts/neoforge-21.1.215-client-extra-aka-minecraft-resources.jar"
$dir = New-Item -ItemType Directory -Path ("run-jar-" + (Get-Date -Format yyyyMMdd-HHmmss))
New-Item -ItemType Directory -Path "$dir/mods" | Out-Null
New-Item -ItemType File -Path "$dir/server.properties" | Out-Null
Copy-Item -LiteralPath 'build/libs/nucleolab-25.2.0.jar' -Destination "$dir/mods/"
Push-Location -LiteralPath $dir
try {
    java "-Xlog:class+load=info:file=classes.log" "@$dev/gameTestServerRunVmArgs.txt" `
        -cp "$game;$assets" "@$dev/gameTestServerRunProgramArgs.txt"
    Write-Output "GameTest exit $LASTEXITCODE"
    Select-String -Path classes.log -Pattern 'com.nucleolab.NucleoLab source:'
} finally {
    Pop-Location
}
```

Compare the required test count and exit status with the Gradle run. The class-loading log identifies the actual source of the mod classes. This exercises the packaged mod in the NeoForge development runtime.

核对全部必需测试的数量与退出码。查看类加载日志，确认模组入口来自本次复制的 JAR。这项检查使用 NeoForge 开发运行环境。

## Offline source rebuild / 独立源码离线重建

From a committed release, export the repository with the Gradle wrapper and all tracked assets. Unpack it into a fresh location outside the original checkout. Set `JAVA_HOME` to JDK 21. Reuse a Gradle user home with the wrapper distribution, Minecraft assets and NeoForge dependencies already downloaded. No original `build/`, `run/`, project cache or Git history is needed.

从发布提交导出带 Wrapper、贴图、数据和说明文档的源码包，解压到空目录。使用 JDK 21 和已有的 Gradle 用户缓存。离线环境需提前缓存 Gradle 发行包、Minecraft 资源与 NeoForge 依赖。源码包无需原工程的编译结果、世界存档或 Git 历史。

```sh
git archive --format=zip --prefix=nucleolab-25.2.0/ --output=nucleolab-25.2.0-source.zip v25.2.0
```

From the extracted project root / 在解压后的项目根目录执行

```sh
python tools/generate_textures.py
./gradlew --offline clean runData test runGameTestServer build
```

Compare the paths and uncompressed file contents inside both JARs. ZIP entry metadata may vary. For the simulation workload alone, use `./gradlew test --tests '*SimulationPerformanceTest' --rerun` and read `build/test-results/test/TEST-com.nucleolab.physics.SimulationPerformanceTest.xml`. The [physics notes](PHYSICS.md) describe the separate measurement in a live classroom.

重建后按路径对照两个 JAR 内文件的解压内容。只测模拟计算时可用上面的单项 JUnit 命令，在 XML 的标准输出中查看分位数。实机园区的服务器刻测量另见[物理说明](PHYSICS.md)。

## API references / 接口依据

- [NeoForge 1.21.1 MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle) · Development runs and source sets / 运行配置和资源目录
- [ModDevGradle](https://github.com/neoforged/ModDevGradle#unit-testing-with-junit) · JUnit integration / 单元测试
- [Game Tests for 1.21.1](https://docs.neoforged.net/docs/1.21.1/misc/gametest/) · Templates and registration / 测试结构和注册
- [NeoForge resources](https://docs.neoforged.net/docs/1.21.1/resources/) · Resource and data packs / 资源包和数据包
- [Biome modifiers](https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier/) · Overworld ore features / 主世界矿脉生成
