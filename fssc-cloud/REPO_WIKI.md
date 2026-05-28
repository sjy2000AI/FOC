# fssc-cloud RepoWiki

> 自动生成的仓库知识文档  
> 最后更新：2026-04-27 | 基于提交：`3af5b03e8` | 累计运行：1 次

---

## AI Quick Context

- **项目类型**：Java 多模块 **Spring Cloud** 微服务（网关、多业务服务、双认证中心、公共 Starter、Feign 契约层）。
- **主要语言**：Java 21。
- **核心框架**：Spring Boot 2.7.18、Spring Cloud 2021.0.9、Spring Cloud Alibaba 2021.0.5.0、MyBatis-Plus 3.5.3.1。
- **中间件（典型）**：Nacos、Apollo、MySQL、Redis、RabbitMQ；具体以各 `bootstrap.yml` 与配置中心为准。
- **架构分层**：网关为北向入口；业务在 `fssc-modules`；跨服务接口在 `fssc-api`（`Remote` 与 `@FeignClient`）；横切在 `fssc-common`。
- **模块规模**：仓库内 `pom.xml` 共 **44** 个；可独立运行的 Spring Boot 约 **18** 个（见 04 章端口表）。
- **规模指标（本仓扫描）**：表映射类 **278** 个；`*Controller.java` **309** 个；含 `@FeignClient` 的 API 源文件 **40** 个。
- **关键约定**：`BaseController` 与 `BaseEntity`；分层为 `controller` → `service` → `mapper`；服务间经 `fssc-api` 中 `Remote` 接口。

---

## 任务入口

- **新增功能**：[14-feature-scaffold-guide](repo-wiki/14-feature-scaffold-guide.md) → [13-cross-cutting-concerns](repo-wiki/13-cross-cutting-concerns.md) → [12-coding-patterns](repo-wiki/12-coding-patterns.md)
- **修问题**：[04-architecture](repo-wiki/04-architecture.md)、[05-core-modules](repo-wiki/05-core-modules/_index.md)、[06-dependencies](repo-wiki/06-dependencies.md)、[11-changelog](repo-wiki/11-changelog.md) → [13-cross-cutting-concerns](repo-wiki/13-cross-cutting-concerns.md)
- **代码审查**：[12-coding-patterns](repo-wiki/12-coding-patterns.md)、[13-cross-cutting-concerns](repo-wiki/13-cross-cutting-concerns.md) → [04-architecture](repo-wiki/04-architecture.md)、[09-api-interfaces](repo-wiki/09-api-interfaces/_index.md)
- **架构**：[01-project-overview](repo-wiki/01-project-overview.md)、[04-architecture](repo-wiki/04-architecture.md)、[05-core-modules](repo-wiki/05-core-modules/_index.md)、[06-dependencies](repo-wiki/06-dependencies.md)
- **新人**：[01-project-overview](repo-wiki/01-project-overview.md)、[03-directory-structure](repo-wiki/03-directory-structure.md)、[10-dev-quickstart](repo-wiki/10-dev-quickstart.md)

---

## 默认改动落点

- **业务**：各业务模块内 `*ServiceImpl`。
- **HTTP**：各模块 `*Controller`；全量表 [controllers-all.md](repo-wiki/09-api-interfaces/controllers-all.md)。
- **服务间调用**：`fssc-api` 中 `Remote` 接口与实现方 Controller。
- **配置**：`bootstrap.yml` 与 Apollo；生产密钥不写入本仓库。

---

## 风险与注意

- 谨慎修改根 BOM、`fssc-common` 全仓行为、网关全局规则、双认证与签名策略；对账与流程相关模块改动前做影响面评估。

---

## 文档索引

| 章节 | 文件 |
| --- | --- |
| 项目概览 | [01](repo-wiki/01-project-overview.md) |
| 技术栈 | [02](repo-wiki/02-tech-stack.md) |
| 目录结构 | [03](repo-wiki/03-directory-structure.md) |
| 架构 | [04](repo-wiki/04-architecture.md) |
| 核心模块 | [05 索引](repo-wiki/05-core-modules/_index.md) · [全量 44 模块](repo-wiki/05-core-modules/modules-all.md) |
| 依赖 | [06](repo-wiki/06-dependencies.md) |
| 构建部署 | [07](repo-wiki/07-build-deploy.md) |
| 数据模型 | [08 索引](repo-wiki/08-data-models/_index.md) · [全量 278 实体](repo-wiki/08-data-models/entities-all.md) |
| API | [09 索引](repo-wiki/09-api-interfaces/_index.md) · [全量 309 Controller](repo-wiki/09-api-interfaces/controllers-all.md) |
| 上手 | [10](repo-wiki/10-dev-quickstart.md) |
| 变更 | [11](repo-wiki/11-changelog.md) |
| 编码 | [12](repo-wiki/12-coding-patterns.md) |
| 横切 | [13](repo-wiki/13-cross-cutting-concerns.md) |
| 脚手架 | [14](repo-wiki/14-feature-scaffold-guide.md) |
