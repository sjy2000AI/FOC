import {nextTick, onMounted, watch} from 'vue'
import useAppStore from '@//store/modules/app'

const useResize = () => {
    const appStore = useAppStore()
    const sidebar = computed(() => appStore.sidebar)
    const device = computed(() => appStore.device)
    const maxWidth = 440
    const minWidth = 240

    const updateWidths = (leftWidth) => {
        const sidebarWidth = document.getElementById('sidebar')
        const mainContainer = document.getElementById('main-container')
        if (sidebarWidth) {
            sidebarWidth.style.setProperty('width', `${leftWidth}px`, 'important')
        }
        if (mainContainer) {
            mainContainer.style.marginLeft = `${leftWidth}px`
        }

        document.documentElement.style.setProperty('--sidebar-width', `${leftWidth}px`);

    }

    watch(
            () => sidebar.value.opened,
            (opened) => {
                let leftWidth = opened ? minWidth : (device.value === 'desktop' ? 54 : 0)
                updateWidths(leftWidth)
            },
            { immediate: true }
    )

    watch(
            () => device.value,
            (val) => {
                let leftWidth = sidebar.value.opened ? minWidth : (val === 'desktop' ? 54 : 0)
                updateWidths(leftWidth)
            },
            { immediate: true }
    )

    const originalToggleSideBar = appStore.toggleSideBar
    appStore.toggleSideBar = (withoutAnimation) => {
        originalToggleSideBar(withoutAnimation)
        nextTick(() => {
            const leftWidth = sidebar.value.opened ? minWidth : (device.value === 'desktop' ? 54 : 0)
            updateWidths(leftWidth)
        })
    }

    onMounted(() => {
        const leftWidth = sidebar.value.opened ? minWidth : (device.value === 'desktop' ? 54 : 0)
        updateWidths(leftWidth)

        const drapLine = document.getElementById('drap-meuline')
        const sidebarWidth = document.getElementById('sidebar')
        const mainContainer = document.getElementById('main-container')

        if (!drapLine) {
            return
        }

        drapLine.onmousedown = function (e) {
            let mouseX = 0 // 记录鼠标相对left盒子x轴位置
            e.preventDefault()
            const currentE = e || window.event
            mouseX = currentE.clientX - sidebarWidth.offsetWidth

            document.onmousemove = function (e_) {
                const currentMoveE = e_ || window.event
                let leftWidth = currentMoveE.clientX - mouseX
                leftWidth = leftWidth < minWidth ? minWidth : leftWidth
                leftWidth = leftWidth > maxWidth ? maxWidth : leftWidth

                updateWidths(leftWidth)
            }

            document.onmouseup = function (e) {
                document.onmousemove = null
                document.onmouseup = null
            }
        }
    })
}

export default useResize
