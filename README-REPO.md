# FOC 财务运营平台

本仓库为前后端一体（monorepo）：

| 目录 | 说明 |
|------|------|
| 仓库根目录 | 前端 **fssc-fop-web**（Vue3 + Vite） |
| `fssc-cloud/` | 后端 **fssc-cloud**（Spring Cloud 微服务，含 fop-train、fop-work 等模块） |

## 前端

```bash
npm i
npm run dev
```

## 后端

进入 `fssc-cloud/`，按各模块 README 与 Nacos 配置启动（需本地 Nacos、数据库等环境）。
