<template>
  <div class="error">
    <div class="info">404</div>
    <div><router-link class="a-link" to="/">返回首页</router-link></div>
  </div>
</template>

<script setup></script>

<style lang="scss" scoped>
  .error {
    display: flex;
    flex-direction: column;
    align-items: center;
    position: fixed;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    .info {
      font-size: 100px;
      color: #298ad6;
    }
  }
</style>
