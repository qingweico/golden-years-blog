<template>
  <div ref="account" class="portal-account" @keydown.esc.stop="close(true)" @focusout="closeOnBlur">
    <button ref="trigger" type="button" class="portal-account-trigger" :aria-label="accountLabel"
            aria-controls="portal-account-menu" :aria-expanded="String(open)" @click="toggle">
      <span class="portal-account-avatar">
        <portal-avatar :src="getUserLoginState ? getUserInfo.face : undefined" :size="34" />
        <span v-if="getUserLoginState && totalUnread" class="portal-account-dot" aria-hidden="true"></span>
      </span>
    </button>
    <div v-show="open" id="portal-account-menu" class="portal-account-menu">
      <template v-if="getUserLoginState">
        <router-link class="portal-account-profile" :to="{ path: '/homepage', query: { id: getUserInfo.id } }"
                     @click.native="close(true)">
          <portal-avatar :src="getUserInfo.face" :size="36" />
          <span class="portal-account-identity">
            <strong>{{ getUserInfo.nickname || '我的账号' }}</strong>
            <small>个人中心</small>
          </span>
          <i class="el-icon-arrow-right" aria-hidden="true"></i>
        </router-link>
        <ul class="portal-account-items">
          <li v-for="item in items" :key="item.key">
            <router-link class="portal-account-action" :to="item.to" @click.native="close(true)">
              <i :class="item.icon" aria-hidden="true"></i>
              <span>{{ item.label }}</span>
              <span v-if="counts[item.key]" class="inbox-badge"
                    :aria-label="counts[item.key] + ' 条未读'">{{ counts[item.key] > 99 ? '99+' : counts[item.key] }}</span>
            </router-link>
          </li>
        </ul>
        <button type="button" class="portal-account-action" @click="logout">
          <i class="el-icon-switch-button" aria-hidden="true"></i><span>退出登录</span>
        </button>
      </template>
      <template v-else>
        <button type="button" class="portal-account-action" @click="login">
          <i class="el-icon-user" aria-hidden="true"></i><span>登录</span>
        </button>
        <router-link class="portal-account-action" to="/register">
          <i class="el-icon-user-solid" aria-hidden="true"></i><span>注册</span>
        </router-link>
      </template>
    </div>
  </div>
</template>

<script>
import { mapGetters, mapMutations } from 'vuex'
import PortalAvatar from '@/components/PortalAvatar'
import { deleteUserAccessToken } from '@/api/user'
import { delCookie, getCookie } from '@/utils/cookie'
import { inboxState, refreshInboxCounts } from '@/utils/inboxConnection'
import { inboxDestinations } from '@/utils/inboxDisplay'

export default {
  name: 'PortalAccountMenu',
  components: { PortalAvatar },
  props: { logoutTo: String },
  data: () => ({ open: false, items: inboxDestinations }),
  computed: {
    ...mapGetters(['getUserInfo', 'getUserLoginState']),
    counts() { return inboxState.counts },
    totalUnread() { return this.counts.likes + this.counts.comments + this.counts.messages },
    accountLabel() { return this.totalUnread ? `用户菜单, ${this.totalUnread} 条未读消息` : '用户菜单' }
  },
  watch: {
    $route() { this.close() }
  },
  mounted() {
    document.addEventListener('click', this.closeOutside)
  },
  beforeDestroy() {
    document.removeEventListener('click', this.closeOutside)
  },
  methods: {
    ...mapMutations(['setUserInfo', 'setLoginState']),
    toggle() {
      this.open = !this.open
      if (!this.open) return
      this.$emit('open')
      if (this.getUserLoginState) refreshInboxCounts()
    },
    close(restoreFocus = false) {
      if (!this.open) return
      this.open = false
      if (restoreFocus) this.$refs.trigger.focus()
    },
    closeOutside(event) {
      if (this.open && !this.$refs.account.contains(event.target)) this.close()
    },
    closeOnBlur(event) {
      if (event.relatedTarget && !this.$refs.account.contains(event.relatedTarget)) this.close()
    },
    login() {
      this.close()
      this.$emit('login')
    },
    logout() {
      this.close()
      const token = getCookie('token')
      if (token) deleteUserAccessToken(token).catch(() => {})
      delCookie('token')
      this.setLoginState(false)
      this.setUserInfo({})
      this.$message.success('已退出')

      if (this.logoutTo) {
        this.$router.replace(this.logoutTo)
        return
      }

      const { path, query, hash } = this.$route
      if (Object.prototype.hasOwnProperty.call(query, 'token')) {
        const remainingQuery = { ...query }
        delete remainingQuery.token
        window.location.replace(this.$router.resolve({ path, query: remainingQuery, hash }).href)
      } else {
        window.location.reload()
      }
    }
  }
}
</script>
