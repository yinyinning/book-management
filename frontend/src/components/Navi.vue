<template>
  <el-container>
    <el-header class="header">
      <div class="logo">
        <el-icon><Reading /></el-icon>
        <span>图书管理系统</span>
      </div>
      <el-menu class="menu" mode="horizontal" router :default-active="activeMenu">
        <el-menu-item index="/home">首页</el-menu-item>
        <el-menu-item index="/books" v-if="canUser">图书浏览</el-menu-item>
        <el-menu-item index="/borrow" v-if="canUser">我的借阅</el-menu-item>
        <el-menu-item index="/stats" v-if="canAdmin">统计图表</el-menu-item>
        <el-menu-item index="/announcement">通告管理</el-menu-item>
        <el-sub-menu index="manage" v-if="canAdmin">
          <template #title>管理</template>
          <el-menu-item index="/users">用户管理</el-menu-item>
          <el-menu-item index="/borrow-manage">借阅管理</el-menu-item>
          <el-menu-item index="/book-manage">图书管理</el-menu-item>
          <el-menu-item index="/book-copy">副本管理</el-menu-item>
          <el-menu-item index="/book-type-manage">分类管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
      <div class="header-right">
        <el-tag v-if="authStore.role === 2" type="warning" effect="dark" size="small">测试账号</el-tag>
        <el-dropdown @command="handleCommand">
          <el-avatar :src="authStore.avatar ?? undefined">{{ authStore.username.charAt(0) }}</el-avatar>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-dropdown @command="handleProfileCommand">
          <span class="profile-link">个人中心<el-icon><ArrowDown /></el-icon></span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="/profile">我的资料</el-dropdown-item>
              <el-dropdown-item command="/profile/name">修改用户名</el-dropdown-item>
              <el-dropdown-item command="/profile/password">修改密码</el-dropdown-item>
              <el-dropdown-item command="/profile/email">{{ authStore.email===null ? '绑定邮箱' : '更改邮箱' }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-main>
      <router-view />
    </el-main>

    <el-footer class="footer">
      <span>© 2026 图书管理系统</span>
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'
import { useRouter, useRoute } from 'vue-router'
import { logout } from '@/services/user'
import { computed } from 'vue'
import { Reading, ArrowDown } from '@element-plus/icons-vue'
 
const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => '/' + route.path.split('/')[1] || '')
const canUser = computed(() => authStore.role === 0 || authStore.role === 2)
const canAdmin = computed(() => authStore.role === 1 || authStore.role === 2)

async function handleCommand(command: string) {
  if (command === 'logout') {
    await logout()
    authStore.logout()
    router.push('/login')
  }
}

function handleProfileCommand(command: string) {
  router.push(command)
}
</script>

<style scoped>
.header {
    display: flex;
    align-items: center;
    gap: 10px;
    background: #304156;                    /* 深蓝灰背景 */
    color: #fff;                            /* 文字白色 */
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  }
  .logo {
    display: flex;
    align-items: center;
    gap: 5px;
    font-weight: bold;
    font-size: 18px;
    color: #fff;                            /* logo 白字,图标也会跟着变白 */
  }
  .el-menu {
    flex: 1;
    background: transparent;                /* 菜单透明,透出深色底 */
    border-bottom: none;                    /* 去掉菜单底部边框 */
  }
  .el-menu :deep(.el-menu-item),
  .el-menu :deep(.el-sub-menu__title) {
    color: #dbe6f0;                         /* 菜单项/子菜单标题:浅灰白 */
  }
  .el-menu :deep(.el-menu-item:hover),
  .el-menu :deep(.el-sub-menu__title:hover),
  .el-menu :deep(.el-menu-item.is-active) {
    color: #fff;                            /* 悬停和当前项:纯白 */
  }
  .footer {
    text-align: center;
    padding: 16px 0;
    background: #304156;
    color: #dbe6f0;
  }
  .header-right {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  .profile-link {
    color: #dbe6f0;
    cursor: pointer;
    font-size: 14px;
  }
  .profile-link:hover {
    color: #fff;
  }
</style>