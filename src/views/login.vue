<template>
  <div class="login-container flx-center">
          <!--LOGO-->
          <img class="my-login-icon" src="@/assets/logo/登录页logo.png" alt="" />
    <div class="login-box">
      <!--登录表单-->
      <div class="login-form">
        <div class="login-logo">
            <h1 class="logo-text">您好，请登录</h1>
        </div>
        <div class="login-logo">
            <h1 class="logo-sub-text">欢迎您来到益海嘉里财务运营中心！</h1>
        </div>
        <!--登录表单-->
        <el-form ref="loginRef" :model="loginForm" :rules="loginRules">
            <el-form-item prop="username">
                <el-input
                        v-model="loginForm.username"
                        type="text"
                        size="large"
                        auto-complete="off"
                        placeholder="请输入账号"
                >
                    <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /><span class="form-text">账号</span></template>
                </el-input>
            </el-form-item>
            <el-form-item prop="password">
                <el-input
                        v-model="loginForm.password"
                        type="password"
                        size="large"
                        auto-complete="off"
                        placeholder="请输入密码"
                        show-password
                        @keyup.enter="handleLogin"
                >
                    <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /><span class="form-text">密码</span></template>
                </el-input>
            </el-form-item>
            <el-form-item prop="code" v-if="captchaEnabled">
                <el-input
                        v-model="loginForm.code"
                        size="large"
                        auto-complete="off"
                        placeholder="请输入验证码"
                        style="width: 63%"
                        @keyup.enter="handleLogin"
                >
                    <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /><span class="form-text">验证码</span></template>
                </el-input>
                <div class="login-code">
                    <img :src="codeUrl" @click="getCode" class="login-code-img"/>
                </div>
            </el-form-item>
            <el-form-item style="width:100%;">
                <el-button
                        :loading="loading"
                        size="large"
                        type="primary"
                        style="width:63%;text-align: center;"
                        @click.prevent="handleLogin"
                >
                    <svg-icon icon-class="向右箭头" class="el-input__icon input-icon" style="margin: 0 10px 0 0"/>
                    <span v-if="!loading">登 录</span>
                    <span v-else>登 录 中...</span>
                </el-button>
            </el-form-item>
            <el-checkbox v-model="loginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
        </el-form>
    </div>
      <!--插图-->
      <div class="login-left">
            <img class="login-left-img" src="@/assets/images/插图.png" alt="login" />
        </div>
        </div>
  </div>
  <!--  底部  -->
    <div class="el-login-footer">
        <span>© 2009-2029 益海嘉里 版权所有 京 ICP 备 12025066 号 -1 | </span><a href="https://oa.wilmar.cn" target="_blank">知识产权 </a>| <a href="https://oa.wilmar.cn" target="_blank">隐私政策 </a>| <a href="https://oa.wilmar.cn" target="_blank">使用协议</a>
    </div>

</template>

<script setup>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();

const loginForm = ref({
  username: "",
  password: "",
  rememberMe: false,
  code: "",
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关
const register = ref(true);
const redirect = ref(undefined);

watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, { immediate: true });

function handleLogin() {
  proxy.$refs.loginRef.validate(valid => {
    if (valid) {
      loading.value = true;
      // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
        console.log("loginForm.value.rememberMe",loginForm.value.rememberMe)
      if (loginForm.value.rememberMe) {
        Cookies.set("username", loginForm.value.username, { expires: 30 });
        Cookies.set("password", encrypt(loginForm.value.password), { expires: 30 });
        Cookies.set("rememberMe", loginForm.value.rememberMe, { expires: 30 });
      } else {
        // 否则移除
        Cookies.remove("username");
        Cookies.remove("password");
        Cookies.remove("rememberMe");
      }
      // 调用action的登录方法
      userStore.login(loginForm.value).then(() => {
        const query = route.query;
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        router.push({ path: redirect.value || "/", query: otherQueryParams });
      }).catch(() => {
        loading.value = false;
        // 重新获取验证码
        if (captchaEnabled.value) {
          getCode();
        }
      });
    }
  });
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      loginForm.value.uuid = res.uuid;
    }
  });
}

function getCookie() {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");
  loginForm.value = {
    username: username === undefined ? loginForm.value.username : username,
    password: password === undefined ? loginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? true : Boolean(rememberMe)
  };
}

getCode();
getCookie();
</script>

<style lang='scss' scoped>
@import "../assets/styles/login";
.my-login-icon {
  width: 120px;
}
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/images/login-background.jpg");
  background-size: cover;
}
.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.login-form {
  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
    .form-text{
      margin: 0 10px 0 5px;
      width: 50px;
      height: 31px;
      line-height: 31px;
      padding-right: 10px;
      text-align: justify;
    }
    .form-text::after {
      display: inline-block;
      width: 100%;
      content: "";
    }
  }
  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}
.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}
.login-code {
  width: 33%;
  height: 40px;
  float: right;
  img {
    cursor: pointer;
    vertical-align: middle;
  }
}
.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 20px;
  width: 100%;
  text-align: center;
  color: #657072;
  font-family: Arial;
  font-size: 13px;
  letter-spacing: 1px;
}
.login-code-img {
  height: 40px;
  padding-left: 12px;
}
</style>
