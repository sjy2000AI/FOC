<template>
  <div></div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { nextTick, onMounted } from 'vue'
import useTagsViewStore from '@//store/modules/tagsView'

const router = useRouter()

onMounted(async () => {
  await router.replace({ path: '/work/home', name: 'Home' })
  // await router.replace({ path: '/work/home',name: 'AuditorLeaderHome' })
  await nextTick(() => {
    const tagsViewStore = useTagsViewStore()
    tagsViewStore.delView({ path: '/work/workIndex', name: 'WorkIndex' })
  })
})
</script>

<style scoped lang="scss"></style>
