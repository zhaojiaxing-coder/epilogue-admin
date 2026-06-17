<!--
  顶部导航栏组件
  包含折叠按钮、面包屑、用户下拉菜单
-->
<template>
  <div class="top-navbar">
    <div class="top-navbar__left">
      <!-- 折叠按钮 -->
      <span class="collapse-btn" @click="appStore.toggleSidebar()">
        <el-icon :size="20">
          <Fold v-if="!appStore.sidebarCollapsed" />
          <Expand v-else />
        </el-icon>
      </span>

      <!-- 面包屑导航 -->
      <BreadcrumbNav />
    </div>

    <div class="top-navbar__center">
      <span class="status-pill"><span></span> 系统运行中</span>
    </div>

    <div class="top-navbar__right">
      <!-- 主题切换 -->
      <el-dropdown trigger="click" @command="handleThemeChange">
        <el-tooltip content="主题切换" placement="bottom">
          <span class="header-icon">
            <el-icon :size="18"><Brush /></el-icon>
          </span>
        </el-tooltip>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="t in appStore.themeOptions"
              :key="t.key"
              :command="t.key"
              :class="{ 'is-active-theme': appStore.currentTheme === t.key }"
            >
              <span class="theme-dot" :style="{ background: t.primary }"></span>
              {{ t.name }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <!-- 全屏切换 -->
      <el-tooltip content="全屏切换" placement="bottom">
        <span class="header-icon" @click="toggleFullscreen">
          <el-icon :size="18"><FullScreen /></el-icon>
        </span>
      </el-tooltip>

      <!-- 消息通知 -->
      <el-tooltip content="消息通知" placement="bottom">
        <span class="header-icon">
          <el-badge :value="notificationCount" :max="99" :hidden="notificationCount === 0">
            <el-icon :size="18"><Bell /></el-icon>
          </el-badge>
        </span>
      </el-tooltip>

      <!-- 用户下拉菜单 -->
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-dropdown">
          <el-avatar :size="32" icon="UserFilled" />
          <span class="user-dropdown__name">{{ userStore.userInfo?.nickname || '管理员' }}</span>
          <el-icon :size="14"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>个人中心
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ref } from 'vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { Fold, Expand, FullScreen, Bell, ArrowDown, User, SwitchButton, Brush } from '@element-plus/icons-vue'
import BreadcrumbNav from './BreadcrumbNav.vue'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const notificationCount = ref(0)

// 全屏切换
function toggleFullscreen() {
  try {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen().catch(() => {})
    } else {
      document.exitFullscreen().catch(() => {})
    }
  } catch (e) {
    // 浏览器不支持或 iframe 限制时静默失败
  }
}

// 主题切换
function handleThemeChange(themeKey) {
  appStore.setTheme(themeKey)
}

// 下拉菜单命令
function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style lang="scss" scoped>
.top-navbar {
  height: var(--header-height);
  background: var(--color-bg-card);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-lg);
  box-shadow: 0 1px 0 rgba(23, 32, 51, 0.06);
  z-index: 100;
  position: relative;

  &__left {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
  }

  &__right {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
  }

  &__center {
    position: absolute;
    left: 50%;
    transform: translateX(-50%);
  }
}

.status-pill {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 999px;
  color: var(--color-text-secondary);
  background: rgba(79, 126, 232, 0.08);
  font-family: var(--font-family-mono);
  font-size: 12px;

  span {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: var(--color-accent);
    box-shadow: 0 0 0 4px rgba(22, 184, 166, 0.12);
  }
}

/* 折叠按钮 */
.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  cursor: pointer;
  color: var(--color-text-secondary);
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-primary-bg);
    color: var(--color-primary);
  }
}

/* 头部图标按钮 */
.header-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  cursor: pointer;
  color: var(--color-text-secondary);
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-primary-bg);
    color: var(--color-primary);
  }
}

/* 用户下拉 */
.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-md);
  transition: all 0.25s ease;

  &:hover {
    background: var(--color-primary-bg);
  }

  &__name {
    font-size: 14px;
    color: var(--color-text);
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

/* 主题色圆点 */
.theme-dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 6px;
  vertical-align: middle;
  box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.06);
}

:deep(.is-active-theme) {
  color: var(--color-primary);
  font-weight: 500;
}

@media (max-width: 900px) {
  .top-navbar__center {
    display: none;
  }
}
</style>
