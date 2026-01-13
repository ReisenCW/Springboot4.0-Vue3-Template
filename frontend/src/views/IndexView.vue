<template>
<h1>主页面index</h1>
<el-button @click="logout" type="warning" plain>退出登录</el-button>
</template>

<script setup>
import { post } from '@/net';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

const router = useRouter()
const logout = () => {
    post('/api/auth/logout', null, (message) => {
        ElMessage.success(message)
        router.push('/')
    })
}
</script>

<style scoped>

</style>