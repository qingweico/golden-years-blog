<template>
  <div>
    <div class="container portal-collection">
      <h1 class="portal-collection-title">分类</h1>

      <div class="portal-collection-grid">
        <div class="portal-collection-filter">
          <div class="block">
            <el-timeline>
              <el-timeline-item hide-timestamp>
                <button type="button" class="category-cloud-label classify-category-filter"
                        :aria-pressed="!selectedBlogId" @click="getArticleListByCategoryId('')">全部文章</button>
              </el-timeline-item>
              <el-timeline-item v-for="activity in activities" hide-timestamp :key="activity.id">
                <button
                    type="button"
                    @click="getArticleListByCategoryId(activity.id)"
                    class="category-cloud-label classify-category-filter"
                    :aria-pressed="activity.id === selectedBlogId"
                >{{ activity.categoryName }}</button>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>

        <section class="portal-collection-results">
          <p class="category-selection" role="status">当前分类：{{ getBlogCategoryNameById(selectedBlogId) || '全部文章' }}</p>
          <div v-if="articleListCategory.length">
          <div class="block">
            <el-timeline>
              <el-timeline-item
                  v-for="item in articleListCategory"
                  :key="item.articleId"
                  :timestamp="item.createTime"
                  placement="top">
                <el-card>
                  <h2><button type="button" class="portal-article-title" @click="goToList( item)">{{ item.title }}</button></h2>
                  <el-tag
                      class="elTag"
                      v-for="tag in item.tagList"
                      v-if="tag != null"
                      :key="tag.id"
                  >{{ tag.name }}
                  </el-tag>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
          <!--分页-->
          <div class="portal-collection-pagination">
            <el-pagination
                @current-change="handleCurrentChange"
                :current-page="currentPage"
                :page-size="pageSize"
                :pager-count="5"
                layout="prev, pager, next"
                :total="records">
            </el-pagination>
          </div>

          </div>
          <el-empty v-else-if="!loading" :description="userId ? '暂无文章' : '请登录后查看自己的文章'"
                    class="portal-collection-empty" />
        </section>
      </div>
    </div>
  </div>
</template>

<script>
import {getBlogListByCategoryId, getBlogCategory} from "@/api";

export default {
  data() {
    return {
      selectedBlogId: "",
      loading: false,
      activities: [],
      articleListCategory: [],
      currentPage: 1,
      pageSize: 5,
      requestId: 0,
      records: 0
    };
  },
  computed: {
    userId() {
      const user = this.$store.getters.getUserInfo;
      return user && user.id;
    }
  },
  watch: {
    userId: {
      immediate: true,
      handler() {
        this.getArticleListByCategoryId("");
      }
    }
  },
  created() {
    getBlogCategory().then(({data}) => {
      this.activities = (data || []).map(({id, name}) => ({id, categoryName: name}));
    }).catch(() => {});
  },
  methods: {
    getArticleListByCategoryId(id) {
      this.selectedBlogId = id;
      this.currentPage = 1;
      this.articleListCategory = [];
      this.records = 0;
      this.getPagedArticleList();
    },
    getPagedArticleList() {
      const categoryId = this.selectedBlogId;
      const page = this.currentPage;
      const requestId = ++this.requestId;
      this.loading = Boolean(this.userId);
      if (!this.userId) return;
      const params = new URLSearchParams({userId: this.userId, page, pageSize: this.pageSize});
      if (categoryId) params.set("categoryId", categoryId);
      getBlogListByCategoryId(params).then(({data}) => {
        if (requestId !== this.requestId) return;
        this.articleListCategory = data.rows || [];
        this.records = data.totalNumber || 0;
      }).catch(() => {}).finally(() => {
        if (requestId === this.requestId) this.loading = false;
      });
    },
    getBlogCategoryNameById(categoryId) {
      let categoryList = this.activities;
      for (let i = 0; i < categoryList.length; i++) {
        if (categoryId === categoryList[i].id) {
          return categoryList[i].categoryName;
        }
      }
    },
    // 跳转到搜索详情页
    goToList(entity) {
      let routeData = this.$router.resolve({
        path: "/detail",
        query: {id: entity.articleId}
      });
      window.open(routeData.href, "_blank");
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getPagedArticleList();
    },
  }
};
</script>

<style scoped>
.classify-category-filter {
  max-width: 100%;
  border: 0;
  font-family: inherit;
  font-weight: inherit;
  text-align: left;
  overflow-wrap: anywhere;
  cursor: pointer;
}

.category-selection {
  margin-bottom: 16px;
  color: var(--ink);
  font-weight: 600;
}
</style>
