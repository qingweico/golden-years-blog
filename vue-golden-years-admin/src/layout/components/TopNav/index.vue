<template>
  <el-menu
    :default-active="activeMenu"
    mode="horizontal"
    @select="handleSelect"
  >
    <template v-for="(item, index) in topMenus">
      <el-menu-item :style="{'--theme': theme}" :index="item.path" :key="index" v-if="index < visibleNumber">
        <svg-icon
        v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
        :icon-class="item.meta.icon"/>
        {{ item.meta.title }}
      </el-menu-item>
    </template>

    <!-- 顶部菜单超出数量折叠 -->
    <el-submenu :style="{'--theme': theme}" index="more" :key="visibleNumber" v-if="topMenus.length > visibleNumber">
      <template slot="title">更多菜单</template>
      <template v-for="(item, index) in topMenus">
        <el-menu-item
          :index="item.path"
          :key="index"
          v-if="index >= visibleNumber">
          <svg-icon
            v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
            :icon-class="item.meta.icon"/>
          {{ item.meta.title }}
        </el-menu-item>
      </template>
    </el-submenu>
  </el-menu>
</template>

<script>
import path from 'path'
import { constantRoutes } from '@/router'
import { isExternal } from '@/utils/validate'

export default {
  data() {
    return {
      visibleNumber: 5,
      activeMenu: '/index'
    }
  },
  computed: {
    theme() {
      return this.$store.state.settings.theme
    },
    topMenus() {
      const home = constantRoutes.find(route => route.path === '').children[0]
      const routes = this.$store.getters.topbarRouters.filter(route => !route.hidden)
      return [{ ...home, path: '/index' }, ...routes]
    }
  },
  watch: {
    $route: {
      immediate: true,
      handler(route) {
        const currentPath = route.meta.activeMenu || route.path
        const menu = this.topMenus.find(item => currentPath === item.path || currentPath.startsWith(item.path + "/"))
        this.showMenu(menu)
      }
    }
  },
  mounted() {
    window.addEventListener('resize', this.setVisibleNumber)
    this.setVisibleNumber()
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.setVisibleNumber)
  },
  methods: {
    setVisibleNumber() {
      this.visibleNumber = Math.max(1, Math.floor(window.innerWidth / 255))
    },
    showMenu(menu) {
      this.activeMenu = menu ? menu.path : ''
      const children = (menu && menu.children) || []
      const visibleChildren = children.map(child => ({
        ...child,
        path: isExternal(child.path) ? child.path : path.resolve(menu.path, child.path)
      }))
      this.$store.commit('SET_SIDEBAR_ROUTERS', visibleChildren)
      this.$store.dispatch('app/toggleSideBarHide', !visibleChildren.some(child => !child.hidden))
    },
    handleSelect(key) {
      if (isExternal(key)) {
        window.open(key, '_blank', 'noopener,noreferrer')
        return
      }
      const menu = this.topMenus.find(item => item.path === key)
      if (!menu) return
      if (menu.children && menu.children.some(child => !child.hidden)) {
        this.showMenu(menu)
      } else {
        const query = menu.query ? JSON.parse(menu.query) : undefined
        this.$router.push({ path: key, query })
      }
    }
  }
}
</script>

<style lang="scss">
.topmenu-container.el-menu--horizontal > .el-menu-item {
  float: left;
  height: 50px !important;
  line-height: 50px !important;
  color: #303133 !important;
  padding: 0 5px !important;
  margin: 0 10px !important;
}

.topmenu-container.el-menu--horizontal > .el-menu-item.is-active, .el-menu--horizontal > .el-submenu.is-active .el-submenu__title {
  border-bottom: 2px solid #{'var(--theme)'} !important;
  color: #303133;
}

/* submenu item */
.topmenu-container.el-menu--horizontal > .el-submenu .el-submenu__title {
  float: left;
  height: 50px !important;
  line-height: 50px !important;
  color: #303133 !important;
  padding: 0 5px !important;
  margin: 0 10px !important;
}
</style>
