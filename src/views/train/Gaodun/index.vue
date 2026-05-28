<template>
    <div class="errPage-container" style="background-color: #FFFFFF;">
        <el-row>
            <el-col :span="14">
                <h1 class="text-jumbo text-ginormous">
                    您已成功认证至高顿myun!
                </h1>
                <h2>请前往高顿主页！</h2>
                <h5>若系统未自动跳转，请点击下方链接手动跳转</h5>
                <ul class="list-unstyled">
                    <li class="link-type">
                        <a :href="ssoUrl" target="_blank">
                            去高顿主页
                        </a>
                    </li>
                </ul>
            </el-col>
            <el-col :span="10">
                <img :src="errGif" width="313" height="428" alt="Girl has dropped her ice cream.">
            </el-col>
        </el-row>
    </div>
</template>

<script setup name="gaodun">
import {onMounted} from "vue";
import {routerToGaodun} from "@//api/train/Gaodun";
import errImage from "@/assets/401_images/401.gif";

let { proxy } = getCurrentInstance();
const errGif = ref(errImage + "?" + +new Date());
const ssoUrl = ref();

onMounted(()=>{
  routerToGaodun().then(response => {
    ssoUrl.value = response.msg;
    console.log(ssoUrl.value);
    window.open(ssoUrl.value,"_blank")
  });
});
</script>

<style lang="scss" scoped>
.errPage-container {
    //width: 800px;
    width: 80%;
    display: flex;
    justify-content: center;
    margin: 100px auto;
    .pan-back-btn {
        background: #008489;
        color: #fff;
        border: none !important;
    }
    .pan-gif {
        margin: 0 auto;
        display: block;
    }
    .pan-img {
        display: block;
        margin: 0 auto;
        width: 100%;
    }
    .text-jumbo {
        font-size: 60px;
        font-weight: 700;
        color: #484848;
    }
    .list-unstyled {
        font-size: 14px;
        li {
            padding-bottom: 5px;
        }
        a {
            color: #008489;
            text-decoration: none;
            &:hover {
                text-decoration: underline;
            }
        }
    }
}
</style>
