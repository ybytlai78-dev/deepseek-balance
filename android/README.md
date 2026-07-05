# DeepSeek 余额 Android App

原生 Android 应用：DeepSeek API 余额监控 + 付费模型聊天。

## 功能

### 余额监控

- **余额查询**：调用 `GET /user/balance`，展示总余额、充值余额、赠送余额
- **桌面小组件**：Glance 小组件仅显示余额，低余额变色，点击打开 App
- **低余额预警**：余额低于阈值时 App 内标红 + 可选系统通知
- **安全存储**：API Key 加密存储（EncryptedSharedPreferences）
- **实时刷新**：App 内手动刷新 + 30 秒 / 5 分钟自动轮询；小组件后台 WorkManager 定时更新（30 分钟 / 2 小时）

### AI 聊天

- **文本对话**：调用 `POST /chat/completions`，使用 `deepseek-chat` 付费模型
- **拍照发送**：调用系统相机拍摄图片，随消息一并发送
- **相册选取**：从系统相册选择图片，随消息一并发送
- **多模态消息**：图片以 Base64 编码嵌入请求体，与文本一起提交给模型
- **省费策略**：每次请求仅向 API 发送最近 6 轮上下文；图片只在首次发送时上传，不重复计费

## 环境要求

- JDK 17+
- Android SDK（API 35）
- 设置环境变量 `ANDROID_HOME` 指向 Android SDK 目录

## 构建

```bash
cd android
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

Debug APK 输出路径：

```
android/app/build/outputs/apk/debug/app-debug.apk
```

Release 构建：

```bash
gradlew.bat assembleRelease
```

## 安装与使用

1. 将 APK 安装到手机（或通过 Android Studio Run）
2. 打开 App，在设置区输入 DeepSeek API Key 并保存
3. 在「余额」页点击「手动刷新」验证余额查询
4. 切换到「聊天」页，输入文字或添加图片后发送
5. （可选）长按桌面 → 小组件 → 找到「DeepSeek 余额」添加到桌面

## 添加桌面小组件

1. 长按手机桌面空白处
2. 选择「小组件」
3. 找到「DeepSeek 余额」
4. 拖动到桌面（支持 1x1 极简或 2x1 带品牌名）

小组件仅显示余额金额，点击任意位置打开 App。

## 权限说明

| 权限 | 用途 |
|------|------|
| `INTERNET` | 查询 DeepSeek 余额与聊天 API |
| `POST_NOTIFICATIONS` | 低余额系统通知（Android 13+，首次启动请求） |
| `RECEIVE_BOOT_COMPLETED` | 开机后恢复后台刷新任务 |
| `CAMERA` | 聊天时拍照发送图片 |
| `READ_MEDIA_IMAGES` | 聊天时从相册选取图片（Android 13+） |
| `READ_EXTERNAL_STORAGE` | 相册选取图片（Android 12 及以下） |

## 隐私

- API Key 仅存本机加密存储，不上传任何第三方服务器
- 聊天内容与图片仅通过 HTTPS 直连 `https://api.deepseek.com`
- 聊天记录仅存本机内存，退出 App 后清除

## 聊天计费说明

DeepSeek 按 **输入 Token + 输出 Token** 计费。每次发送消息时，API 会将请求中的 `messages` 数组全部计入输入 Token，因此多轮对话越长，单次请求费用越高。

App 默认采用以下省费策略：

| 策略 | 说明 |
|------|------|
| 历史截断 | 仅向 API 发送最近 6 轮（12 条）消息，UI 仍展示完整本地历史 |
| 图片单次上传 | 图片 Base64 只在首次发送时使用，成功后从内存清除，后续轮次不再重复上传 |
| 无持久化 | 退出 App 后聊天记录清除，避免无意中的长历史累积 |

如需进一步省费，可在长对话后点击聊天页右上角「清空对话」重新开始。

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- Hilt（依赖注入）
- Retrofit + Moshi（网络）
- Glance App Widget（桌面小组件）
- WorkManager（后台刷新）
- DataStore + EncryptedSharedPreferences（本地存储）
- Coil（聊天图片加载）

## 项目结构

```
android/app/src/main/java/com/deepseek/balance/
├── data/          # API、存储、模型
├── di/            # Hilt 模块
├── notification/  # 低余额通知
├── ui/            # Compose 界面（余额 + 聊天）
├── viewmodel/     # ViewModel
├── widget/        # Glance 小组件
└── worker/        # 后台刷新任务
```

## 与 Web 版关系

仓库根目录 `src/` 为 React Web 版余额监控面板；Android 版在此基础上增加了 AI 聊天能力，两者可独立使用。
