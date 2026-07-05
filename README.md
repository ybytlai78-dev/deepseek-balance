# DeepSeek 余额监控

移动端优先的 DeepSeek API 余额监控组件，支持安卓 / iPhone 浏览器访问，可添加到主屏幕作为 PWA 使用。

## 功能

- **余额查询**：调用 `GET /user/balance`，展示总余额、充值余额、赠送余额
- **低余额预警**：余额低于阈值时自动标红提醒
- **安全存储**：API Key 仅存 localStorage，支持一键清除
- **实时刷新**：手动刷新 + 30 秒 / 5 分钟自动轮询

## 快速开始

```bash
npm install
npm run dev
```

手机与电脑在同一局域网时，访问终端显示的 Network 地址（如 `http://192.168.x.x:5173`）。

生产构建：

```bash
npm run build
npm run preview
```

> 开发模式通过 Vite 代理转发 API 请求以避免 CORS 限制。生产环境直接请求 `api.deepseek.com`，若遇跨域问题请使用 `npm run preview` 或部署到支持代理的环境。

## 技术栈

- React 19 + TypeScript
- Vite 6
- 纯 CSS 深色主题，无 UI 框架依赖

## 隐私

- API Key 仅存储在本机 `localStorage`
- 不向任何第三方后端发送密钥
- 仅请求 `https://api.deepseek.com`

## Android 版

仓库 `android/` 目录为原生 Android 应用，在保留上述余额监控能力的基础上，额外提供 **DeepSeek 付费模型聊天** 功能（详见 [android/README.md](./android/README.md)）。
