//ResizeBox组件代码
<template>
    <div  ref="resize" class="resize">
        <div ref="resizeHandle" class="handle-resize"></div>
        <slot></slot>
    </div>
</template>
<script>
export default {
    name: 'ResizeBox',
    props: {
        resizeConf: {
            type: Object,
            default: () => ({
                width: 250, // 初始宽度
                widthRange: [250, 500] // 宽度范围
            })
        }
    },
    mounted() {
        console.log(this.resizeConf);
        this.dragControllerDiv(this.$refs.resize, this.$refs.resizeHandle)
    },
    methods: {
        dragControllerDiv: function(resizeBox, resizeHandle) {
            resizeBox.style.width = this.resizeConf.width + 'px'
            // 鼠标按下事件
            resizeHandle.onmousedown = e => {
                const resizeWidth = resizeBox.offsetWidth
                const startX = e.clientX // 水平坐标
                // 鼠标拖动事件
                document.onmousemove = ev => {
                    const moveX = ev.clientX
                    const moveLen = resizeWidth + (moveX - startX)
                    if (this.resizeConf.widthRange[0] <= moveLen && this.resizeConf.widthRange[1] >= moveLen) {
                        resizeBox.style.width = moveLen + 'px'
                    }
                    if(moveLen > this.resizeConf.widthRange[1]) {
                        resizeBox.style.width = this.resizeConf.widthRange[1] + 'px'
                        this.$emit('changeWidth', moveLen)
                    } else if(moveLen < this.resizeConf.widthRange[0]) {
                        resizeBox.style.width = this.resizeConf.widthRange[0] + 'px'
                        this.$emit('changeWidth', moveLen)
                    } else{
                        this.$emit('changeWidth', moveLen)
                    }
                }
                // 鼠标松开事件
                document.onmouseup = function() {
                    document.onmousemove = null
                    document.onmouseup = null
                }
            }
        }
    }
}
</script>
<style lang="scss" scoped>
.resize {
  background: #FFF;
  position: relative;
  word-wrap: break-word;
  .handle-resize {
    cursor: col-resize;
    position: absolute;
    right: -2px;
    width: 1px;
    height: 80%;
    top: calc(20% - 25px);
    border-left: 2px solid #c5c5c5;
    border-right: 2px solid #c5c5c5;
  }
}
</style>

