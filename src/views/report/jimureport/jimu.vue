<template>
  <i-frame :src="openUrl" id="jimuReportFrame"></i-frame>
</template>

<script>
import { getToken } from '@//utils/auth'
import iFrame from '@//components/iFrame/index.vue'


export default {
  name: 'Jimu',
  components: { iFrame },
  data() {
    return {
      // 这里写暴露的统一的网关地址
      openUrl: `http://localhost/dev-api/report/jmreport/list?token=${getToken()}`
    }
  },
  mounted() {
    console.log(this.openUrl)
  }
}
</script>
