## 前端运行1

```bash
# 克隆项目
git clone https://wilmar-intl@dev.azure.com/wilmar-intl/EPM/_git/fssc-fop-web
# 克隆凭证请向团队管理员索取，勿将 PAT/密码写入仓库


# 安装依赖
npm i

# 启动服务
npm run dev

# 构建测试环境 npm run build:stage
# 构建生产环境 npm run build:prod
# 前端访问地址 http://localhost:80
```

# 发布 commit 关键字
发布 yyds-fop-web


## ESlint 规范检查
安装两个
npm install --save-dev eslint eslint-plugin-import
npm install eslint-import-resolver-alias -D
同时在.eslintrc.js中增加配置
 extends: [
    ...
    'plugin:import/recommended',
    ...
  ],
  settings: {
    'import/resolver': {
      alias: {
        map: [['@', './src']],
        extensions: ['.js', '.jsx'] // 解决引入问题
      }
    }
  },
