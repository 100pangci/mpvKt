<!-- Modified from upstream mpvKt; see LICENSE-APACHE. -->
# <img alt="应用图标" src=".github/assets/app_icon.svg" width="48" /> mpvKt

基于 [mpv](https://mpv.io) / [mpv-android](https://github.com/mpv-android/mpv-android) 的 Android 视频播放器，在原版之上提供更顺手的用户界面。

[English](README.md) | 简体中文

![许可证](https://img.shields.io/badge/license-MPL--2.0-blue)
![发行版](https://img.shields.io/github/v/release/100pangci/mpvKt)
![平台](https://img.shields.io/badge/platform-Android%206.0%2B-green)
![语言](https://img.shields.io/badge/localization-18%20%E7%A7%8D%E8%AF%AD%E8%A8%80-orange)
![欢迎 PR](https://img.shields.io/badge/PRs-welcome-brightgreen)

## 关于本分支

原版 [mpvKt](https://github.com/abdallahmehiz/mpvKt) 由
[@abdallahmehiz](https://github.com/abdallahmehiz) 创建。本仓库是独立维护的功能增强分支，升级了 mpv 内核并持续修复问题、添加功能；开发进度见 `main` 分支。

本分支目前的亮点：

- **字幕原字体渲染**——mpv 内置的 fontconfig 把系统字体、字体文件夹与
  视频所在目录**原地索引**，ASS 字幕以制作时指定的字体渲染，与桌面端
  一致：不拷贝字体、字体文件改名不影响识别，缺失字体弹窗提示并支持
  一键复制字体名单、直达字体设置。
- **mpv-android-lib 0.1.13**——通过兼容层从 0.1.9 升级，用户侧体验无
  回退；原生库以 API 23 编译，字幕获得基于 fontconfig 的系统字体发现。
- **截图功能重做**——带字幕/不带字幕独立按钮，上滑取消，自定义保存目录并正确处理存储权限。
- **18 种语言**，应用内即可切换语言。
- 修复了大量上游 issue：字幕延迟被重置、打开不支持文件时崩溃、画中画 NPE、销毁后段错误等。

## 功能特性

**播放器**

- 由 mpv 驱动：硬件/软件解码、`gpu-next` 渲染器
- 精确 seek（可关闭），滑动快进时长与双击行为均可配置
- 视频滤镜：亮度、对比度、伽马、饱和度、色调
- 去色带（CPU/GPU）、YUV420P 像素格式选项
- 章节支持与当前章节指示器
- 倍速播放，支持单视频记忆与全局默认
- 画中画、后台播放、睡眠定时器
- 跨会话记忆播放位置
- 浏览并播放 SMB 共享中的文件，内置客户端通过本机 HTTP 流向 mpv 供片

**手势**

- 横向滑动快进/快退，纵向滑动调节音量与亮度
- 双击快进或暂停，左/中/右三区可独立配置
- 按住即可倍速播放
- 手势可通过 `input.conf` 完全自定义

**字幕**

- ASS 字体经 fontconfig 原地解析：系统字体、字体文件夹、视频同目录，
  按字体文件内部的家族名匹配——改名不影响识别，不做任何拷贝
- 开启外挂字幕自动加载后，内置文件选择器按同目录下的**文件名前缀**匹配。前缀区分大小写，扩展名（`srt`、`ass`、`ssa`、`vtt`、`sub`）不区分。`EP1.mp4` 也会匹配 `EP10.ass`，建议补零命名为 `EP01.mp4`、`EP01.zh.srt`，避免串集。
- 外挂字幕轨道优先显示可用的文件名，去掉网址查询参数。内嵌轨道保留原有标题。
- 首选字幕/音轨语言（ISO 代码）
- 主字幕 + 次字幕，延迟独立可调
- 完整排版控制：字体、字号、颜色、描边样式、阴影、缩放、位置、ASS/SSA 覆盖
- 逐轨延迟校准（"听到声音/看到文字"），支持设为默认

**截图**

- 一键截取：带字幕或不带字幕
- 按住截图按钮左右滑动逐帧微调，松手截取精确帧
- 上滑取消，屏幕有"松手后取消截图"提示
- 自定义保存目录（默认 `Pictures/mpvKt`）

**自定义与进阶**

- 应用内直接编辑 `mpv.conf` 与 `input.conf`
- [自定义按钮](docs/CUSTOMBUTTONS.rst)可分别设置点按、长按执行的 Lua 代码
- 详细日志与日志导出，方便反馈问题

## 预览

<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png" width="24%" /> <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png" width="24%" /> <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/3_en-US.png" width="24%"> <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/4_en-US.png" width="24%" />
<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/5_en-US.png" width="49%" /> <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/6_en-US.png" width="49%" />
<img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/7_en-US.png" width="49%" /> <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/8_en-US.png" width="49%" />

## 安装

预编译签名 APK 已发布在
[Releases](https://github.com/100pangci/mpvKt/releases/latest) 页面：日常设备用
`arm64-v8a`，`universal` 覆盖全部架构。也可以从源码构建（只需一条命令，见下文）。

## 构建

构建脚本优先复用已有的 Java、Android SDK 和 Gradle 目录，找不到时会在 `.android-env/` 中准备工具。自动装配使用 JDK 21、Android API 36、Build-Tools 36.0.0 和 NDK 28.0.13004108。运行前请检查 `JAVA_HOME`、`ANDROID_HOME`、`ANDROID_SDK_ROOT` 和 `GRADLE_USER_HOME`。脚本会重写 `local.properties`，缺少组件时可能替换所选 SDK 中的工具。需要保留原开发环境时，请使用独立 SDK。

Linux：

```sh
./build.sh assembleDebug
```

Windows：

```bat
build.bat assembleDebug
```

APK 输出在 `app/build/outputs/apk/`。`debug` 和 `preview` 均使用调试签名，包名分别带 `.debug` 和 `.preview` 后缀，可与正式版 `live.ywpc05.mpvkt` 并存。本地 `assembleRelease` 生成未签名包，[发布工作流](.github/workflows/release.yml) 在构建后单独签名。

## 参与贡献

欢迎在 [100pangci/mpvKt](https://github.com/100pangci/mpvKt) 提交 issue 和
PR。请以 `main` 分支为目标，提交前先跑一遍
`./build.sh detekt assembleDebug`（Windows 用对应的 `.bat`）。

## 致谢

- [abdallahmehiz](https://github.com/abdallahmehiz)——mpvKt 原作者
- [mpv-android](https://github.com/mpv-android/mpv-android)——基础 mpv 库
- [K1rakishou/Fuck-Storage-Access-Framework](https://github.com/K1rakishou/Fuck-Storage-Access-Framework)
  与 [zhanghai/MaterialPreference](https://github.com/zhanghai/MaterialPreference)
- [AgNO3/jcifs-ng](https://github.com/AgNO3/jcifs-ng)——SMB 客户端（LGPL-2.1）
- 所有上游贡献者与翻译者

### 关于 `mpv-android-lib`

本项目使用的 mpv 绑定库是
[`io.github.100pangci:mpv-android-lib`](https://github.com/100pangci/mpv-android)
——由 mpvKt 原作者从 [mpv-android](https://github.com/mpv-android/mpv-android)
中抽出的库化分支的持续维护版，提供实例化 `MPV` API、`mpv_node` 绑定、
多实例与 DASH 支持。该分支跟随 mpv-android 上游的 master 构建脚本，需要
修补时以我们自己的 group id 重新构建并发布；自 0.1.13 起原生库以 API 23
编译，并为字幕提供基于 fontconfig 的系统字体发现。本分支的播放器层
（`MPVLib` 兼容单例与 `MPVView`）即基于该 API 构建。

## 许可证

本项目按 [Mozilla Public License 2.0](LICENSE) 许可。
本项目包含源自原版 [mpvKt](https://github.com/abdallahmehiz/mpvKt) 的代码，
原项目采用 Apache-2.0；再分发这些派生代码时也须满足适用的 Apache-2.0
条件，许可证全文见 [LICENSE-APACHE](LICENSE-APACHE)。
