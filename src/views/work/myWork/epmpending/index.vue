<template>
  <div class="app-container">
    <el-tabs v-model="activeName">
      <!--一、我的作业-->
      <el-tab-pane label="我的作业" name="first">
        <epmpending></epmpending>
      </el-tab-pane>

<!--      &lt;!&ndash;二、其他作业&ndash;&gt;-->
<!--      <el-tab-pane label="其他作业" name="second">-->
<!--&lt;!&ndash;        <npending></npending>&ndash;&gt;-->
<!--      </el-tab-pane>-->

<!--      &lt;!&ndash;三、上线企业申诉&ndash;&gt;-->
<!--      <el-tab-pane label="上线企业申诉" name="third">-->

<!--      </el-tab-pane>-->
    </el-tabs>
  </div>
</template>

<script setup>
import Epmpending from '@/views/work/myWork/epmpending/epmpending'
import Npending from '@/views/work/myWork/epmpending/npending'


const activeName = ref('first');

</script>

<style  lang='scss' scoped>

</style>
