<template>
    <div style="width: 100vw;height: 100vh;overflow: hidden;display: flex">
        <div class="auth-bg">
            <el-image :src="authBg" fit="cover"/>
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
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.auth-panel {
    position: absolute;
    background-color: rgba(0, 0, 0, 0.7);
    top: 20vh;
    left: 33vw;
    width: 34vw;
    height: 60vh;
}
</style>
