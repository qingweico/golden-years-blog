<template>
  <section v-if="articles.length" class="profile-rank" aria-labelledby="profile-rank-title">
    <h2 id="profile-rank-title">点击排行</h2>
    <ol class="profile-rank-list">
      <li v-for="(item, index) in articles" :key="item.id">
        <router-link :to="{ path: '/detail', query: { id: item.id } }" target="_blank" rel="noopener">
          <span class="profile-rank-number" aria-hidden="true">{{ index + 1 }}</span>
          <span class="profile-rank-title">{{ item.title }}</span>
        </router-link>
      </li>
    </ol>
  </section>
</template>

<script>
import { rank } from '@/api/homepage';

export default {
  name: 'Rank',
  props: {
    authorId: { type: String, required: true }
  },
  data() {
    return { articles: [] };
  },
  watch: {
    authorId: {
      immediate: true,
      handler(authorId) {
        this.articles = [];
        if (!authorId) return;
        rank(authorId).then(({ data }) => {
          if (authorId === this.authorId) {
            this.articles = Array.isArray(data) ? data : [];
          }
        }).catch(() => {});
      }
    }
  }
};
</script>

<style scoped>
.profile-rank {
  padding: 18px 22px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--portal-radius);
  box-shadow: 0 3px 12px rgb(0 0 0 / 4%);
}

.profile-rank h2 {
  margin: 0 0 6px;
  color: var(--ink);
  font: 700 18px/1.4 var(--heading);
}

.profile-rank-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.profile-rank-list li + li {
  border-top: 1px solid var(--line);
}

.profile-rank-list a {
  display: grid;
  grid-template-columns: 24px minmax(0, 1fr);
  gap: 10px;
  align-items: start;
  padding: 10px 0;
  color: var(--ink);
}

.profile-rank-list a:hover .profile-rank-title {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.profile-rank-number {
  border-radius: var(--portal-radius);
  background: var(--paper);
  color: var(--muted);
  font-size: 12px;
  font-weight: 600;
  line-height: 24px;
  text-align: center;
}

.profile-rank-title {
  line-height: 24px;
  overflow-wrap: anywhere;
}

</style>
