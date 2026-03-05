/// <reference types="vite/client" />

// 确保有以下声明         (变更部分)
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  // 注意：这里必须使用完整的泛型定义，而非简单的 `const component: DefineComponent;`
  const component: DefineComponent<{}, {}, any>
  export default component
}