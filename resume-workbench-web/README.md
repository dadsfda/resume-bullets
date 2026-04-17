# resume-workbench-web

独立前端工作台，和 `spring-ai-alibaba-assistant` 后端同属一个 monorepo。

## 开发

```bash
npm install
npm run dev
```

默认通过 `VITE_API_BASE_URL` 指向后端，未配置时使用 `http://localhost:8080`。

## 验证

```bash
npm test
npm run build
```

## 当前能力

- README / 项目文档输入并生成项目描述
- 简历文本提取项目经历并回填到优化链路
- 基于项目描述生成技术面试题
- 对单题继续深挖追问
