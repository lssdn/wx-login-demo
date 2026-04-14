<template>
  <div>
    <el-config-provider :locale="locale" :message="config">
      <router-view></router-view>
    </el-config-provider>
  </div>
</template>
<script setup>
  //import zhCn from 'element-plus/lib/locale/lang/zh-cn'
  //新版国际化导入如下
  import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
  import { reactive } from 'vue'
  const locale = zhCn
  const config = reactive({
    max: 1 //弹窗最多只有一个
  })
</script>

<style lang="scss" scoped></style>
