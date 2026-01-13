<template>
    <div style="overflow: hidden;display: flex">
        <div class="auth-bg">
            <el-image style="width: 100%; height: 100%" :src="authBg" fit="cover"/>
        </div>
        <div class="auth-panel">
            <router-view v-slot="{ Component }">
                <transition name="el-fade-in-linear" mode="out-in">
                    <component :is="Component" style="height: 100%"/>
                </transition>
            </router-view>
        </div>
    </div>
</template>

<script setup>
import authBg from '@/assets/authbg.jpg'
</script>

<style scoped>
.auth-bg {
  position: absolute;
  width: 100vw;
  height: 100vh;
}

.auth-panel {
    position: absolute;
    background-color: rgba(0, 0, 0, 0.7);
    width: 30vw;
    min-width: 400px;
    height: 80vh;
    min-height: 500px;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    border-radius: 10px;
    box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
    z-index: 1;
    overflow-y: auto;
}
</style>
