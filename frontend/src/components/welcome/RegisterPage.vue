<template>
    <div class="register-container">
        <div class="header">
            <h1 class="title">注册</h1>
        </div>
        <div class="form-wrapper">
            <el-form :model="form" :rules="rules" ref="formRef" @validate="onValidate">
                <el-form-item prop="username">
                    <el-input v-model="form.username" maxlength="16" type="text" placeholder="用户名">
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
                <el-form-item prop="repeatpwd" style="margin-top: 30px;">
                    <el-input v-model="form.repeatpwd" type="password" maxlength="20" placeholder="确认密码" show-password>
                        <template #prefix>
                            <el-icon><Lock /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item prop="email" style="margin-top: 30px;">
                    <el-input v-model="form.email" maxlength="50" type="text" placeholder="电子邮箱地址">
                        <template #prefix>
                            <el-icon><Warning /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item prop="verifyCode" style="margin-top: 30px;">
                    <el-row :gutter="10" style="width: 100%">
                        <el-col :span="16">
                            <el-input v-model="form.verifyCode" maxlength="6" type="text" placeholder="电子邮箱验证码">
                                <template #prefix>
                                    <el-icon><Warning /></el-icon>
                                </template>
                            </el-input>
                        </el-col>
                        <el-col :span="8">
                            <el-button @click="sendVerifyCode()" class="send-verify-button" type="success" :disabled="!emailValid || cooldown > 0">
                                {{ cooldown > 0 ? `请${cooldown}秒后重试` : '发送验证码' }}
                            </el-button>
                        </el-col>
                    </el-row>
                </el-form-item>
            </el-form>
        </div>
        <div class="footer-actions">
            <el-button @click="register()" class="register-button" type="warning" plain>立即注册</el-button>
            <el-divider class="divider" border-style="dashed">
                <span class="divider-text">已有账号?</span>
            </el-divider>
            <el-link @click="router.push('/')"  class="login-link" plain>
                立即登录
            </el-link>
        </div>
    </div>
</template>

<script setup>
import {User, Lock, Warning} from '@element-plus/icons-vue'
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {useRouter} from "vue-router";
import { post } from '@/net';

const router = useRouter()
const formRef = ref()
const emailValid = ref(false)
const cooldown = ref(0)

const onValidate = (prop, isValid) => {
    if(prop === 'email') {
        emailValid.value = isValid
    }
}

const form = reactive({
    username: '',
    password: '',
    repeatpwd: '',
    email: '',
    verifyCode: ''
})

const userRegex = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/

const validateUsername = (rule, value, callback) => {
    if(value === '') {
        callback(new Error('请输入用户名'))
    } else if(!userRegex.test(value)) {
        callback(new Error('用户名只能包含中英文、数字和下划线'))
    } else {
        callback()
    }
}

const validateRepeatPwd = (rule, value, callback) => {
    if(value === '') {
        callback(new Error('请再次输入密码'))
    } else if(value !== form.password) {
        callback(new Error('两次输入的密码不一致'))
    } else {
        callback()
    }
}

const rules = {
    username: [
        { validator: validateUsername, trigger: ['blur', 'change'] },
        { min: 3, max: 16, message: '用户名长度应在3到16个字符之间', trigger: ['blur', 'change'] }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
        { min: 6, max: 20, message: '密码长度应在6到20个字符之间', trigger: ['blur', 'change'] }
    ],
    repeatpwd: [
        { validator: validateRepeatPwd, trigger: ['blur', 'change'] }
    ],
    email: [
        { required: true, type: 'email', message: '请输入合法的电子邮件地址', trigger: ['blur', 'change'] }
    ],
    verifyCode: [
        { required: true, message: '请输入验证码', trigger: ['blur'] },
        { min: 6, max: 6, message: '验证码长度应为6个字符', trigger: ['blur', 'change'] }
    ]
}

function register() {
    formRef.value.validate((isValid)=> {
        if(isValid) {
            post("/api/auth/register", 
                {
                    username: form.username,
                    password: form.password,
                    email: form.email,
                    verifyCode: form.verifyCode
                },
                (message) => {
                    ElMessage.success(message)
                    router.push('/')
                }
            )
        } else {
            ElMessage.error('请正确填写所有表单项')
        }
    })
}

function sendVerifyCode() {
    cooldown.value = 60
    post("/api/auth/register-email-send",
        {
            email: form.email
        },
        (message) => {
            ElMessage.success(message)
            const timer = setInterval(() => {
                cooldown.value--
                if(cooldown.value <= 0) clearInterval(timer)
            }, 1000)
        }, (message) => {
            ElMessage.error(message)
            cooldown.value = 0
        }
    )
}

</script>

<style scoped>
.register-container {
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
    margin-bottom: 1vh;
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

.footer-actions {
    margin-top: 5vh;
}

.register-button {
    font-size: 18px;
    width: 80%;
    height: 45px;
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

.login-link {
    font-size: 14px;
    color: #97c7f9;
}

.send-verify-button {
    font-size: 12px;
    height: 100%;
    width: 100%;
}

</style>
