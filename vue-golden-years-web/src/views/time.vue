<template>
  <div>
    <div class="container portal-collection">
      <h1 class="portal-collection-title">时间轴</h1>
      <div class="portal-timeline">
        <ul class="portal-timeline-list" v-infinite-scroll="load"
            :infinite-scroll-disabled="loading || isEnd || failed" infinite-scroll-distance="80">
          <li v-for="item in newBlogData" :key="item.id">
            <time>{{ formatDate(item.createTime) }}</time>
            <a
                href="javascript:void(0);"
                @click="goToDetail(item.id)"
                :title="item.title"
            >{{ item.title }}</a>
          </li>
        </ul>
        <el-empty v-if="!loading && !failed && !newBlogData.length" description="暂无文章"></el-empty>
        <el-button v-if="failed" size="small" @click="load">重新加载</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import {timeline} from "@/api";

export default {
  data() {
    return {
      currentPage: 0,
      pageSize: 10,
      newBlogData: [],
      loading: false,
      isEnd: false,
      failed: false
    };
  },
  created() {
    this.load();
  },
  methods: {
    goToDetail(id) {
      const route = this.$router.resolve({path: "/detail", query: {id}});
      window.open(route.href, "_blank");
    },
    async load() {
      if (this.loading || this.isEnd) return;
      this.loading = true;
      this.failed = false;
      const page = this.currentPage + 1;
      try {
        const {data} = await timeline(new URLSearchParams({page, pageSize: this.pageSize}));
        const rows = data.rows || [];
        this.newBlogData = this.newBlogData.concat(rows);
        this.currentPage = page;
        this.isEnd = !rows.length || page >= data.totalPage;
      } catch {
        this.failed = true;
      } finally {
        this.loading = false;
      }
    },
    formatDate(time) {
      return time ? time.slice(0, 10) : "";
    }
  }
};
</script>
