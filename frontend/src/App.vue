<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

#app {
  width: 100%;
  height: 100vh;
}

/* 修复 Element Plus el-select 选中后文本不显示的问题 */
.el-select .el-input__inner {
  min-height: 32px;
}

.el-select-dropdown__item {
  height: 34px;
  line-height: 34px;
}

/* 确保 el-select 选中值正确显示 */
.el-select__selected-item {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
