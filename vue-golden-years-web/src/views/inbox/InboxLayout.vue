<template>
  <main class="inbox-page" aria-labelledby="inbox-title">
    <aside class="inbox-sidebar">
      <h1 id="inbox-title">消息中心</h1>
      <nav class="inbox-navigation" aria-labelledby="inbox-title">
        <router-link v-for="item in items" :key="item.key" :to="item.to" custom v-slot="{ href, navigate }">
          <a :href="href" :aria-current="active === item.key ? 'page' : null" @click="navigate">
            <i :class="item.icon" aria-hidden="true"></i>
            <span>{{ item.label }}</span>
            <span v-if="counts[item.key]" class="inbox-badge">
              {{ counts[item.key] > 99 ? '99+' : counts[item.key] }}
            </span>
          </a>
        </router-link>
      </nav>
    </aside>
    <router-view @login="$emit('login')" />
  </main>
</template>

<script>
import { inboxState } from '@/utils/inboxConnection'
import { inboxDestinations } from '@/utils/inboxDisplay'

export default {
  name: 'InboxLayout',
  data: () => ({ items: inboxDestinations }),
  computed: {
    counts() { return inboxState.counts },
    active() {
      if (this.$route.name === 'portal-messages') return 'messages'
      return this.$route.params.category === 'comments' ? 'comments' : 'likes'
    }
  }
}
</script>
