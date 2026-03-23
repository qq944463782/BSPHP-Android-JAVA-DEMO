# BSPHP Android Java 演示工程

本目录包含两个独立的 Android（Java）示例工程，逻辑与界面流程参考 macOS/iOS 演示工程中的 **卡模式** 与 **用户账号模式**（`BSPHP-MAC-演示案例` 下的 `bsphp.app.demo.card`、`bsphp.app.demo.user`）。

[BSPHP](https://www.bsphp.com) 为软件会员/订阅与授权管理方案，支持账号密码注册、充值卡激活等多种方式。

---

## 子工程说明

| 目录 | 对应参考 | 说明 |
|------|----------|------|
| `bsphp.android.car/` | `bsphp.app.demo.card` | **卡模式（AppEn `.ic`）**：卡密/机器码登录、公告、`chong.ic` 充值、登录后主控制面板（常用接口、绑定/解绑、售卡链接等）。 |
| `bsphp.android.login/` | `bsphp.app.demo.user` | **用户模式（`.lg`）**：登录/注册/找回密码（含短信、邮箱与图片验证码）、登录后首页公共接口、购物车（`chong.lg` / `jiekey.lg` / `liuyan.in`）、我的（用户信息、`Perfect.lg` 等）。 |

> 说明：工程名为 `bsphp.android.car`，与「卡（card）」谐音；若需改名，可自行修改各模块的 `namespace` 与 `applicationId`。

---

## 目录结构（概要）

```
BSPHP-Android-JAVA-DEMO/
├── README.md                 # 本说明
├── bsphp.android.car/        # 卡模式工程
│   ├── app/
│   │   └── src/main/java/com/bsphp/android/car/
│   │       ├── CardConfig.java          # 接口地址、密钥、售卡 URL
│   │       ├── api/CardBsphpClient.java # 加密请求与 .ic 接口
│   │       └── ...
│   └── settings.gradle.kts
└── bsphp.android.login/      # 用户模式工程
    ├── app/
    │   └── src/main/java/com/bsphp/android/login/
    │       ├── UserConfig.java          # 接口地址、密钥、验证码图前缀
    │       ├── api/UserBsphpClient.java # 加密请求与 .lg 接口
    │       └── ...
    └── settings.gradle.kts
```

---

## 环境要求

- **JDK 17**（与 `compileOptions` 一致）
- **Android Studio**（推荐 Hedgehog 2023.1+ 或更新版本）
- **Android SDK**：`compileSdk 34`，`minSdk 24`
- 真机或模拟器需能访问 **HTTPS**（演示站为 `demo.bsphp.com`）

---

## 运行说明

### 方式一：Android Studio（推荐）

1. 打开 **Android Studio** → **File → Open**，选择要运行的子目录（例如只打开 `bsphp.android.car` 或只打开 `bsphp.android.login` 作为独立工程）。
2. 等待 **Gradle Sync** 完成。若提示缺少 Gradle Wrapper，见下方「生成 Wrapper」。
3. 连接手机（开启 USB 调试）或启动 **AVD** 模拟器。
4. 点击 Run（▶），选择设备，运行 **Debug** 构建。

默认安装的应用名：

- 卡模式：`BSPHP 卡模式`（`applicationId`: `com.bsphp.android.car`）
- 用户模式：`BSPHP演示`（`applicationId`: `com.bsphp.android.login`）

### 方式二：命令行（需本机已安装 Gradle 或已有 `gradlew`）

在项目子目录（如 `bsphp.android.car`）执行：

```bash
# 若尚未生成 gradlew，可执行（需已安装 Gradle）：
gradle wrapper

# 编译 Debug APK
./gradlew :app:assembleDebug
```

生成的 APK 一般在：

`app/build/outputs/apk/debug/app-debug.apk`

### 生成 Gradle Wrapper

若目录下没有 `gradlew` / `gradlew.bat`：

- 用 **Android Studio** 打开工程后，IDE 通常会提示并创建 Wrapper；或  
- 在已安装 Gradle 的机器上进入该子工程目录执行：`gradle wrapper`。

---

## 配置说明（切换自己的 BSPHP 应用）

- **卡模式**：编辑  
  `bsphp.android.car/app/src/main/java/com/bsphp/android/car/CardConfig.java`  
  修改 `URL`、`MUTUAL_KEY`、`SERVER_PRIVATE_KEY`、`CLIENT_PUBLIC_KEY` 及售卡相关 URL（须与后台「当前应用」一致）。

- **用户模式**：编辑  
  `bsphp.android.login/app/src/main/java/com/bsphp/android/login/UserConfig.java`  
  同上，并注意 `CODE_URL_PREFIX`（图片验证码地址前缀）与后台一致。

### 配置说明截图（卡模式）
- `bsphp.android.car/配置说明/配置说明.png`
![car 配置说明](bsphp.android.car/配置说明/配置说明.png)
- `bsphp.android.car/配置说明/文件1.png`
![car 文件1](bsphp.android.car/配置说明/文件1.png)
- `bsphp.android.car/配置说明/文件2.png`
![car 文件2](bsphp.android.car/配置说明/文件2.png)
- `bsphp.android.car/配置说明/文件3.png`
![car 文件3](bsphp.android.car/配置说明/文件3.png)
- `bsphp.android.car/配置说明/文件4.png`
![car 文件4](bsphp.android.car/配置说明/文件4.png)
- `bsphp.android.car/配置说明/文件5.png`
![car 文件5](bsphp.android.car/配置说明/文件5.png)
- `bsphp.android.car/配置说明/文件6.png`
![car 文件6](bsphp.android.car/配置说明/文件6.png)
- `bsphp.android.car/配置说明/文件7.png`
![car 文件7](bsphp.android.car/配置说明/文件7.png)
- `bsphp.android.car/配置说明/配置说明2.png`
![car 配置说明2](bsphp.android.car/配置说明/配置说明2.png)

### 配置说明截图（用户模式）
- `bsphp.android.login/配置说明/配置说明.png`
![login 配置说明](bsphp.android.login/配置说明/配置说明.png)
- `bsphp.android.login/配置说明/文件1.png`
![login 文件1](bsphp.android.login/配置说明/文件1.png)
- `bsphp.android.login/配置说明/文件2.png`
![login 文件2](bsphp.android.login/配置说明/文件2.png)
- `bsphp.android.login/配置说明/文件3.png`
![login 文件3](bsphp.android.login/配置说明/文件3.png)
- `bsphp.android.login/配置说明/文件4.png`
![login 文件4](bsphp.android.login/配置说明/文件4.png)
- `bsphp.android.login/配置说明/文件5.png`
![login 文件5](bsphp.android.login/配置说明/文件5.png)
- `bsphp.android.login/配置说明/文件6.png`
![login 文件6](bsphp.android.login/配置说明/文件6.png)
- `bsphp.android.login/配置说明/文件7.png`
![login 文件7](bsphp.android.login/配置说明/文件7.png)
- `bsphp.android.login/配置说明/文件8.png`
![login 文件8](bsphp.android.login/配置说明/文件8.png)
- `bsphp.android.login/配置说明/文件9.png`
![login 文件9](bsphp.android.login/配置说明/文件9.png)
- `bsphp.android.login/配置说明/文件10.png`
![login 文件10](bsphp.android.login/配置说明/文件10.png)
- `bsphp.android.login/配置说明/文件11.png`
![login 文件11](bsphp.android.login/配置说明/文件11.png)
- `bsphp.android.login/配置说明/文件12.png`
![login 文件12](bsphp.android.login/配置说明/文件12.png)
- `bsphp.android.login/配置说明/文件13.png`
![login 文件13](bsphp.android.login/配置说明/文件13.png)

勿将正式环境密钥提交到公开仓库。

---

## 权限与网络

- 已声明 `INTERNET` 权限。
- 演示站为 HTTPS；若你改为自建 **HTTP** 服务，需在 `AndroidManifest.xml` 的 `<application>` 上配置网络安全策略（或 `usesCleartextTraffic`，仅建议开发环境使用）。

---

## 常见问题

- **同步失败 / 找不到插件**：检查网络能否访问 `google()`、`mavenCentral()`；必要时配置代理或镜像。
- **解密失败 / appsafecode 报错**：多为密钥、应用 ID、URL 与后台不一致，请对照 `CardConfig` / `UserConfig`。
- **验证码图片不显示**：先保证能成功初始化会话（`BSphpSeSsL`），再检查 `CODE_URL_PREFIX`（仅用户模式工程）与 `demo.bsphp.com` 可访问。

---

## 相关文档

- [BSPHP 官方文档（chm-38 等）](https://www.bsphp.com/chm-38.html)
