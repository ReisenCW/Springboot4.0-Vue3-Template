<template>
<h1>主页面index</h1>
<el-button @click="logout" type="warning" plain>退出登录</el-button>
</template>

<script setup>
import { post } from '@/net';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import {useStore} from "@/stores/counter";

const router = useRouter()
const store = useStore()
const logout = () => {
    post('/api/auth/logout', null, (message) => {
        ElMessage.success(message)
        store.auth.user = null
        router.push('/')
    })
}
</script>

<style scoped>

</style>