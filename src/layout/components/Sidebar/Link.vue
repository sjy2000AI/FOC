<template>
    <component :is="type" v-bind="linkProps()">
        <slot />
    </component>
</template>

<script setup>
import { isExternal } from '@/utils/validate'
import {getPowerUrl} from '@//api/work/epmpending'
import { onMounted, ref } from "vue";

const url = ref(null)

const props = defineProps({
    to: {
        type: [String, Object],
        required: true
    }
})

const isExt = computed(() => {
    return isExternal(props.to)
})

const type = computed(() => {
    if (isExt.value) {
        return 'a'
    }
    return 'router-link'
})

onMounted(() => {
    if(props.to === 'https://FSSC-OM-033'||props.to === 'https://FSSC-OM-034'||props.to === 'https://FSSC-OM-035'){
        console.log(props.to)
        getPowebiUrl(props.to)
    }
})
function linkProps() {
    if (isExt.value) {
        if (props.to === 'https://FSSC-OM-033'||props.to === 'https://FSSC-OM-034'||props.to === 'https://FSSC-OM-035'){
            console.log("props")
            return {
                href:  url.value,
                target: '_blank',
                rel: 'noopener'
            }
        }
        return {
            href: props.to,
            target: '_blank',
            rel: 'noopener'
        }
    }
    return {
        to: props.to
    }
}

function getPowebiUrl(targetUrl){
    targetUrl=targetUrl.substring(8);
    getPowerUrl(targetUrl).then((response) =>{
        console.log("targetUrl",targetUrl)
        if (response.code === 200) {
            url.value=response.data
        } else {
            proxy.$modal.notifyError('EPM单点跳转链接获取失败')
        }
    })
}
</script>
