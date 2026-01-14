<template>
    <div class="login-container">
        <div class="header">
            <h1 class="title">登录</h1>
        </div>
        <div class="form-wrapper">
            <el-form :model="form" :rules="rules" ref="formRef">
                <el-form-item prop="username">
                    <el-input v-model="form.username" maxlength="20" type="text" placeholder="用户名/邮箱">
                        <template #prefix>
                            <el-icon><User /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item prop="password" style="margin-top: 30px;">
                    <el-input v-model="form.password" type="password" maxlength="20" placeholder="密码" show-password>
                        <template #prefix>
                            <el-icon><Lock /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-row class="form-options">
                    <el-col :span="12" class="remember-me">
                        <el-checkbox v-model="form.remember" label="记住我"/>
                    </el-col>
                    <el-col :span="12" class="forget-password">
                        <el-link @click="router.push('/forget')">忘记密码？</el-link>
                    </el-col>
                </el-row>
            </el-form>
        </div>
        <div class="footer-actions">
            <el-button @click="login()" class="login-button" type="primary" plain>立即登录</el-button>
            <el-divider class="divider" border-style="dashed">
                <span class="divider-text">没有账号?</span>
            </el-divider>
            <el-link @click="router.push('/register')" class="register-link" plain>立即注册</el-link>
        </div>
    </div>
</template>

<script setup>
import {User, Lock} from '@element-plus/icons-vue'
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {useRouter} from "vue-router";
import { post, get } from '@/net';
import {useStore} from "@/stores/counter";

const router = useRouter()
const store = useStore()
const formRef = ref()

const form = reactive({
    username: '',
    password: '',
    remember: false
})

const rules = {
    username: [
        { required: true, message: '请输入用户名' }
    ],
    password: [
        { required: true, message: '请输入密码' }
    ]
}

function login() {
    formRef.value.validate((valid) => {
        if (valid) {
            post('/api/auth/login', {
                username: form.username,
                password: form.password,
                remember: form.remember
            }, () => {
                ElMessage.success('登录成功')
                get('/api/user/me', (message) => {
                    store.auth.user = message;
                    router.push('/index');
                }, () => {
                    store.auth.user = null;
                });
            })
        }
    })
}
</script>

<style scoped>
.login-container {
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    text-align: center;
    padding: 0 40px;
    box-sizing: border-box;
    overflow: hidden;
}

.header {
    margin-bottom: 4vh;
}

.title {
    font-size: 28px;
    font-weight: bold;
    color: white;
}

.form-wrapper {
    display: flex;
    justify-content: center;
}

.form-wrapper :deep(.el-form) {
    width: 100%;
}

.form-wrapper :deep(.el-input__wrapper) {
    height: 45px;
}

.form-options {
    margin-top: 20px;
}

.form-options :deep(.el-checkbox__label) {
    font-size: 16px;
    color: #f5f5f5;
}

.form-options :deep(.el-link) {
    font-size: 16px;
    color: #66b1ff;
}

.remember-me {
    text-align: left;
}

.forget-password {
    text-align: right;
}

.footer-actions {
    margin-top: 5vh;
}

.login-button {
    font-size: 18px;
    width: 80%;
    height: 45px;
}

.register-link {
    font-size: 14px;
    color: #f9c397;
}

.divider {
    margin: 3vh 0;
    border-color: rgba(149, 231, 254, 0.6);
}

.divider :deep(.el-divider__text) {
    background-color: rgba(87, 146, 162, 0.6);
    border-radius: 10px;
}

.divider-text {
    color: rgb(230, 224, 224);
    font-size: 16px;
    padding: 0 10px;
}
</style>
