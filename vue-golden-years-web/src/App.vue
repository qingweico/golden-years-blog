<template>
  <div id="app">
    <router-view/>
  </div>

</template>

<script>
import { mapGetters } from 'vuex'
import { refreshInboxCounts, startInbox, stopInbox } from '@/utils/inboxConnection'

export default {
  name: 'App',
  computed: mapGetters(['getUserLoginState']),
  watch: {
    getUserLoginState: {
      immediate: true,
      handler(loggedIn) {
        if (loggedIn) startInbox()
        else stopInbox()
      }
    }
  },
  mounted() {
    window.addEventListener('focus', refreshInboxCounts)
  },
  beforeDestroy() {
    window.removeEventListener('focus', refreshInboxCounts)
    stopInbox()
  }
}
</script>

<style>

</style>
